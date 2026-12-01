package de.joernott.yacc.block;

import de.joernott.yacc.core.geometry.Shape;
import de.joernott.yacc.core.geometry.Shapes;
import de.joernott.yacc.core.geometry.Side;
import de.joernott.yacc.core.skin.SkinSlot;
import java.util.List;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;

/**
 * The test cube of the copycat framework (sprint 2): a full block with one skin slot per side. It is not in the
 * creative tab; get it with {@code /give @s yacc:test_cube}.
 */
public class TestCubeBlock extends CopycatBlock {
    private static final List<SkinSlot> SLOTS = List.of(
            SkinSlot.normal("north"),
            SkinSlot.normal("east"),
            SkinSlot.normal("south"),
            SkinSlot.normal("west"),
            SkinSlot.normal("up"),
            SkinSlot.normal("down"));

    public TestCubeBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(HorizontalDirectionalBlock.FACING, Direction.NORTH));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(HorizontalDirectionalBlock.FACING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState()
                .setValue(HorizontalDirectionalBlock.FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    protected boolean isFullCube() {
        return true;
    }

    @Override
    public List<SkinSlot> slots() {
        return SLOTS;
    }

    @Override
    protected Shape computeShape(BlockState state) {
        Direction facing = state.getValue(HorizontalDirectionalBlock.FACING);
        return Shapes.testCube().facing(Side.values()[facing.ordinal()]);
    }
}
