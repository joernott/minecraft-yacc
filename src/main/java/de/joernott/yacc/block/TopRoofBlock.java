package de.joernott.yacc.block;

import de.joernott.yacc.core.geometry.Shape;
import de.joernott.yacc.core.geometry.Side;
import de.joernott.yacc.core.roof.RoofShapes;
import de.joernott.yacc.core.roof.TopRoofShapes;
import de.joernott.yacc.core.roof.TopRoofShapes.Corner;
import de.joernott.yacc.core.skin.SkinSlot;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.pathfinder.PathComputationType;

/**
 * A top roof: the cap that finishes a roof of odd width (concept, "Shape of top roofs"). The property {@code form}
 * says to which sides the cap slopes down and which of its corners are low. It follows the roofs of the same family
 * around the block below (above, for an upside-down cap) whose high side faces the cap.
 */
public class TopRoofBlock extends CopycatBlock implements SimpleWaterloggedBlock {
    public static final EnumProperty<Half> HALF = BlockStateProperties.HALF;
    public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
    /** True if the cap sits at the height of roofs that end at half height (the wide roof) and starts there. */
    public static final BooleanProperty RAISED = BooleanProperty.create("raised");
    /**
     * The sloped sides and the low corners (task 36.3). A corner is low (task 9.16) if a roof below rises to that
     * corner only, like the inner corner of an L-shaped roof; only where neither side next to the corner slopes.
     * Until 0.6.0 these were the eight boolean properties {@code north} ... {@code north_west}.
     */
    public static final EnumProperty<TopRoofForm> FORM = TopRoofForm.PROPERTY;

    private static final List<Direction> SIDES =
            List.of(Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST);

    /** True if the cap slopes down to the side. */
    public static boolean slopes(BlockState state, Direction side) {
        return state.getValue(FORM).slopes(side(side));
    }

    /** True if the corner of the cap is low. */
    public static boolean low(BlockState state, Corner corner) {
        return state.getValue(FORM).low().contains(corner);
    }

    private final String family;
    private final double pitch;
    private final String raisedFamily;
    private final double raisedBase;
    private boolean shingled;

    /**
     * @param family the roofs around the block below that lead up to this cap
     * @param pitch the height the roofs gain per block (1 for the 45° roof)
     */
    public TopRoofBlock(Properties properties, String family, double pitch) {
        this(properties, family, pitch, null, 0);
    }

    /**
     * @param raisedFamily roofs next to the cap at the same height that lead up to it, or null
     * @param raisedBase the height at which these roofs end (and the raised cap starts)
     */
    /** The shingled version of this cap (one row of tiles on each slope). */
    public TopRoofBlock shingled() {
        shingled = true;
        return this;
    }

    public TopRoofBlock(Properties properties, String family, double pitch, String raisedFamily, double raisedBase) {
        // No mobs spawn on roofs (task 36.5)
        super(properties.isValidSpawn((state, level, pos, type) -> false));
        this.family = family;
        this.pitch = pitch;
        this.raisedFamily = raisedFamily;
        this.raisedBase = raisedBase;
        BlockState state = stateDefinition
                .any()
                .setValue(HALF, Half.BOTTOM)
                .setValue(WATERLOGGED, false)
                .setValue(RAISED, false)
                .setValue(RoofBlock.ANCHOR, false)
                .setValue(FORM, TopRoofForm.FLAT);
        registerDefaultState(state);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(HALF, WATERLOGGED, RAISED, RoofBlock.ANCHOR, FORM);
    }

    /** The item shows a pyramid. */
    @Override
    public BlockState itemState() {
        return defaultBlockState().setValue(FORM, TopRoofForm.NESW);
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
        TopRoofForm form = state.getValue(FORM);
        double base = state.getValue(RAISED) ? raisedBase : 0;
        Shape shape = TopRoofShapes.shape(
                form.slopes(), form.low(), pitch, base, shingled, state.getValue(RoofBlock.ANCHOR));
        return state.getValue(HALF) == Half.TOP ? shape.mirrorY() : shape;
    }

    @Override
    protected Shape computeSolid(BlockState state) {
        TopRoofForm form = state.getValue(FORM);
        double base = state.getValue(RAISED) ? raisedBase : 0;
        Shape shape = TopRoofShapes.solid(
                form.slopes(), form.low(), pitch, base, shingled, state.getValue(RoofBlock.ANCHOR));
        return state.getValue(HALF) == Half.TOP ? shape.mirrorY() : shape;
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Direction clicked = context.getClickedFace();
        BlockPos pos = context.getClickedPos();
        boolean bottom = clicked != Direction.DOWN
                && (clicked == Direction.UP || !(context.getClickLocation().y - pos.getY() > 0.5));
        BlockState state = defaultBlockState()
                .setValue(HALF, bottom ? Half.BOTTOM : Half.TOP)
                .setValue(WATERLOGGED, context.getLevel().getFluidState(pos).getType() == Fluids.WATER);
        return withSlopes(state, context.getLevel(), pos);
    }

    /**
     * The state with the slopes that the roofs around it lead to: roofs of the raised family next to it at the same
     * height if there are any, otherwise the roofs around the block below (above, if upside down).
     */
    public BlockState withSlopes(BlockState state, BlockGetter level, BlockPos pos) {
        Half half = state.getValue(HALF);
        boolean raised = raisedFamily != null
                && SIDES.stream().anyMatch(side -> leadsUp(level, pos, raisedFamily, half, side));
        BlockPos layer = raised ? pos : half == Half.BOTTOM ? pos.below() : pos.above();
        String leading = raised ? raisedFamily : family;
        state = state.setValue(RAISED, raised);
        // A side slopes if a roof leads up to it. Where no cap continues the ridge, it also slopes if a roof leads
        // up on the opposite side, or if a cap next to it continues the ridge across the side (tasks 9.17, 9.18):
        // roofs with tiles on one side only keep their ridges, also in the corner of an L
        Set<Direction> leads = EnumSet.noneOf(Direction.class);
        Set<Direction> caps = EnumSet.noneOf(Direction.class);
        for (Direction side : SIDES) {
            if (leadsUp(level, layer, leading, half, side)) {
                leads.add(side);
            }
            if (isCap(level, pos.relative(side), half)) {
                caps.add(side);
            }
        }
        Set<Side> slopes = EnumSet.noneOf(Side.class);
        for (Direction side : SIDES) {
            boolean slope = leads.contains(side)
                    || (!caps.contains(side)
                            && (leads.contains(side.getOpposite())
                                    || caps.contains(side.getClockWise())
                                    || caps.contains(side.getCounterClockWise())));
            if (slope) {
                slopes.add(side(side));
            }
        }
        Set<Corner> lows = EnumSet.noneOf(Corner.class);
        for (Corner corner : Corner.values()) {
            Direction a = direction(corner.northSouth());
            Direction b = direction(corner.eastWest());
            boolean sloped = slopes.contains(corner.northSouth()) || slopes.contains(corner.eastWest());
            // Between two caps the ridges meet: the corner between them is low, as in the inside of an L
            boolean low = !sloped
                    && ((caps.contains(a) && caps.contains(b))
                            || highCorner(roof(level, layer.relative(a).relative(b), leading, half), a.getOpposite(), b.getOpposite())
                            || highCorner(roof(level, layer.relative(a), leading, half), a.getOpposite(), b)
                            || highCorner(roof(level, layer.relative(b), leading, half), a, b.getOpposite()));
            if (low) {
                lows.add(corner);
            }
        }
        // Nothing leads up (task 9.17): the cap slopes to every side without a cap next to it, so a lone cap is a
        // pyramid and a row of caps a ridge with hipped ends
        if (leads.isEmpty() && lows.isEmpty()) {
            slopes.clear();
            for (Direction side : SIDES) {
                if (!isCap(level, pos.relative(side), half)) {
                    slopes.add(side(side));
                }
            }
        }
        return state.setValue(FORM, TopRoofForm.of(slopes, lows));
    }

    /** True if there is a cap at that position, the same way up. */
    private static boolean isCap(BlockGetter level, BlockPos pos, Half half) {
        BlockState state = level.getBlockState(pos);
        return state.getBlock() instanceof TopRoofBlock && state.getValue(HALF) == half;
    }

    private static Direction direction(Side side) {
        return Direction.values()[side.ordinal()];
    }

    /** True if the roof on that side of {@code layer} belongs to the family and rises along the side facing the cap. */
    private static boolean leadsUp(BlockGetter level, BlockPos layer, String family, Half half, Direction side) {
        BlockState neighbour = roof(level, layer.relative(side), family, half);
        return neighbour != null && highSide(neighbour, side.getOpposite());
    }

    /** The roof of the family at that position, or null. */
    private static BlockState roof(BlockGetter level, BlockPos pos, String family, Half half) {
        BlockState state = level.getBlockState(pos);
        return state.getBlock() instanceof RoofBlock roof
                        && roof.family().equals(family)
                        && state.getValue(RoofBlock.HALF) == half
                ? state
                : null;
    }

    /** True if the roof is high along the whole side: a straight roof facing that way or an inner corner. */
    private static boolean highSide(BlockState roof, Direction side) {
        Direction facing = roof.getValue(RoofBlock.FACING);
        return switch (RoofBlock.corner(roof)) {
            case STRAIGHT -> facing == side;
            case INNER_LEFT -> facing == side || facing.getCounterClockWise() == side;
            case INNER_RIGHT -> facing == side || facing.getClockWise() == side;
            case OUTER_LEFT, OUTER_RIGHT -> false;
        };
    }

    /** True if the roof (or null) is high at its corner between the sides a and b. */
    private static boolean highCorner(BlockState roof, Direction a, Direction b) {
        if (roof == null) {
            return false;
        }
        Direction facing = roof.getValue(RoofBlock.FACING);
        return switch (RoofBlock.corner(roof)) {
            case OUTER_LEFT -> Set.of(facing, facing.getCounterClockWise()).equals(Set.of(a, b));
            case OUTER_RIGHT -> Set.of(facing, facing.getClockWise()).equals(Set.of(a, b));
            default -> highSide(roof, a) || highSide(roof, b);
        };
    }

    /** Updates the slopes of the top roof at {@code pos}, if there is one. */
    public static void refresh(LevelAccessor level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        if (state.getBlock() instanceof TopRoofBlock top) {
            BlockState updated = top.withSlopes(state, level, pos);
            if (updated != state) {
                level.setBlock(pos, updated, Block.UPDATE_ALL);
            }
        }
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        super.onPlace(state, level, pos, oldState, movedByPiston);
        if (!level.isClientSide() && !oldState.is(this)) {
            refresh(level, pos);
        }
    }

    /**
     * A cap saved by 0.6.0 or older has lost its form, which was eight properties then (task 36.3): its block entity
     * asks for this tick when it is loaded, and the form is taken from the roofs around the cap again.
     */
    @Override
    protected void tick(BlockState state, net.minecraft.server.level.ServerLevel level, BlockPos pos, RandomSource random) {
        if (level.getBlockEntity(pos) instanceof de.joernott.yacc.blockentity.CopycatBlockEntity entity
                && entity.outdated()) {
            entity.setCurrent();
            refresh(level, pos);
        }
        super.tick(level.getBlockState(pos), level, pos, random);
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
        return withSlopes(state, level, pos);
    }

    @Override
    public BlockState rotateClockwise(BlockState state) {
        return rotate(state, Rotation.CLOCKWISE_90);
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        return moved(state, rotation::rotate);
    }

    /** The state with its slopes and low corners moved to where {@code move} takes their sides. */
    private static BlockState moved(BlockState state, java.util.function.UnaryOperator<Direction> move) {
        TopRoofForm form = state.getValue(FORM);
        Set<Side> slopes = EnumSet.noneOf(Side.class);
        for (Side slope : form.slopes()) {
            slopes.add(side(move.apply(direction(slope))));
        }
        Set<Corner> low = EnumSet.noneOf(Corner.class);
        for (Corner corner : form.low()) {
            low.add(Corner.of(
                    side(move.apply(direction(corner.northSouth()))),
                    side(move.apply(direction(corner.eastWest())))));
        }
        return state.setValue(FORM, TopRoofForm.of(slopes, low));
    }

    private static Side side(Direction direction) {
        return Side.values()[direction.ordinal()];
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        return moved(state, mirror::mirror);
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

    @Override
    public boolean connectsTextures() {
        return true;
    }
}
