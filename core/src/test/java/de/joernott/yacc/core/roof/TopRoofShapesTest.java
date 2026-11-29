package de.joernott.yacc.core.roof;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import de.joernott.yacc.core.geometry.Face;
import de.joernott.yacc.core.geometry.Heightfield;
import de.joernott.yacc.core.geometry.Shape;
import de.joernott.yacc.core.geometry.Side;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;

class TopRoofShapesTest {
    private static final double E = 1e-6;
    private static final List<Side> SIDES = List.of(Side.NORTH, Side.EAST, Side.SOUTH, Side.WEST);

    @Test
    void ridgeBetweenTwoSlopes() {
        Heightfield ridge = cap(Side.NORTH, Side.SOUTH);
        for (double x = 0; x <= 1; x += 0.25) {
            for (double z = 0; z <= 1; z += 0.125) {
                assertEquals(Math.min(z, 1 - z), ridge.height(x, z), E);
            }
        }
    }

    @Test
    void pyramidAndHipEnd() {
        Heightfield pyramid = cap(Side.NORTH, Side.EAST, Side.SOUTH, Side.WEST);
        assertEquals(0.5, pyramid.height(0.5, 0.5), E);
        assertEquals(0, pyramid.height(0.5, 0), E);
        assertEquals(0.25, pyramid.height(0.25, 0.5), E);
        // Ridge continues to the west, the other three sides slope
        Heightfield hipEnd = cap(Side.NORTH, Side.EAST, Side.SOUTH);
        assertEquals(0.5, hipEnd.height(0, 0.5), E);
        assertEquals(0, hipEnd.height(1, 0.5), E);
    }

    @Test
    void openSidesHaveTheProfileOfARidge() {
        for (Set<Side> slopes : allSlopeSets()) {
            if (slopes.size() == 4) {
                continue;
            }
            Heightfield cap = TopRoofShapes.cap(slopes, 1, 0);
            for (Side side : SIDES) {
                for (double t = 0; t <= 1; t += 0.125) {
                    double h = heightOnSide(cap, side, t);
                    double expected = slopes.contains(side) ? 0 : Math.min(t, 1 - t);
                    assertEquals(expected, h, E, slopes + " " + side + " " + t);
                }
            }
        }
    }

    @Test
    void allCapsAreContinuousAndAtMostHalfABlock() {
        for (Set<Side> slopes : allSlopeSets()) {
            Heightfield cap = TopRoofShapes.cap(slopes, 1, 0);
            for (double x = 0; x <= 1; x += 1.0 / 32) {
                for (double z = 0; z <= 1; z += 1.0 / 32) {
                    double h = cap.height(x, z);
                    assertEquals(TopRoofShapes.height(x, z, slopes, 1, 0), h, E, slopes + " " + x + " " + z);
                    assertTrue(h <= 0.5 + E);
                }
            }
        }
    }

    @Test
    void facesOfAllCapsPointOutwards() {
        for (Set<Side> slopes : allSlopeSets()) {
            Shape shape = TopRoofShapes.cap(slopes, 1, 0).shape(RoofShapes.BOTTOM, RoofShapes.SIDE);
            for (Face face : shape.faces()) {
                if (face.cull() != null) {
                    assertTrue(face.normal().near(face.cull().normal()), slopes + " " + face);
                } else {
                    assertTrue(face.normal().y() > 0, slopes + " " + face);
                }
            }
            assertTrue(!shape.boxes().isEmpty(), slopes.toString());
        }
    }

    @Test
    void steepAndWideCaps() {
        Heightfield steep = TopRoofShapes.cap(EnumSet.of(Side.NORTH, Side.SOUTH), 2, 0);
        assertEquals(1, steep.height(0.5, 0.5), E);
        Heightfield wide = TopRoofShapes.cap(EnumSet.of(Side.NORTH, Side.SOUTH), 0.5, 0.5);
        assertEquals(0.75, wide.height(0.5, 0.5), E);
        assertEquals(0.5, wide.height(0.5, 0), E);
    }

    private static Heightfield cap(Side... slopes) {
        return TopRoofShapes.cap(
                slopes.length == 0 ? EnumSet.noneOf(Side.class) : EnumSet.copyOf(List.of(slopes)), 1, 0);
    }

    private static double heightOnSide(Heightfield cap, Side side, double t) {
        double inset = 1e-7;
        return switch (side) {
            case NORTH -> cap.height(t, inset);
            case SOUTH -> cap.height(t, 1 - inset);
            case WEST -> cap.height(inset, t);
            case EAST -> cap.height(1 - inset, t);
            default -> throw new IllegalArgumentException();
        };
    }

    private static List<Set<Side>> allSlopeSets() {
        List<Set<Side>> sets = new java.util.ArrayList<>();
        for (int mask = 0; mask < 16; mask++) {
            Set<Side> set = new HashSet<>();
            for (int i = 0; i < 4; i++) {
                if ((mask & (1 << i)) != 0) {
                    set.add(SIDES.get(i));
                }
            }
            sets.add(set);
        }
        return sets;
    }
}
