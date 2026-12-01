package de.joernott.yacc.client.neoforge;

//? if neoforge {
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
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.client.RenderTypeHelper;
import net.neoforged.neoforge.client.model.data.ModelData;

/**
 * Draws door blocks while they swing (task 11.4): the block's own model, turned around the axis of its wing from
 * where it was to where it is now. Meanwhile the static model is hidden ({@link DoorBlockEntity#getModelData}).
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
        ModelData data = entity.modelData(false);
        pose.pushPose();
        pose.translate(swing.axisX(), swing.axisY(), swing.axisZ());
        pose.mulPose(Axis.of(swing.axis().step()).rotationDegrees(angle));
        pose.translate(-swing.axisX(), -swing.axisY(), -swing.axisZ());
        for (RenderType type : model.getRenderTypes(state, RandomSource.create(42), data)) {
            dispatcher
                    .getModelRenderer()
                    .renderModel(
                            pose.last(),
                            buffers.getBuffer(RenderTypeHelper.getEntityRenderType(type, false)),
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
        pose.popPose();
    }

    /** A swinging block reaches as far as the door is wide. */
    @Override
    public AABB getRenderBoundingBox(DoorBlockEntity entity) {
        return new AABB(entity.getBlockPos()).inflate(DoorWorld.maxSize() + 1);
    }
}
//?}
