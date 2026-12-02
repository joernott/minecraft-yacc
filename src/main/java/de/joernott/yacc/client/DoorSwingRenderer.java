package de.joernott.yacc.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import de.joernott.yacc.blockentity.DoorBlockEntity;
import de.joernott.yacc.door.DoorWorld;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Draws door blocks while they swing (task 11.4): the block's own model, turned around the axis of its wing from
 * where it was to where it is now. Meanwhile the static model is hidden ({@link DoorBlockEntity#renderData}).
 */
public class DoorSwingRenderer implements BlockEntityRenderer<DoorBlockEntity> {
    /** How long the renderer keeps drawing a block after its swing, while the static model is built again. */
    private static final int OVERLAP_TICKS = 2;

    @Override
    public void render(
            DoorBlockEntity entity,
            float partialTick,
            PoseStack pose,
            MultiBufferSource buffers,
            int light,
            int overlay) {
        DoorBlockEntity.Swing swing = entity.swing();
        if (swing == null || entity.getLevel() == null) {
            return;
        }
        float time = (entity.getLevel().getGameTime() - swing.start() + partialTick) / DoorBlockEntity.SWING_TICKS;
        // At the end the static model comes back, but only when its chunk is built again: until then the renderer
        // keeps drawing the block in its place (task 13.10)
        if (time >= 1 + (float) OVERLAP_TICKS / DoorBlockEntity.SWING_TICKS) {
            return;
        }
        float progress = Math.min(1, Math.max(0, time));
        // Slow at the start and the end, like a door that is pushed
        float eased = progress * progress * (3 - 2 * progress);
        float angle = swing.angle() * (1 - eased);
        BlockState state = entity.getBlockState();
        BlockRenderDispatcher dispatcher = Minecraft.getInstance().getBlockRenderer();
        BakedModel model = dispatcher.getBlockModel(state);
        pose.pushPose();
        pose.translate(swing.axisX(), swing.axisY(), swing.axisZ());
        pose.mulPose(Axis.of(swing.axis().step()).rotationDegrees(angle));
        pose.translate(-swing.axisX(), -swing.axisY(), -swing.axisZ());
        //? if neoforge {
        net.neoforged.neoforge.client.model.data.ModelData data = entity.modelData(false);
        for (RenderType type : model.getRenderTypes(state, RandomSource.create(42), data)) {
            dispatcher
                    .getModelRenderer()
                    .renderModel(
                            pose.last(),
                            buffers.getBuffer(net.neoforged.neoforge.client.RenderTypeHelper.getEntityRenderType(type, false)),
                            state,
                            model,
                            1,
                            1,
                            1,
                            light,
                            overlay,
                            data,
                            type);
        }
        //?} else {
        /*if (model instanceof de.joernott.yacc.client.fabric.FabricCopycatModel copycat) {
            RandomSource random = RandomSource.create(42);
            var skins = entity.renderData(false).skins();
            for (RenderType type : CopycatQuads.renderTypes(skins, random)) {
                com.mojang.blaze3d.vertex.VertexConsumer buffer = buffers.getBuffer(entityRenderType(type));
                for (net.minecraft.core.Direction side : SIDES) {
                    for (var quad : copycat.quads().quads(state, skins, side, random, type).quads()) {
                        float shade = entity.getLevel().getShade(quad.getDirection(), quad.isShade());
                        buffer.putBulkData(
                                pose.last(),
                                quad,
                                new float[] {shade, shade, shade, shade},
                                1,
                                1,
                                1,
                                1,
                                new int[] {light, light, light, light},
                                overlay,
                                true);
                    }
                }
            }
        }
        *///?}
        pose.popPose();
    }

    //? if fabric {
    /*private static final net.minecraft.core.Direction[] SIDES = {
        null,
        net.minecraft.core.Direction.DOWN,
        net.minecraft.core.Direction.UP,
        net.minecraft.core.Direction.NORTH,
        net.minecraft.core.Direction.SOUTH,
        net.minecraft.core.Direction.WEST,
        net.minecraft.core.Direction.EAST
    };

    /^* The render type of entities for a chunk render type, like NeoForge's {@code RenderTypeHelper}. ^/
    private static RenderType entityRenderType(RenderType type) {
        if (type == RenderType.translucent()) {
            return net.minecraft.client.renderer.Sheets.translucentCullBlockSheet();
        }
        if (type == RenderType.solid()) {
            return net.minecraft.client.renderer.Sheets.solidBlockSheet();
        }
        return net.minecraft.client.renderer.Sheets.cutoutBlockSheet();
    }

    /^* A swinging block reaches beyond its own position, which may be out of sight. ^/
    @Override
    public boolean shouldRenderOffScreen(DoorBlockEntity entity) {
        return true;
    }
    *///?}

    //? if neoforge {
    /** A swinging block reaches as far as the door is wide. */
    @Override
    public net.minecraft.world.phys.AABB getRenderBoundingBox(DoorBlockEntity entity) {
        return new net.minecraft.world.phys.AABB(entity.getBlockPos()).inflate(DoorWorld.maxSize() + 1);
    }
    //?}
}
