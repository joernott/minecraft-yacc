package de.joernott.yacc.block;

import java.util.Map;
import de.joernott.yacc.core.geometry.Shape;
import de.joernott.yacc.core.geometry.Side;
import de.joernott.yacc.core.roof.RoofCorner;
import de.joernott.yacc.core.roof.RoofProfile;
import de.joernott.yacc.core.roof.RoofShapes;
import de.joernott.yacc.core.skin.SkinSlot;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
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
    public static final net.minecraft.world.level.block.state.properties.EnumProperty<Direction> FACING =
            HorizontalDirectionalBlock.FACING;
    public static final net.minecraft.world.level.block.state.properties.EnumProperty<Half> HALF =
            BlockStateProperties.HALF;
    public static final net.minecraft.world.level.block.state.properties.EnumProperty<RoofCornerState> SHAPE =
            RoofCornerState.PROPERTY;
    public static final net.minecraft.world.level.block.state.properties.BooleanProperty WATERLOGGED =
            BlockStateProperties.WATERLOGGED;
    public static final net.minecraft.world.level.block.state.properties.EnumProperty<RoofProfileState> PARTNER =
            RoofProfileState.PROPERTY;

    private final RoofProfile profile;
    private final boolean shingled;

    /**
     * @param profile the height of the roof along its slope; roofs of the same family form corners with each
     *     other, and the parts at the eaves of different families form mixed corners
     */
    public RoofBlock(Properties properties, RoofProfile profile) {
        this(properties, profile, false);
    }

    /** @param shingled true for the shingled version (two rows of tiles, raised hips on outer corners) */
    public RoofBlock(Properties properties, RoofProfile profile, boolean shingled) {
        super(properties);
        this.profile = profile;
        this.shingled = shingled;
        registerDefaultState(stateDefinition
                .any()
                .setValue(FACING, Direction.NORTH)
                .setValue(HALF, Half.BOTTOM)
                .setValue(SHAPE, RoofCornerState.STRAIGHT)
                .setValue(PARTNER, RoofProfileState.of(profile))
                .setValue(WATERLOGGED, false)
                .setValue(ANCHOR, false));
    }

    /** The anchor in the middle of the block (sprint 21), set in the dialog. */
    public static final net.minecraft.world.level.block.state.properties.BooleanProperty ANCHOR =
            net.minecraft.world.level.block.state.properties.BooleanProperty.create("anchor");

    /** True if the block can have an anchor (all roofs except the window roof, whose glass is in the middle). */
    public boolean supportsAnchor() {
        return true;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(FACING, HALF, SHAPE, PARTNER, WATERLOGGED, ANCHOR);
    }

    /** The profile of the roof along its slope. */
    public RoofProfile profile() {
        return profile;
    }

    @Override
    public List<SkinSlot> slots() {
        return shingled ? RoofShapes.SHINGLED_ROOF_SLOTS : RoofShapes.ROOF_SLOTS;
    }

    /** Before sprint 17 the side skin covered all walls, and the ridge tiles showed the slope. */
    @Override
    public Map<String, String> legacySlots() {
        return Map.of(RoofShapes.SIDE, RoofShapes.BACK);
    }

    @Override
    public Map<String, String> legacyFollows() {
        return Map.of(
                RoofShapes.LEFT, RoofShapes.BACK,
                RoofShapes.RIGHT, RoofShapes.BACK,
                RoofShapes.RIDGE, RoofShapes.SLOPE);
    }

    @Override
    protected Shape computeShape(BlockState state) {
        RoofProfile partner = state.getValue(PARTNER).profile();
        RoofCorner corner = state.getValue(SHAPE).corner();
        var surface = RoofShapes.corner(profile, partner, corner);
        Shape local = shingled
                ? RoofShapes.shingledShape(profile, partner, corner)
                : surface.shape(RoofShapes.BOTTOM, RoofShapes.SIDE);
        return RoofShapes.shape(
                local,
                surface,
                Side.values()[state.getValue(FACING).ordinal()],
                state.getValue(HALF) == Half.TOP,
                state.getValue(ANCHOR));
    }

    /** Context: ridge tiles along the high side of a shingled roof (task 34.2). */
    public static final int RIDGE_MAIN = 1;

    /** Context: ridge tiles along the second high side of a shingled inner corner. */
    public static final int RIDGE_SECOND = 2;

    /**
     * A shingled roof whose high side meets the high side of the same roof, back to back, carries one half of a
     * ridge there (task 34.2): roofs of even width have no top roof that could.
     */
    @Override
    public int context(BlockGetter level, BlockPos pos, BlockState state) {
        if (!shingled || !profile.ridged()) {
            return 0;
        }
        List<Direction> high = highSides(state);
        int context = 0;
        for (int i = 0; i < high.size(); i++) {
            Direction side = high.get(i);
            BlockState neighbour = level.getBlockState(pos.relative(side));
            if (neighbour.getBlock() == this
                    && neighbour.getValue(HALF) == state.getValue(HALF)
                    && highSides(neighbour).contains(side.getOpposite())) {
                context |= i == 0 ? RIDGE_MAIN : RIDGE_SECOND;
            }
        }
        return context;
    }

    /**
     * The sides along which the roof has its full height: the side it faces, and for inner corners between roofs of
     * the same profile the second high side. None for outer corners, which are high in one corner only.
     */
    private List<Direction> highSides(BlockState state) {
        Direction facing = state.getValue(FACING);
        boolean same = state.getValue(PARTNER).profile() == profile;
        return switch (state.getValue(SHAPE).corner()) {
            case STRAIGHT -> List.of(facing);
            case INNER_LEFT -> same ? List.of(facing, facing.getCounterClockWise()) : List.of(facing);
            case INNER_RIGHT -> same ? List.of(facing, facing.getClockWise()) : List.of(facing);
            case OUTER_LEFT, OUTER_RIGHT -> List.of();
        };
    }

    @Override
    protected List<de.joernott.yacc.core.geometry.Face> contextFaces(BlockState state, int context) {
        return RoofShapes.ridgeHalves(
                profile,
                state.getValue(SHAPE).corner(),
                Side.values()[state.getValue(FACING).ordinal()],
                state.getValue(HALF) == Half.TOP,
                (context & RIDGE_MAIN) != 0,
                (context & RIDGE_SECOND) != 0);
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
        return withCorner(state, context.getLevel(), pos);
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
        if (direction.getAxis().isHorizontal()) {
            return withCorner(state, level, pos);
        }
        //? if >=1.21.2 {
        /*return super.updateShape(state, level, ticks, pos, direction, neighborPos, neighborState, random);
        *///?} else {
        return super.updateShape(state, direction, neighborState, level, pos, neighborPos);
        //?}
    }

    /**
     * True if this roof forms corners with the other block. Roofs of the same type do; mixed corners between
     * roof types follow in sprint 8.
     */
    protected boolean joins(BlockState other) {
        return other.getBlock() instanceof RoofBlock roof && profile.joins(roof.profile);
    }

    /** The family of the roof: roofs of the same pitch form corners and lead up to the same top roofs. */
    public String family() {
        return profile.family();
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
    protected void removed(BlockState state, Level level, BlockPos pos) {
        super.removed(state, level, pos);
        refreshTopRoofs(level, pos, state);
    }

    /**
     * The top roofs that this roof may lead up to: above it on all four sides and diagonally (below, if upside
     * down), and diagonally next to it (raised caps on wide roofs; the caps next to it are updated by Minecraft).
     */
    private static void refreshTopRoofs(Level level, BlockPos pos, BlockState state) {
        if (level.isClientSide()) {
            return;
        }
        BlockPos layer = state.getValue(HALF) == Half.BOTTOM ? pos.above() : pos.below();
        for (Direction side : Direction.Plane.HORIZONTAL) {
            TopRoofBlock.refresh(level, layer.relative(side));
            TopRoofBlock.refresh(level, layer.relative(side).relative(side.getClockWise()));
            TopRoofBlock.refresh(level, pos.relative(side).relative(side.getClockWise()));
        }
    }

    /** False for roofs that always stay straight themselves (the roof with window). */
    protected boolean formsCorners() {
        return true;
    }

    /**
     * The state with the corner the roof forms with its neighbours, like the shape of stairs, and the profile of
     * the roof on the other side of the corner.
     */
    protected BlockState withCorner(BlockState state, BlockGetter level, BlockPos pos) {
        BlockState straight =
                state.setValue(SHAPE, RoofCornerState.STRAIGHT).setValue(PARTNER, RoofProfileState.of(profile));
        if (!formsCorners()) {
            return straight;
        }
        Direction facing = state.getValue(FACING);
        BlockState behind = level.getBlockState(pos.relative(facing));
        if (joins(behind) && behind.getValue(HALF) == state.getValue(HALF)) {
            Direction other = behind.getValue(FACING);
            if (other.getAxis() != facing.getAxis() && canTakeShape(state, level, pos, other.getOpposite())) {
                return corner(state, behind, other == facing.getCounterClockWise()
                        ? RoofCornerState.OUTER_LEFT
                        : RoofCornerState.OUTER_RIGHT);
            }
        }
        BlockState front = level.getBlockState(pos.relative(facing.getOpposite()));
        if (joins(front) && front.getValue(HALF) == state.getValue(HALF)) {
            Direction other = front.getValue(FACING);
            if (other.getAxis() != facing.getAxis() && canTakeShape(state, level, pos, other)) {
                return corner(state, front, other == facing.getCounterClockWise()
                        ? RoofCornerState.INNER_LEFT
                        : RoofCornerState.INNER_RIGHT);
            }
        }
        return straight;
    }

    private static BlockState corner(BlockState state, BlockState partner, RoofCornerState corner) {
        RoofProfile other = ((RoofBlock) partner.getBlock()).profile;
        return state.setValue(SHAPE, corner).setValue(PARTNER, RoofProfileState.of(other));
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

    @Override
    public String brushKind() {
        return "roof";
    }
}
