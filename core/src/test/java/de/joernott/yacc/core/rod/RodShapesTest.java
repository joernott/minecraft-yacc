package de.joernott.yacc.core.rod;

import static org.junit.jupiter.api.Assertions.assertEquals;

import de.joernott.yacc.core.geometry.Box;
import de.joernott.yacc.core.geometry.Side;
import org.junit.jupiter.api.Test;

class RodShapesTest {
    /** Sprint 20: the shape of Minecraft's lightning rod, a rod of 2 × 2 pixels with a knob of 4 × 4 × 4 at its tip. */
    @Test
    void theRodHasTheShapeOfMinecraftsRod() {
        var up = RodShapes.lightningRod(Side.UP).boxes();
        assertEquals(new Box(7.0 / 16, 0, 7.0 / 16, 9.0 / 16, 12.0 / 16, 9.0 / 16), up.get(0));
        assertEquals(new Box(6.0 / 16, 12.0 / 16, 6.0 / 16, 10.0 / 16, 1, 10.0 / 16), up.get(1));
        // Pointing east: it stands on the west side, the knob is in the east
        var east = RodShapes.lightningRod(Side.EAST).boxes();
        assertEquals(1.0, east.get(1).maxX(), 1e-9);
        assertEquals(0.0, east.get(0).minX(), 1e-9);
        // Pointing down: the knob is at the bottom
        assertEquals(0.0, RodShapes.lightningRod(Side.DOWN).boxes().get(1).minY(), 1e-9);
    }
}
