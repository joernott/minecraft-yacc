package de.joernott.yacc.core.roof;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import de.joernott.yacc.core.geometry.Face;
import de.joernott.yacc.core.geometry.Heightfield;
import de.joernott.yacc.core.geometry.Shape;
import java.util.function.Function;
import org.junit.jupiter.api.Test;

class MixedCornerTest {
    private static final double E = 1e-6;

    @Test
    void equalProfilesGiveTheCornersOfTheirRoof() {
        assertSame(RoofProfile.ROOF, RoofShapes::roof);
        assertSame(RoofProfile.STEEP_LOWER, RoofShapes::steepLower);
        assertSame(RoofProfile.STEEP_UPPER, RoofShapes::steepUpper);
        assertSame(RoofProfile.WIDE_LOWER, RoofShapes::wideLower);
        assertSame(RoofProfile.WIDE_UPPER, RoofShapes::wideUpper);
    }

    @Test
    void allMixedCornersFollowTheirFunctionAndPointOutwards() {
        for (RoofProfile self : RoofProfile.values()) {
            for (RoofProfile partner : RoofProfile.values()) {
                if (!self.joins(partner)) {
                    continue;
                }
                for (RoofCorner corner : RoofCorner.values()) {
                    Heightfield field = RoofShapes.corner(self, partner, corner);
                    for (double x = 0; x <= 1; x += 1.0 / 16) {
                        for (double z = 0; z <= 1; z += 1.0 / 16) {
                            assertEquals(
                                    RoofShapes.cornerHeight(self, partner, corner, x, z),
                                    field.height(x, z),
                                    E,
                                    self + "/" + partner + "/" + corner + " at " + x + ", " + z);
                        }
                    }
                    Shape shape = field.shape(RoofShapes.BOTTOM, RoofShapes.SIDE);
                    for (Face face : shape.faces()) {
                        if (face.cull() != null) {
                            assertTrue(face.normal().near(face.cull().normal()), self + "/" + partner + " " + face);
                        } else {
                            assertTrue(face.normal().y() > 0, self + "/" + partner + "/" + corner + " " + face);
                        }
                    }
                }
            }
        }
    }

    @Test
    void steepAnd45DegreeOuterCorner() {
        // A 45° roof (high in the north) meets a steep lower half rising to the west
        Heightfield field = RoofShapes.corner(RoofProfile.ROOF, RoofProfile.STEEP_LOWER, RoofCorner.OUTER_LEFT);
        assertEquals(0.5, field.height(0.25, 0.5), E);
        assertEquals(0.5, field.height(0.75, 0), E);
        assertEquals(0, field.height(1, 0.5), E);
    }

    @Test
    void onlyPartsAtTheEavesFormMixedCorners() {
        assertTrue(RoofProfile.ROOF.joins(RoofProfile.STEEP_LOWER));
        assertTrue(RoofProfile.ROOF.joins(RoofProfile.WIDE_LOWER));
        assertTrue(RoofProfile.STEEP_LOWER.joins(RoofProfile.WIDE_LOWER));
        assertTrue(RoofProfile.STEEP_UPPER.joins(RoofProfile.STEEP_UPPER));
        assertFalse(RoofProfile.STEEP_LOWER.joins(RoofProfile.STEEP_UPPER));
        assertFalse(RoofProfile.ROOF.joins(RoofProfile.WIDE_UPPER));
    }

    private static void assertSame(RoofProfile profile, Function<RoofCorner, Heightfield> expected) {
        for (RoofCorner corner : RoofCorner.values()) {
            Heightfield generic = RoofShapes.corner(profile, profile, corner);
            Heightfield specific = expected.apply(corner);
            for (double x = 0; x <= 1; x += 1.0 / 16) {
                for (double z = 0; z <= 1; z += 1.0 / 16) {
                    assertEquals(specific.height(x, z), generic.height(x, z), E, profile + " " + corner);
                }
            }
        }
    }
}
