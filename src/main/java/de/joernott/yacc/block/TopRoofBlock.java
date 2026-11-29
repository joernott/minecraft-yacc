package de.joernott.yacc.block;

import de.joernott.yacc.core.geometry.Shape;
import de.joernott.yacc.core.geometry.Side;
import de.joernott.yacc.core.roof.RoofShapes;
import de.joernott.yacc.core.roof.TopRoofShapes;
import de.joernott.yacc.core.skin.SkinSlot;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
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
                .setValue(RAISED, false);
        for (BooleanProperty slope : SLOPES.values()) {
            state = state.setValue(slope, false);
        }
        registerDefaultState(state);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(HALF, WATERLOGGED, RAISED);
        SLOPES.values().forEach(builder::add);
    }

    @Override
    public List<SkinSlot> slots() {
        return RoofShapes.ROOF_SLOTS;
    }

    @Override
    protected Shape computeShape(BlockState state) {
        Set<Side> slopes = EnumSet.noneOf(Side.class);
        SLOPES.forEach((direction, property) -> {
            if (state.getValue(property)) {
                slopes.add(Side.values()[direction.ordinal()]);
            }
        });
        double base = state.getValue(RAISED) ? raisedBase : 0;
        Shape shape = TopRoofShapes.cap(slopes, pitch, base, shingled).shape(RoofShapes.BOTTOM, RoofShapes.SIDE);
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
        for (Map.Entry<Direction, BooleanProperty> entry : SLOPES.entrySet()) {
            state = state.setValue(entry.getValue(), leadsUp(level, layer, leading, half, entry.getKey()));
        }
        return state;
    }

    /** True if the roof on that side of {@code layer} belongs to the family and its high side faces the cap. */
    private static boolean leadsUp(BlockGetter level, BlockPos layer, String family, Half half, Direction side) {
        BlockState neighbour = level.getBlockState(layer.relative(side));
        return neighbour.getBlock() instanceof RoofBlock roof
                && roof.family().equals(family)
                && neighbour.getValue(RoofBlock.HALF) == half
                && neighbour.getValue(RoofBlock.FACING) == side.getOpposite();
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
        if (!level.isClientSide && !oldState.is(this)) {
            refresh(level, pos);
        }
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
        return rotated;
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        BlockState mirrored = state;
        for (Map.Entry<Direction, BooleanProperty> entry : SLOPES.entrySet()) {
            mirrored = mirrored.setValue(SLOPES.get(mirror.mirror(entry.getKey())), state.getValue(entry.getValue()));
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
}
