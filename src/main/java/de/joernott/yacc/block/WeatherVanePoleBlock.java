package de.joernott.yacc.block;

import de.joernott.yacc.core.geometry.Shape;
import de.joernott.yacc.core.geometry.Side;
import de.joernott.yacc.core.skin.SkinSlot;
import de.joernott.yacc.core.vane.VaneShapes;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The pole of weather vanes without a figure (task 23.3): weather vanes stand on poles several blocks high. Like the
 * vanes, it stands on a block that carries its middle.
 */
public class WeatherVanePoleBlock extends CopycatBlock {
    public WeatherVanePoleBlock(Properties properties) {
        super(properties);
    }

    @Override
    public List<SkinSlot> slots() {
        return VaneShapes.POLE_SLOTS;
    }

    @Override
    protected Shape computeShape(BlockState state) {
        return VaneShapes.pole(Side.NORTH);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return WeatherVaneBlock.standsAt(context.getLevel(), context.getClickedPos()) ? defaultBlockState() : null;
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        return WeatherVaneBlock.standsAt(level, pos);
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

    @Override
    public String brushKind() {
        return "vane";
    }
}
