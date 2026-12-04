package de.joernott.yacc.block;

import de.joernott.yacc.core.elevator.Elevators;
import de.joernott.yacc.core.geometry.Shape;
import de.joernott.yacc.core.skin.SkinSlot;
import java.util.List;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The elevator (sprint 28): a full block with six face slots. A player standing on it who jumps goes to the next
 * elevator above, one who starts to crouch to the next one below ({@link de.joernott.yacc.elevator.ElevatorTravel}).
 * Its bare sides show an up/down arrow, drawn by the copycat model.
 */
public class ElevatorBlock extends CopycatBlock {
    public ElevatorBlock(Properties properties) {
        super(properties);
    }

    @Override
    public List<SkinSlot> slots() {
        return Elevators.SLOTS;
    }

    @Override
    protected Shape computeShape(BlockState state) {
        return Elevators.SHAPE;
    }
}
