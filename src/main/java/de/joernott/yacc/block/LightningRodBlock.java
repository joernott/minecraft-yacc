package de.joernott.yacc.block;

import de.joernott.yacc.core.geometry.Shape;
import de.joernott.yacc.core.geometry.Side;
import de.joernott.yacc.core.rod.RodShapes;
import de.joernott.yacc.core.skin.SkinSlot;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;

/**
 * A copycat of Minecraft's lightning rod (sprint 20): the same shape and the same behaviour. It points away from the
 * face it is placed on. During a thunderstorm it attracts lightning (it is a point of interest of the type lightning
 * rod, see {@link #registerPointsOfInterest}), and when it is struck it gives a redstone signal of 15 for 8 ticks.
 */
public class LightningRodBlock extends CopycatBlock implements SimpleWaterloggedBlock {
    public static final net.minecraft.world.level.block.state.properties.EnumProperty<Direction> FACING =
            BlockStateProperties.FACING;
    public static final BooleanProperty POWERED = BlockStateProperties.POWERED;
    public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;

    /** How long the rod gives a signal after a strike, like Minecraft's rod. */
    private static final int SIGNAL_TICKS = 8;

    public LightningRodBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition
                .any()
                .setValue(FACING, Direction.UP)
                .setValue(POWERED, false)
                .setValue(WATERLOGGED, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(FACING, POWERED, WATERLOGGED);
    }

    @Override
    public List<SkinSlot> slots() {
        return RodShapes.LIGHTNING_ROD_SLOTS;
    }

    @Override
    protected Shape computeShape(BlockState state) {
        return RodShapes.lightningRod(Side.values()[state.getValue(FACING).ordinal()]);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        FluidState fluid = context.getLevel().getFluidState(context.getClickedPos());
        return defaultBlockState()
                .setValue(FACING, context.getClickedFace())
                .setValue(WATERLOGGED, fluid.getType() == Fluids.WATER);
    }

    /** The dialog and the wrench turn the rod through all six directions. */
    @Override
    public BlockState rotateClockwise(BlockState state) {
        Direction[] all = Direction.values();
        return state.setValue(FACING, all[(state.getValue(FACING).ordinal() + 1) % all.length]);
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
    protected boolean isSignalSource(BlockState state) {
        return true;
    }

    @Override
    protected int getSignal(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return state.getValue(POWERED) && state.getValue(FACING) == direction ? 15 : 0;
    }

    @Override
    protected int getDirectSignal(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return state.getValue(POWERED) && state.getValue(FACING) == direction ? 15 : 0;
    }

    /** The rod was struck by lightning: a redstone signal for 8 ticks. */
    public void struck(BlockState state, Level level, BlockPos pos) {
        level.setBlock(pos, state.setValue(POWERED, true), Block.UPDATE_ALL);
        updateNeighbours(state, level, pos);
        level.scheduleTick(pos, this, SIGNAL_TICKS);
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (state.getValue(POWERED)) {
            level.setBlock(pos, state.setValue(POWERED, false), Block.UPDATE_ALL);
            updateNeighbours(state, level, pos);
        }
        super.tick(level.getBlockState(pos), level, pos, random);
    }

    private void updateNeighbours(BlockState state, Level level, BlockPos pos) {
        level.updateNeighborsAt(pos.relative(state.getValue(FACING).getOpposite()), this);
    }

    /**
     * Called for every entity that joins a level: a bolt of lightning that strikes a yacc rod powers it, like
     * Minecraft's rods. The bolt is created above the rod it was drawn to.
     */
    public static void onEntityJoin(Entity entity, Level level) {
        if (level.isClientSide() || !(entity instanceof net.minecraft.world.entity.LightningBolt)) {
            return;
        }
        // Like LightningBolt.getStrikePosition: the block the bolt stands on
        net.minecraft.world.phys.Vec3 position = entity.position();
        BlockPos struck = BlockPos.containing(position.x, position.y - 1.0E-6, position.z);
        BlockState state = level.getBlockState(struck);
        if (state.getBlock() instanceof LightningRodBlock rod) {
            rod.struck(state, level, struck);
        }
    }

    /**
     * Makes all states of the yacc rods points of interest of the type lightning rod (sprint 20), so that lightning
     * finds them like Minecraft's rods. Called once after the blocks are registered.
     */
    @SuppressWarnings("unchecked")
    public static void registerPointsOfInterest(List<LightningRodBlock> rods) {
        var registry = net.minecraft.core.registries.BuiltInRegistries.POINT_OF_INTEREST_TYPE;
        //? if >=1.21.2 {
        /*var type = registry.getOrThrow(net.minecraft.world.entity.ai.village.poi.PoiTypes.LIGHTNING_ROD);
        *///?} else {
        var type = registry.getHolderOrThrow(net.minecraft.world.entity.ai.village.poi.PoiTypes.LIGHTNING_ROD);
        //?}
        java.util.Map<BlockState, net.minecraft.core.Holder<net.minecraft.world.entity.ai.village.poi.PoiType>> byState;
        //? if fabric {
        /*// Accessible through the access widener
        byState = net.minecraft.world.entity.ai.village.poi.PoiTypes.TYPE_BY_STATE;
        *///?} else {
        // NeoForge runs with Mojang's names, so the field can be found by its name
        try {
            var field = net.minecraft.world.entity.ai.village.poi.PoiTypes.class.getDeclaredField("TYPE_BY_STATE");
            field.setAccessible(true);
            byState = (java.util.Map<BlockState, net.minecraft.core.Holder<net.minecraft.world.entity.ai.village.poi.PoiType>>)
                    field.get(null);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("The points of interest of Minecraft can't be extended", e);
        }
        //?}
        for (LightningRodBlock rod : rods) {
            for (BlockState state : rod.getStateDefinition().getPossibleStates()) {
                byState.put(state, type);
            }
        }
    }
}
