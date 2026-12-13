package de.joernott.yacc.block;

import de.joernott.yacc.core.geometry.Shape;
import de.joernott.yacc.core.geometry.Side;
import de.joernott.yacc.core.roof.RoofShapes;
import de.joernott.yacc.core.skin.SkinSlot;
import java.util.List;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Half;

/**
 * The 45° roof with a skylight (concept, "Roof with window"). Next to it, roofs form corners as with any roof;
 * the window roof itself always stays straight.
 */
public class WindowRoofBlock extends RoofBlock {
    private static final Shape SHAPE_NORTH = RoofShapes.windowRoof();

    public WindowRoofBlock(Properties properties) {
        super(properties, de.joernott.yacc.core.roof.RoofProfile.ROOF, false, true);
    }

    @Override
    public List<SkinSlot> slots() {
        return RoofShapes.WINDOW_ROOF_SLOTS;
    }

    @Override
    protected boolean formsCorners() {
        return false;
    }

    /** The glass is in the middle of the block: no anchor (sprint 21). */
    @Override
    public boolean supportsAnchor() {
        return false;
    }

    @Override
    protected Shape computeSolid(BlockState state) {
        return computeShape(state);
    }

    @Override
    protected Shape computeShape(BlockState state) {
        return RoofShapes.shape(
                SHAPE_NORTH, Side.values()[state.getValue(FACING).ordinal()], state.getValue(HALF) == Half.TOP);
    }
}
