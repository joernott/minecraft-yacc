package de.joernott.yacc.block;

import de.joernott.yacc.core.geometry.Heightfield;
import de.joernott.yacc.core.geometry.Shape;
import de.joernott.yacc.core.geometry.Side;
import de.joernott.yacc.core.roof.RoofCorner;
import de.joernott.yacc.core.roof.RoofShapes;
import de.joernott.yacc.core.skin.SkinSlot;
import java.util.List;
import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.pathfinder.PathComputationType;

/**
 * A roof block: a sloped heightfield from {@code core} with the skins slope, bottom and side. It is placed and
 * forms inner and outer corners like stairs ({@code facing} is the high side, {@code half = top} is upside down)
 * and can be waterlogged.
 */
public class RoofBlock extends CopycatBlock implements SimpleWaterloggedBlock {
    public static final net.minecraft.world.level.block.state.properties.DirectionProperty FACING =
            HorizontalDirectionalBlock.FACING;
    public static final net.minecraft.world.level.block.state.properties.EnumProperty<Half> HALF =
            BlockStateProperties.HALF;
    public static final net.minecraft.world.level.block.state.properties.EnumProperty<RoofCornerState> SHAPE =
            RoofCornerState.PROPERTY;
    public static final net.minecraft.world.level.block.state.properties.BooleanProperty WATERLOGGED =
            BlockStateProperties.WATERLOGGED;

    private final Function<RoofCorner, Heightfield> heightfields;
    private final String family;

    /**
     * @param family roofs of the same family (the same pitch) form corners with each other
     * @param heightfields the shape of the roof for each corner, with the high side in the north
     */
    public RoofBlock(Properties properties, String family, Function<RoofCorner, Heightfield> heightfields) {
        super(properties);
        this.family = family;
        this.heightfields = heightfields;
        registerDefaultState(stateDefinition
                .any()
                .setValue(FACING, Direction.NORTH)
                .setValue(HALF, Half.BOTTOM)
                .setValue(SHAPE, RoofCornerState.STRAIGHT)
                .setValue(WATERLOGGED, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, HALF, SHAPE, WATERLOGGED);
    }

    @Override
    public List<SkinSlot> slots() {
        return RoofShapes.ROOF_SLOTS;
    }

    @Override
    protected Shape computeShape(BlockState state) {
        return RoofShapes.shape(
                heightfields.apply(state.getValue(SHAPE).corner()),
                Side.values()[state.getValue(FACING).ordinal()],
                state.getValue(HALF) == Half.TOP);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Direction clicked = context.getClickedFace();
        BlockPos pos = context.getClickedPos();
        FluidState fluid = context.getLevel().getFluidState(pos);
        boolean bottom = clicked != Direction.DOWN
                && (clicked == Direction.UP || !(context.getClickLocation().y - pos.getY() > 0.5));
        BlockState state = defaultBlockState()
                .setValue(FACING, context.getHorizontalDirection())
                .setValue(HALF, bottom ? Half.BOTTOM : Half.TOP)
                .setValue(WATERLOGGED, fluid.getType() == Fluids.WATER);
        return state.setValue(SHAPE, corner(state, context.getLevel(), pos));
    }

    @Override
    protected BlockState updateShape(
            BlockState state,
            Direction direction,
            BlockState neighborState,
            LevelAccessor level,
            BlockPos pos,
            BlockPos neighborPos) {
        if (state.getValue(WATERLOGGED)) {
            level.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        }
        return direction.getAxis().isHorizontal()
                ? state.setValue(SHAPE, corner(state, level, pos))
                : super.updateShape(state, direction, neighborState, level, pos, neighborPos);
    }

    /**
     * True if this roof forms corners with the other block. Roofs of the same type do; mixed corners between
     * roof types follow in sprint 8.
     */
    protected boolean joins(BlockState other) {
        return other.getBlock() instanceof RoofBlock roof && roof.family.equals(family);
    }

    /** The family of the roof: roofs of the same pitch form corners and lead up to the same top roofs. */
    public String family() {
        return family;
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        super.onPlace(state, level, pos, oldState, movedByPiston);
        refreshTopRoofs(level, pos, state);
        if (oldState.getBlock() instanceof RoofBlock && oldState.getValue(HALF) != state.getValue(HALF)) {
            refreshTopRoofs(level, pos, oldState);
        }
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        super.onRemove(state, level, pos, newState, movedByPiston);
        if (!newState.is(this)) {
            refreshTopRoofs(level, pos, state);
        }
    }

    /** The top roofs that this roof may lead up to: above it on all four sides (below, if upside down). */
    private static void refreshTopRoofs(Level level, BlockPos pos, BlockState state) {
        if (level.isClientSide) {
            return;
        }
        BlockPos layer = state.getValue(HALF) == Half.BOTTOM ? pos.above() : pos.below();
        for (Direction side : Direction.Plane.HORIZONTAL) {
            TopRoofBlock.refresh(level, layer.relative(side));
        }
    }

    /** False for roofs that always stay straight themselves (the roof with window). */
    protected boolean formsCorners() {
        return true;
    }

    /** The corner a roof forms with its neighbours, like the shape of stairs. */
    protected RoofCornerState corner(BlockState state, BlockGetter level, BlockPos pos) {
        if (!formsCorners()) {
            return RoofCornerState.STRAIGHT;
        }
        Direction facing = state.getValue(FACING);
        BlockState behind = level.getBlockState(pos.relative(facing));
        if (joins(behind) && behind.getValue(HALF) == state.getValue(HALF)) {
            Direction other = behind.getValue(FACING);
            if (other.getAxis() != facing.getAxis() && canTakeShape(state, level, pos, other.getOpposite())) {
                return other == facing.getCounterClockWise() ? RoofCornerState.OUTER_LEFT : RoofCornerState.OUTER_RIGHT;
            }
        }
        BlockState front = level.getBlockState(pos.relative(facing.getOpposite()));
        if (joins(front) && front.getValue(HALF) == state.getValue(HALF)) {
            Direction other = front.getValue(FACING);
            if (other.getAxis() != facing.getAxis() && canTakeShape(state, level, pos, other)) {
                return other == facing.getCounterClockWise() ? RoofCornerState.INNER_LEFT : RoofCornerState.INNER_RIGHT;
            }
        }
        return RoofCornerState.STRAIGHT;
    }

    private boolean canTakeShape(BlockState state, BlockGetter level, BlockPos pos, Direction side) {
        BlockState neighbour = level.getBlockState(pos.relative(side));
        return !joins(neighbour)
                || neighbour.getValue(FACING) != state.getValue(FACING)
                || neighbour.getValue(HALF) != state.getValue(HALF);
    }

    @Override
    public BlockState rotateClockwise(BlockState state) {
        return state.setValue(FACING, state.getValue(FACING).getClockWise());
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    /** Like stairs: mirrored structures turn the roof and swap the corners as vanilla does. */
    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        Direction facing = state.getValue(FACING);
        RoofCornerState corner = state.getValue(SHAPE);
        if (mirror == Mirror.LEFT_RIGHT && facing.getAxis() == Direction.Axis.Z) {
            return state.rotate(Rotation.CLOCKWISE_180).setValue(SHAPE, corner.mirrored());
        }
        if (mirror == Mirror.FRONT_BACK && facing.getAxis() == Direction.Axis.X) {
            RoofCornerState mirrored =
                    corner == RoofCornerState.OUTER_LEFT || corner == RoofCornerState.OUTER_RIGHT
                            ? corner.mirrored()
                            : corner;
            return state.rotate(Rotation.CLOCKWISE_180).setValue(SHAPE, mirrored);
        }
        return super.mirror(state, mirror);
    }

    @Override
    protected FluidState getFluidState(BlockState state) {
        return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }
}
