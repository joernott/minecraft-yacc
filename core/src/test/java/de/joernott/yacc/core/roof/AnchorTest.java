package de.joernott.yacc.core.roof;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import de.joernott.yacc.core.geometry.Box;
import de.joernott.yacc.core.geometry.Face;
import de.joernott.yacc.core.geometry.Side;
import java.util.EnumSet;
import java.util.Set;
import org.junit.jupiter.api.Test;

class AnchorTest {
    /** Sprint 21: the anchor stands on the slope and reaches the top of the block, 4 × 4 pixels in the middle. */
    @Test
    void theAnchorStandsOnTheSlope() {
        var field = RoofShapes.corner(RoofProfile.ROOF, RoofProfile.ROOF, RoofCorner.STRAIGHT);
        var shape = RoofShapes.shape(field.shape(RoofShapes.BOTTOM, RoofShapes.SIDE), field, Side.NORTH, false, true);
        Box anchor = shape.boxes().get(shape.boxes().size() - 1);
        assertEquals(6.0 / 16, anchor.minX(), 1e-9);
        assertEquals(10.0 / 16, anchor.maxZ(), 1e-9);
        assertEquals(1.0, anchor.maxY(), 1e-9);
        // The 45° roof falls from 1 in the north to 0 in the south: the lowest point under the anchor is z = 10/16
        assertEquals(6.0 / 16, anchor.minY(), 1e-9);
        assertTrue(
                shape.faces().stream()
                        .filter(f -> Face.skinSlot(f.slot()).equals(Anchor.SLOT))
                        .noneMatch(f -> f.normal().y() < -0.5),
                "The anchor has a bottom face");
        // Upside down, it reaches the bottom of the block
        var upsideDown =
                RoofShapes.shape(field.shape(RoofShapes.BOTTOM, RoofShapes.SIDE), field, Side.NORTH, true, true);
        assertEquals(0.0, upsideDown.boxes().get(upsideDown.boxes().size() - 1).minY(), 1e-9);
    }

    /** Sprint 21: a steep pyramid ends in the square top of the anchor. */
    @Test
    void topRoofsEndInTheSquareOfTheAnchor() {
        Set<Side> all = EnumSet.of(Side.NORTH, Side.SOUTH, Side.WEST, Side.EAST);
        var shape = TopRoofShapes.shape(all, Set.of(), 2, 0, false, true);
        Box anchor = shape.boxes().get(shape.boxes().size() - 1);
        assertEquals(1.0, anchor.maxY(), 1e-9);
        assertTrue(anchor.minY() < 1, "The anchor doesn't reach into the pyramid");
    }
}
