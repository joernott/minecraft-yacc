package de.joernott.yacc.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import de.joernott.yacc.blockentity.DoorBlockEntity;
import de.joernott.yacc.door.DoorWorld;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Draws door blocks while they swing (task 11.4): the block's own quads, turned around the axis of its wing from
 * where it was to where it is now. Meanwhile the static model is hidden ({@link DoorBlockEntity#renderData}).
 *
 * <p>Since 1.21.11, block entity renderers extract a render state and submit their geometry later; the render state
 * keeps the block entity.
 */
//? if >=1.21.11 {
/*public class DoorSwingRenderer implements BlockEntityRenderer<DoorBlockEntity, DoorSwingRenderer.State> {
    /^* The render state: the block entity and the time within the tick. ^/
    public static class State extends net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState {
        DoorBlockEntity entity;
        float partialTick;
    }
*///?} else {
public class DoorSwingRenderer implements BlockEntityRenderer<DoorBlockEntity> {
//?}
    /** How long the renderer keeps drawing a block after its swing, while the static model is built again. */
    private static final int OVERLAP_TICKS = 2;

    private static final Direction[] SIDES = {
        null, Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST
    };

    /** Draws quads with the pose and buffer of their layer. */
    @FunctionalInterface
    private interface Geometry {
        void render(PoseStack.Pose pose, VertexConsumer consumer);
    }

    /** Where the quads of a layer go: the buffers (before 1.21.11), or the collector of the frame. */
    @FunctionalInterface
    private interface Sink {
        void submit(Layer layer, PoseStack pose, Geometry geometry);
    }

    //? if >=1.21.11 {
    /*@Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(
            DoorBlockEntity entity,
            State state,
            float partialTick,
            net.minecraft.world.phys.Vec3 camera,
            net.minecraft.client.renderer.feature.ModelFeatureRenderer.CrumblingOverlay breakProgress) {
        BlockEntityRenderer.super.extractRenderState(entity, state, partialTick, camera, breakProgress);
        state.entity = entity;
        state.partialTick = partialTick;
    }

    @Override
    public void submit(
            State state,
            PoseStack pose,
            net.minecraft.client.renderer.SubmitNodeCollector collector,
            net.minecraft.client.renderer.state.CameraRenderState camera) {
        draw(state.entity, state.partialTick, pose, state.lightCoords,
                net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY,
                (layer, p, geometry) -> collector.submitCustomGeometry(p, layer.entity(), geometry::render));
    }

    /^* A swinging block reaches beyond its own position, which may be out of sight. ^/
    @Override
    public boolean shouldRenderOffScreen() {
        return true;
    }
    *///?} else {
    @Override
    public void render(
            DoorBlockEntity entity,
            float partialTick,
            PoseStack pose,
            net.minecraft.client.renderer.MultiBufferSource buffers,
            int light,
            int overlay) {
        draw(entity, partialTick, pose, light, overlay,
                (layer, p, geometry) -> geometry.render(p.last(), buffers.getBuffer(layer.entity())));
    }

    //? if fabric {
    /*/^* A swinging block reaches beyond its own position, which may be out of sight. ^/
    @Override
    public boolean shouldRenderOffScreen(DoorBlockEntity entity) {
        return true;
    }
    *///?}
    //?}

    private void draw(DoorBlockEntity entity, float partialTick, PoseStack pose, int light, int overlay, Sink sink) {
        DoorBlockEntity.Swing swing = entity == null ? null : entity.swing();
        Level level = entity == null ? null : entity.getLevel();
        if (swing == null || level == null) {
            return;
        }
        float time = (level.getGameTime() - swing.start() + partialTick) / DoorBlockEntity.SWING_TICKS;
        // At the end the static model comes back, but only when its chunk is built again: until then the renderer
        // keeps drawing the block in its place (task 13.10)
        if (time >= 1 + (float) OVERLAP_TICKS / DoorBlockEntity.SWING_TICKS) {
            return;
        }
        BlockState state = entity.getBlockState();
        //? if >=26.1 {
        /*var blockModel = Minecraft.getInstance().getModelManager().getBlockStateModelSet().get(state);
        *///?} else {
        var blockModel = Minecraft.getInstance().getBlockRenderer().getBlockModel(state);
        //?}
        if (!(blockModel instanceof CopycatQuads.Holder model)) {
            return;
        }
        float progress = Math.min(1, Math.max(0, time));
        // Slow at the start and the end, like a door that is pushed
        float eased = progress * progress * (3 - 2 * progress);
        float angle = swing.angle() * (1 - eased);
        pose.pushPose();
        pose.translate(swing.axisX(), swing.axisY(), swing.axisZ());
        //? if >=26.3 {
        /*pose.mulPose(new org.joml.Matrix4f().rotation(Axis.of(swing.axis().step()).rotationDegrees(angle)));
        *///?} else {
        pose.mulPose(Axis.of(swing.axis().step()).rotationDegrees(angle));
        //?}
        pose.translate(-swing.axisX(), -swing.axisY(), -swing.axisZ());
        RandomSource random = RandomSource.create(42);
        Map<String, de.joernott.yacc.skin.Skin> skins = entity.renderData(false).skins();
        // The row of the door and the hinge style, as the block shows them where it stands (sprint 39)
        int context = state.getBlock() instanceof de.joernott.yacc.block.CopycatBlock block
                ? block.context(level, entity.getBlockPos(), state)
                : 0;
        for (Layer layer : CopycatQuads.layers(skins, random)) {
            sink.submit(layer, pose, (last, buffer) -> {
                for (Direction side : SIDES) {
                    CopycatQuads.Built built = model.quads().quads(state, context, skins, side, random, layer);
                    for (int i = 0; i < built.quads().size(); i++) {
                        put(level, buffer, last, built, i, light, overlay);
                    }
                }
            });
        }
        pose.popPose();
    }

    private static void put(
            Level level, VertexConsumer buffer, PoseStack.Pose pose, CopycatQuads.Built built, int index, int light,
            int overlay) {
        BakedQuad quad = built.quads().get(index);
        //? if >=1.21.11 {
        /*// The render types of block entities shade the faces by their direction themselves
        float shade = 1;
        *///?} else {
        float shade = level.getShade(quad.getDirection(), quad.isShade());
        //?}
        //? if >=1.21.11 && fabric {
        /*// Vanilla quads have no colors: the edges of shingles get their darker color here
        shade *= (built.color(index) & 0xFF) / 255f;
        *///?}
        float[] brightness = {shade, shade, shade, shade};
        int[] lights = {light, light, light, light};
        //? if >=26.1 {
        /*var instance = new com.mojang.blaze3d.vertex.QuadInstance();
        int grey = Math.round(shade * 255);
        instance.setColor(0xFF << 24 | grey << 16 | grey << 8 | grey);
        instance.setLightCoords(light);
        instance.setOverlayCoords(overlay);
        buffer.putBakedQuad(pose, quad, instance);
        *///?} elif >=1.21.11 {
        /*buffer.putBulkData(pose, quad, brightness, 1, 1, 1, 1, lights, overlay);
        *///?} else {
        buffer.putBulkData(pose, quad, brightness, 1, 1, 1, 1, lights, overlay, true);
        //?}
    }

    //? if neoforge {
    /** A swinging block reaches as far as the door is wide. */
    @Override
    public net.minecraft.world.phys.AABB getRenderBoundingBox(DoorBlockEntity entity) {
        return new net.minecraft.world.phys.AABB(entity.getBlockPos()).inflate(DoorWorld.maxSize() + 1);
    }
    //?}
}
