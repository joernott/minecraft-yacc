package de.joernott.yacc.core.roof;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import de.joernott.yacc.core.geometry.Face;
import de.joernott.yacc.core.geometry.Heightfield;
import de.joernott.yacc.core.geometry.Shape;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

class WideRoofTest {
    private static final double E = 1e-6;

    @Test
    void theHalvesRiseOneBlockOverTwo() {
        Heightfield lower = RoofShapes.wideLower(RoofCorner.STRAIGHT);
        Heightfield upper = RoofShapes.wideUpper(RoofCorner.STRAIGHT);
        assertEquals(0, lower.height(0.5, 1), E);
        assertEquals(0.5, lower.height(0.5, 0), E);
        // The upper half lies north of the lower half and starts where the lower half ends
        assertEquals(0.5, upper.height(0.5, 1), E);
        assertEquals(1, upper.height(0.5, 0), E);
        assertEquals(0.25, lower.height(0.5, 0.5), E);
        assertEquals(0.75, upper.height(0.5, 0.5), E);
    }

    @ParameterizedTest
    @EnumSource(RoofCorner.class)
    void facesPointOutwards(RoofCorner corner) {
        for (Heightfield half : new Heightfield[] {RoofShapes.wideLower(corner), RoofShapes.wideUpper(corner)}) {
            Shape shape = half.shape(RoofShapes.BOTTOM, RoofShapes.SIDE);
            for (Face face : shape.faces()) {
                if (face.cull() != null) {
                    assertTrue(face.normal().near(face.cull().normal()), corner + " " + face);
                } else {
                    assertTrue(face.normal().y() > 0, corner + " " + face);
                }
            }
        }
    }
}
