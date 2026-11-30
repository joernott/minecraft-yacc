package de.joernott.yacc.block;

import de.joernott.yacc.blockentity.CopycatBlockEntity;
import de.joernott.yacc.core.geometry.Box;
import de.joernott.yacc.core.geometry.Shape;
import de.joernott.yacc.core.skin.SkinSlot;
import de.joernott.yacc.menu.CopycatMenu;
import de.joernott.yacc.platform.Platform;
import de.joernott.yacc.skin.SkinActions;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * The base of all yacc blocks: skin slots, the shape from {@code core}, the dialog, skins by right-click,
 * drops and light from skins.
 */
public abstract class CopycatBlock extends Block implements EntityBlock {
    private final Map<BlockState, Shape> shapes = new ConcurrentHashMap<>();
    private final Map<BlockState, VoxelShape> voxelShapes = new ConcurrentHashMap<>();
    private final Map<BlockState, VoxelShape> occlusionShapes = new ConcurrentHashMap<>();

    protected CopycatBlock(Properties properties) {
        super(properties);
    }

    /** The skin slots of the block, in the order of the dialog. */
    public abstract List<SkinSlot> slots();

    /** The block state that the item shows. */
    public BlockState itemState() {
        return defaultBlockState();
    }

    /** The shape of a block state, turned and mirrored as the state requires. Computed once per state. */
    protected abstract Shape computeShape(BlockState state);

    /** The shape of a block state (cached). */
    public final Shape shape(BlockState state) {
        return shapes.computeIfAbsent(state, this::computeShape);
    }

    /**
     * The block state after a quarter turn clockwise, used by the dialog and by wrenches. The default turns the
     * horizontal {@code facing}, if the block has one.
     */
    public BlockState rotateClockwise(BlockState state) {
        if (state.hasProperty(HorizontalDirectionalBlock.FACING)) {
            return state.setValue(
                    HorizontalDirectionalBlock.FACING,
                    state.getValue(HorizontalDirectionalBlock.FACING).getClockWise());
        }
        return state;
    }

    /**
     * Turns the block in the world a quarter turn clockwise (dialog and wrench). Blocks that belong to a larger
     * structure (doors) turn the whole structure.
     *
     * @param player the player who turns it, or null
     * @return true if the block can be turned
     */
    public boolean rotateInLevel(Level level, BlockPos pos, BlockState state, Player player) {
        BlockState rotated = rotateClockwise(state);
        if (rotated != state && !level.isClientSide) {
            level.setBlock(pos, rotated, Block.UPDATE_ALL);
            level.playSound(null, pos, SoundEvents.ITEM_FRAME_ROTATE_ITEM, SoundSource.BLOCKS, 0.5f, 0.8f);
        }
        return true;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new CopycatBlockEntity(pos, state);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return voxelShape(state);
    }

    @Override
    protected VoxelShape getCollisionShape(
            BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return voxelShape(state);
    }

    private VoxelShape voxelShape(BlockState state) {
        return voxelShapes.computeIfAbsent(state, s -> toVoxelShape(shape(s).boxes()));
    }

    private static VoxelShape toVoxelShape(List<Box> boxes) {
        VoxelShape result = net.minecraft.world.phys.shapes.Shapes.empty();
        for (Box box : boxes) {
            result = net.minecraft.world.phys.shapes.Shapes.or(
                    result,
                    net.minecraft.world.phys.shapes.Shapes.box(
                            box.minX(), box.minY(), box.minZ(), box.maxX(), box.maxY(), box.maxZ()));
        }
        return result.optimize();
    }

    /**
     * Light is blocked by the shape, like stairs. Full blocks behave like normal full blocks, so that the light of
     * a glowing skin leaves them like the light of glowstone.
     */
    @Override
    protected boolean useShapeForLightOcclusion(BlockState state) {
        return !isFullCube();
    }

    /**
     * True if every state of the block is a full cube. Minecraft asks for the light occlusion while it creates the
     * block states, before the shapes can be computed, so the blocks declare it.
     */
    protected boolean isFullCube() {
        return false;
    }

    @Override
    protected VoxelShape getOcclusionShape(BlockState state, BlockGetter level, BlockPos pos) {
        return occlusionShapes.computeIfAbsent(state, s -> toVoxelShape(shape(s).occlusion()));
    }

    @Override
    protected ItemInteractionResult useItemOn(
            ItemStack stack,
            BlockState state,
            Level level,
            BlockPos pos,
            Player player,
            InteractionHand hand,
            BlockHitResult hit) {
        return SkinActions.applySkin(level, pos, player, hand, stack, hit)
                ? ItemInteractionResult.sidedSuccess(level.isClientSide)
                : ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    @Override
    protected InteractionResult useWithoutItem(
            BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!player.isShiftKeyDown()) {
            return InteractionResult.PASS;
        }
        if (player instanceof ServerPlayer serverPlayer) {
            CopycatMenu.open(serverPlayer, pos);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock())) {
            if (level.getBlockEntity(pos) instanceof CopycatBlockEntity entity) {
                for (int i = 0; i < entity.getContainerSize(); i++) {
                    Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), entity.getItem(i));
                }
            }
            Platform.INSTANCE.setDynamicLight(level, pos, 0);
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }

    //? if neoforge {
    @Override
    public boolean hasDynamicLightEmission(BlockState state) {
        return true;
    }

    @Override
    public int getLightEmission(BlockState state, BlockGetter level, BlockPos pos) {
        return Platform.INSTANCE.dynamicLight(level, pos);
    }
    //?}
}
