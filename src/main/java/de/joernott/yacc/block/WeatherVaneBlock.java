package de.joernott.yacc.block;

import de.joernott.yacc.blockentity.CopycatBlockEntity;
import de.joernott.yacc.core.geometry.Shape;
import de.joernott.yacc.core.skin.SkinSlot;
import de.joernott.yacc.core.vane.VaneShapes;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;

/**
 * A weather vane (sprint 22): the rod of the lightning rod without its knob, upright on a block, with a figure at the
 * top. It faces one of 16 directions like a sign and doesn't turn with the wind; it attracts no lightning. Every
 * figure is its own block (and item); the dialog switches to the next figure.
 */
public class WeatherVaneBlock extends CopycatBlock {
    public static final IntegerProperty ROTATION = BlockStateProperties.ROTATION_16;

    private final VaneShapes.Figure figure;

    public WeatherVaneBlock(Properties properties, VaneShapes.Figure figure) {
        super(properties);
        this.figure = figure;
        registerDefaultState(stateDefinition.any().setValue(ROTATION, 0));
    }

    public VaneShapes.Figure figure() {
        return figure;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(ROTATION);
    }

    @Override
    public List<SkinSlot> slots() {
        return VaneShapes.SLOTS;
    }

    @Override
    protected Shape computeShape(BlockState state) {
        return VaneShapes.shape(figure, state.getValue(ROTATION));
    }

    /** Faces the player, like a sign. */
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState state = defaultBlockState().setValue(
                ROTATION,
                net.minecraft.world.level.block.state.properties.RotationSegment.convertToSegment(
                        context.getRotation() + 180.0F));
        return state.canSurvive(context.getLevel(), context.getClickedPos()) ? state : null;
    }

    /** Only upright on a block that carries its middle, e.g. the anchor of a roof or a lightning rod (decision W7). */
    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        return Block.canSupportCenter(level, pos.below(), Direction.UP);
    }

    @Override
    //? if >=1.21.2 {
    /*protected BlockState updateShape(
            BlockState state,
            LevelReader level,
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
    //?}
        return direction == Direction.DOWN && !state.canSurvive(level, pos) ? Blocks.AIR.defaultBlockState() : state;
    }

    /** The dialog and the wrench turn the vane by a sixteenth of a turn. */
    @Override
    public BlockState rotateClockwise(BlockState state) {
        return state.setValue(ROTATION, (state.getValue(ROTATION) + 1) % 16);
    }

    /**
     * Replaces the vane with the one of the next figure (the button in the dialog, decision W1), with its direction
     * and its skins. Returns false if there is no vane.
     */
    public static boolean nextFigure(Level level, BlockPos pos, List<WeatherVaneBlock> vanes) {
        BlockState state = level.getBlockState(pos);
        if (!(state.getBlock() instanceof WeatherVaneBlock vane)
                || !(level.getBlockEntity(pos) instanceof CopycatBlockEntity entity)) {
            return false;
        }
        WeatherVaneBlock next = vanes.get((vanes.indexOf(vane) + 1) % vanes.size());
        CopycatBlockEntity.SkinState skins = entity.skinState();
        // Without its block entity, the old block drops no skins
        level.removeBlockEntity(pos);
        level.setBlock(
                pos,
                next.defaultBlockState()
                        .setValue(ROTATION, state.getValue(ROTATION))
                        .setValue(CLEAR, state.getValue(CLEAR)),
                Block.UPDATE_ALL);
        if (level.getBlockEntity(pos) instanceof CopycatBlockEntity moved) {
            moved.replaceSkins(skins);
        }
        return true;
    }
}
