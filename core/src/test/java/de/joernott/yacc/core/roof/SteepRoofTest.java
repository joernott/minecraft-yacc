package de.joernott.yacc.core.roof;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import de.joernott.yacc.core.geometry.Box;
import de.joernott.yacc.core.geometry.Face;
import de.joernott.yacc.core.geometry.Heightfield;
import de.joernott.yacc.core.geometry.Shape;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

class SteepRoofTest {
    private static final double E = 1e-6;

    @ParameterizedTest
    @EnumSource(RoofCorner.class)
    void bothHalvesTogetherRiseTwoBlocksOverOne(RoofCorner corner) {
        Heightfield lower = RoofShapes.steepLower(corner);
        Heightfield upper = RoofShapes.steepUpper(corner);
        for (double x = 0; x <= 1; x += 1.0 / 16) {
            for (double z = 0; z <= 1; z += 1.0 / 16) {
                double expected = 2 * RoofShapes.slope(corner, x, z);
                assertEquals(expected, lower.height(x, z) + upper.height(x, z), E, corner + " " + x + " " + z);
                assertTrue(upper.height(x, z) < E || lower.height(x, z) > 1 - E, "upper half floats");
            }
        }
    }

    @ParameterizedTest
    @EnumSource(RoofCorner.class)
    void facesPointOutwards(RoofCorner corner) {
        for (Heightfield half : new Heightfield[] {RoofShapes.steepLower(corner), RoofShapes.steepUpper(corner)}) {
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

    @ParameterizedTest
    @EnumSource(RoofCorner.class)
    void theUpperHalfIsEmptyAtTheEaves(RoofCorner corner) {
        Shape upper = RoofShapes.steepUpper(corner).shape(RoofShapes.BOTTOM, RoofShapes.SIDE);
        double volume = upper.boxes().stream().mapToDouble(Box::volume).sum();
        Shape lower = RoofShapes.steepLower(corner).shape(RoofShapes.BOTTOM, RoofShapes.SIDE);
        double lowerVolume = lower.boxes().stream().mapToDouble(Box::volume).sum();
        assertTrue(volume < lowerVolume, corner + ": " + volume + " / " + lowerVolume);
        assertEquals(0, RoofShapes.steepUpper(corner).height(0.5, 1), E);
    }
}
