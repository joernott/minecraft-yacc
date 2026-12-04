package de.joernott.yacc.block;

import de.joernott.yacc.core.geometry.Shape;
import de.joernott.yacc.core.skin.SkinSlot;
import de.joernott.yacc.core.slab.SlabShapes;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;

/**
 * The anchor slab (sprint 27): a bottom or top slab with the anchor of the roofs in its middle, for a lightning rod or
 * weather vane on top of the bottom slab, or a lantern under the top slab. Placed like Minecraft's slabs.
 */
public class AnchorSlabBlock extends CopycatBlock implements SimpleWaterloggedBlock {
    public static final net.minecraft.world.level.block.state.properties.EnumProperty<Half> HALF =
            BlockStateProperties.HALF;
    public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;

    public AnchorSlabBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(HALF, Half.BOTTOM).setValue(WATERLOGGED, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(HALF, WATERLOGGED);
    }

    @Override
    public List<SkinSlot> slots() {
        return SlabShapes.SLOTS;
    }

    @Override
    protected Shape computeShape(BlockState state) {
        return SlabShapes.shape(state.getValue(HALF) == Half.TOP);
    }

    /** Like Minecraft's slabs: under a clicked ceiling or in the upper half of a clicked side it is a top slab. */
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockPos pos = context.getClickedPos();
        Direction face = context.getClickedFace();
        boolean top = face == Direction.DOWN
                || (face != Direction.UP && context.getClickLocation().y - pos.getY() > 0.5);
        FluidState fluid = context.getLevel().getFluidState(pos);
        return defaultBlockState()
                .setValue(HALF, top ? Half.TOP : Half.BOTTOM)
                .setValue(WATERLOGGED, fluid.getType() == Fluids.WATER);
    }

    @Override
    //? if >=1.21.2 {
    /*protected BlockState updateShape(
            BlockState state,
            net.minecraft.world.level.LevelReader level,
            net.minecraft.world.level.ScheduledTickAccess ticks,
            BlockPos pos,
            Direction direction,
            BlockPos neighborPos,
            BlockState neighborState,
            RandomSource random) {
    *///?} else {
    protected BlockState updateShape(
            BlockState state,
            Direction direction,
            BlockState neighborState,
            LevelAccessor level,
            BlockPos pos,
            BlockPos neighborPos) {
        LevelAccessor ticks = level;
    //?}
        if (state.getValue(WATERLOGGED)) {
            ticks.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        }
        return state;
    }

    @Override
    protected FluidState getFluidState(BlockState state) {
        return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
    }

    @Override
    public String brushKind() {
        return "slab";
    }
}
