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
 * A top roof: the cap that finishes a roof of odd width (concept, "Shape of top roofs"). The properties {@code
 * north}, {@code east}, {@code south} and {@code west} say to which sides the cap slopes down. They follow the roofs
 * of the same family around the block below (above, for an upside-down cap) whose high side faces the cap.
 */
public class TopRoofBlock extends CopycatBlock implements SimpleWaterloggedBlock {
    public static final EnumProperty<Half> HALF = BlockStateProperties.HALF;
    public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
    /** True if the cap sits at the height of roofs that end at half height (the wide roof) and starts there. */
    public static final BooleanProperty RAISED = BooleanProperty.create("raised");
    public static final Map<Direction, BooleanProperty> SLOPES = Map.of(
            Direction.NORTH, BlockStateProperties.NORTH,
            Direction.EAST, BlockStateProperties.EAST,
            Direction.SOUTH, BlockStateProperties.SOUTH,
            Direction.WEST, BlockStateProperties.WEST);
    /**
     * The low corners (task 9.16): a roof below rises to that corner only, like the inner corner of an L-shaped roof.
     * Only set where neither side next to the corner slopes.
     */
    public static final Map<Corner, BooleanProperty> LOW_CORNERS = Map.of(
            Corner.NORTH_EAST, BooleanProperty.create("north_east"),
            Corner.SOUTH_EAST, BooleanProperty.create("south_east"),
            Corner.SOUTH_WEST, BooleanProperty.create("south_west"),
            Corner.NORTH_WEST, BooleanProperty.create("north_west"));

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
        super(properties);
        this.family = family;
        this.pitch = pitch;
        this.raisedFamily = raisedFamily;
        this.raisedBase = raisedBase;
        BlockState state = stateDefinition
                .any()
                .setValue(HALF, Half.BOTTOM)
                .setValue(WATERLOGGED, false)
                .setValue(RAISED, false)
                .setValue(RoofBlock.ANCHOR, false);
        for (BooleanProperty slope : SLOPES.values()) {
            state = state.setValue(slope, false);
        }
        for (BooleanProperty corner : LOW_CORNERS.values()) {
            state = state.setValue(corner, false);
        }
        registerDefaultState(state);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(HALF, WATERLOGGED, RAISED, RoofBlock.ANCHOR);
        SLOPES.values().forEach(builder::add);
        LOW_CORNERS.values().forEach(builder::add);
    }

    /** The item shows a pyramid. */
    @Override
    public BlockState itemState() {
        BlockState state = defaultBlockState();
        for (BooleanProperty slope : SLOPES.values()) {
            state = state.setValue(slope, true);
        }
        return state;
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
        Set<Side> slopes = EnumSet.noneOf(Side.class);
        SLOPES.forEach((direction, property) -> {
            if (state.getValue(property)) {
                slopes.add(Side.values()[direction.ordinal()]);
            }
        });
        Set<Corner> low = EnumSet.noneOf(Corner.class);
        LOW_CORNERS.forEach((corner, property) -> {
            if (state.getValue(property)) {
                low.add(corner);
            }
        });
        double base = state.getValue(RAISED) ? raisedBase : 0;
        Shape shape = TopRoofShapes.shape(slopes, low, pitch, base, shingled, state.getValue(RoofBlock.ANCHOR));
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
                && SLOPES.keySet().stream().anyMatch(side -> leadsUp(level, pos, raisedFamily, half, side));
        BlockPos layer = raised ? pos : half == Half.BOTTOM ? pos.below() : pos.above();
        String leading = raised ? raisedFamily : family;
        state = state.setValue(RAISED, raised);
        // A side slopes if a roof leads up to it. Where no cap continues the ridge, it also slopes if a roof leads
        // up on the opposite side, or if a cap next to it continues the ridge across the side (tasks 9.17, 9.18):
        // roofs with tiles on one side only keep their ridges, also in the corner of an L
        Set<Direction> leads = EnumSet.noneOf(Direction.class);
        Set<Direction> caps = EnumSet.noneOf(Direction.class);
        for (Direction side : SLOPES.keySet()) {
            if (leadsUp(level, layer, leading, half, side)) {
                leads.add(side);
            }
            if (isCap(level, pos.relative(side), half)) {
                caps.add(side);
            }
        }
        for (Map.Entry<Direction, BooleanProperty> entry : SLOPES.entrySet()) {
            Direction side = entry.getKey();
            boolean slope = leads.contains(side)
                    || (!caps.contains(side)
                            && (leads.contains(side.getOpposite())
                                    || caps.contains(side.getClockWise())
                                    || caps.contains(side.getCounterClockWise())));
            state = state.setValue(entry.getValue(), slope);
        }
        for (Map.Entry<Corner, BooleanProperty> entry : LOW_CORNERS.entrySet()) {
            Direction a = direction(entry.getKey().northSouth());
            Direction b = direction(entry.getKey().eastWest());
            boolean sloped = state.getValue(SLOPES.get(a)) || state.getValue(SLOPES.get(b));
            // Between two caps the ridges meet: the corner between them is low, as in the inside of an L
            boolean low = !sloped
                    && ((caps.contains(a) && caps.contains(b))
                            || highCorner(roof(level, layer.relative(a).relative(b), leading, half), a.getOpposite(), b.getOpposite())
                            || highCorner(roof(level, layer.relative(a), leading, half), a.getOpposite(), b)
                            || highCorner(roof(level, layer.relative(b), leading, half), a, b.getOpposite()));
            state = state.setValue(entry.getValue(), low);
        }
        // Nothing leads up (task 9.17): the cap slopes to every side without a cap next to it, so a lone cap is a
        // pyramid and a row of caps a ridge with hipped ends
        if (leads.isEmpty() && LOW_CORNERS.values().stream().noneMatch(state::getValue)) {
            for (Map.Entry<Direction, BooleanProperty> entry : SLOPES.entrySet()) {
                state = state.setValue(entry.getValue(), !isCap(level, pos.relative(entry.getKey()), half));
            }
        }
        return state;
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
        return switch (roof.getValue(RoofBlock.SHAPE).corner()) {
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
        return switch (roof.getValue(RoofBlock.SHAPE).corner()) {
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
        BlockState rotated = state;
        for (Map.Entry<Direction, BooleanProperty> entry : SLOPES.entrySet()) {
            rotated = rotated.setValue(SLOPES.get(rotation.rotate(entry.getKey())), state.getValue(entry.getValue()));
        }
        for (Map.Entry<Corner, BooleanProperty> entry : LOW_CORNERS.entrySet()) {
            Corner corner = Corner.of(
                    side(rotation.rotate(direction(entry.getKey().northSouth()))),
                    side(rotation.rotate(direction(entry.getKey().eastWest()))));
            rotated = rotated.setValue(LOW_CORNERS.get(corner), state.getValue(entry.getValue()));
        }
        return rotated;
    }

    private static Side side(Direction direction) {
        return Side.values()[direction.ordinal()];
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        BlockState mirrored = state;
        for (Map.Entry<Direction, BooleanProperty> entry : SLOPES.entrySet()) {
            mirrored = mirrored.setValue(SLOPES.get(mirror.mirror(entry.getKey())), state.getValue(entry.getValue()));
        }
        for (Map.Entry<Corner, BooleanProperty> entry : LOW_CORNERS.entrySet()) {
            Corner corner = Corner.of(
                    side(mirror.mirror(direction(entry.getKey().northSouth()))),
                    side(mirror.mirror(direction(entry.getKey().eastWest()))));
            mirrored = mirrored.setValue(LOW_CORNERS.get(corner), state.getValue(entry.getValue()));
        }
        return mirrored;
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
