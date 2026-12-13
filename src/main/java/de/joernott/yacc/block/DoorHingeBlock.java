package de.joernott.yacc.block;

import de.joernott.yacc.core.door.DoorStructure.Edge;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;

/**
 * A door hinge (task 10.1): a door block whose edge {@code hinge} carries the axis of the door. The first block of a
 * door is a hinge placed against another block; the hinge lies on the side of that block. A door has at most two
 * hinges on opposite sides, each on the outermost row or column of the door on its side (task 10.2).
 */
public class DoorHingeBlock extends DoorBlock {
    public static final net.minecraft.world.level.block.state.properties.EnumProperty<DoorEdgeState> HINGE =
            DoorEdgeState.PROPERTY;

    public DoorHingeBlock(Properties properties) {
        super(properties);
        // Doors without the style (worlds of 0.5.0) get the small hinges they had
        registerDefaultState(defaultBlockState()
                .setValue(HINGE, DoorEdgeState.LEFT)
                .setValue(HINGE_STYLE, DoorHingeStyleState.SMALL));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(HINGE, HINGE_STYLE);
    }

    @Override
    public Edge hinge(BlockState state) {
        return state.getValue(HINGE).edge();
    }

    @Override
    protected boolean isHinge() {
        return true;
    }

    @Override
    protected BlockState withHinge(BlockState state, Edge hinge) {
        return state.setValue(HINGE, DoorEdgeState.of(hinge));
    }

    /** Mirroring turns the door and swaps its left and right edge. */
    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        BlockState mirrored = super.mirror(state, mirror);
        return mirror == Mirror.NONE ? mirrored : mirrored.setValue(HINGE, state.getValue(HINGE).mirrored());
    }
}
