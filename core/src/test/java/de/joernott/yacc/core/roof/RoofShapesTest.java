package de.joernott.yacc.core.roof;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import de.joernott.yacc.core.geometry.Box;
import de.joernott.yacc.core.geometry.Face;
import de.joernott.yacc.core.geometry.Heightfield;
import de.joernott.yacc.core.geometry.Shape;
import de.joernott.yacc.core.geometry.Side;
import de.joernott.yacc.core.geometry.Vec3;
import java.util.List;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

class RoofShapesTest {
    private static final double E = 1e-6;

    @Test
    void straightRoofIsHighInTheNorth() {
        Heightfield roof = RoofShapes.roof(RoofCorner.STRAIGHT);
        assertEquals(1, roof.height(0.5, 0), E);
        assertEquals(0.5, roof.height(0.5, 0.5), E);
        assertEquals(0, roof.height(0.5, 1), E);
    }

    @Test
    void cornersFollowTheirHeightFunctions() {
        for (double x = 0; x <= 1; x += 0.125) {
            for (double z = 0; z <= 1; z += 0.125) {
                assertEquals(
                        Math.min(1 - z, 1 - x),
                        RoofShapes.roof(RoofCorner.OUTER_LEFT).height(x, z),
                        E);
                assertEquals(
                        Math.min(1 - z, x),
                        RoofShapes.roof(RoofCorner.OUTER_RIGHT).height(x, z),
                        E);
                assertEquals(
                        Math.max(1 - z, 1 - x),
                        RoofShapes.roof(RoofCorner.INNER_LEFT).height(x, z),
                        E);
                assertEquals(
                        Math.max(1 - z, x),
                        RoofShapes.roof(RoofCorner.INNER_RIGHT).height(x, z),
                        E);
            }
        }
    }

    @Test
    void straightRoofHasSlopeBottomBackAndTwoTriangles() {
        Shape shape = RoofShapes.roof(RoofCorner.STRAIGHT).shape(RoofShapes.BOTTOM, RoofShapes.SIDE);
        assertEquals(5, shape.faces().size(), describe(shape));
        Face slope = only(shape, RoofShapes.SLOPE);
        assertTrue(
                slope.normal().near(new Vec3(0, 1, 1).normalize()),
                slope.normal().toString());
        assertEquals(null, slope.cull());
        assertEquals(Side.SOUTH, slope.projection());
        List<Face> sides = faces(shape, RoofShapes.SIDE);
        assertEquals(3, sides.size());
        assertEquals(
                4,
                sides.stream()
                        .filter(f -> f.cull() == Side.NORTH)
                        .findFirst()
                        .orElseThrow()
                        .vertices()
                        .size());
        assertEquals(
                3,
                sides.stream()
                        .filter(f -> f.cull() == Side.WEST)
                        .findFirst()
                        .orElseThrow()
                        .vertices()
                        .size());
    }

    @ParameterizedTest
    @EnumSource(RoofCorner.class)
    void allFacesPointOutwards(RoofCorner corner) {
        Shape shape = RoofShapes.roof(corner).shape(RoofShapes.BOTTOM, RoofShapes.SIDE);
        for (Face face : shape.faces()) {
            Vec3 normal = face.normal();
            if (face.cull() != null) {
                assertTrue(normal.near(face.cull().normal()), corner + " " + face);
            } else {
                assertTrue(normal.y() > 0, corner + " slope points down: " + face);
            }
        }
    }

    @ParameterizedTest
    @EnumSource(RoofCorner.class)
    void areaOfTheSidesMatchesTheProfile(RoofCorner corner) {
        Shape shape = RoofShapes.roof(corner).shape(RoofShapes.BOTTOM, RoofShapes.SIDE);
        // The bottom is always the full floor
        double bottom = faces(shape, RoofShapes.BOTTOM).stream()
                .mapToDouble(RoofShapesTest::area)
                .sum();
        assertEquals(1, bottom, E);
        double north = shape.faces().stream()
                .filter(f -> f.cull() == Side.NORTH)
                .mapToDouble(RoofShapesTest::area)
                .sum();
        double expectedNorth = switch (corner) {
            case STRAIGHT, INNER_LEFT, INNER_RIGHT -> 1;
            case OUTER_LEFT, OUTER_RIGHT -> 0.5;
        };
        assertEquals(expectedNorth, north, E);
        double south = shape.faces().stream()
                .filter(f -> f.cull() == Side.SOUTH)
                .mapToDouble(RoofShapesTest::area)
                .sum();
        assertEquals(corner.name().startsWith("INNER") ? 0.5 : 0, south, E);
    }

    @Test
    void collisionOfTheStraightRoofIsAStair() {
        Shape shape = RoofShapes.roof(RoofCorner.STRAIGHT).shape(RoofShapes.BOTTOM, RoofShapes.SIDE);
        // Sprint 36: cells of half a block, see HitBoxTest
        assertEquals(0.75, shape.boxes().stream().mapToDouble(Box::volume).sum(), E);
        // The occlusion follows the slope in steps of 1/8: 36 of 64 cells per column
        assertEquals(0.5625, shape.occlusion().stream().mapToDouble(Box::volume).sum(), E);
        assertTrue(shape.occlusion().stream().allMatch(b -> b.maxY() <= 1 - b.minZ() + 1.0 / 8 + E));
    }

    @Test
    void turnedAndUpsideDown() {
        Shape east = RoofShapes.shape(RoofShapes.roof(RoofCorner.STRAIGHT), Side.EAST, false);
        Face slope = only(east, RoofShapes.SLOPE);
        assertTrue(
                slope.normal().near(new Vec3(-1, 1, 0).normalize()),
                slope.normal().toString());
        Shape top = RoofShapes.shape(RoofShapes.roof(RoofCorner.STRAIGHT), Side.NORTH, true);
        Face mirrored = only(top, RoofShapes.SLOPE);
        assertTrue(
                mirrored.normal().near(new Vec3(0, -1, 1).normalize()),
                mirrored.normal().toString());
        assertTrue(faces(top, RoofShapes.BOTTOM).get(0).cull() == Side.UP);
    }

    @Test
    void theSlopeIsFoundWhenTheStepsAreClicked() {
        Shape shape = RoofShapes.roof(RoofCorner.STRAIGHT).shape(RoofShapes.BOTTOM, RoofShapes.SIDE);
        assertEquals(
                RoofShapes.SLOPE,
                shape.faceAt(new Vec3(0.5, 0.5, 0.45), Side.UP).slot());
        assertEquals(
                RoofShapes.BOTTOM,
                shape.faceAt(new Vec3(0.5, 0, 0.5), Side.DOWN).slot());
        assertEquals(
                RoofShapes.SIDE, shape.faceAt(new Vec3(0, 0.2, 0.5), Side.WEST).slot());
        assertEquals(
                RoofShapes.SIDE, shape.faceAt(new Vec3(0.5, 0.5, 0), Side.NORTH).slot());
    }

    /** Sprint 17: the walls are split into back, left and right, seen from the front of a roof facing north. */
    @Test
    void theWallsAreSplitIntoBackLeftAndRight() {
        Shape shape = RoofShapes.shape(RoofShapes.roof(RoofCorner.STRAIGHT), Side.NORTH, false);
        assertEquals(
                RoofShapes.LEFT, shape.faceAt(new Vec3(0, 0.2, 0.5), Side.WEST).slot());
        assertEquals(
                RoofShapes.RIGHT, shape.faceAt(new Vec3(1, 0.2, 0.5), Side.EAST).slot());
        assertEquals(
                RoofShapes.BACK, shape.faceAt(new Vec3(0.5, 0.5, 0), Side.NORTH).slot());
        // Turned to face east, the back is in the east and the left wall in the north
        Shape east = RoofShapes.shape(RoofShapes.roof(RoofCorner.STRAIGHT), Side.EAST, false);
        assertEquals(
                RoofShapes.BACK, east.faceAt(new Vec3(1, 0.5, 0.5), Side.EAST).slot());
        assertEquals(
                RoofShapes.LEFT, east.faceAt(new Vec3(0.5, 0.2, 0), Side.NORTH).slot());
        assertTrue(shape.faces().stream().noneMatch(f -> Face.skinSlot(f.slot()).equals(RoofShapes.SIDE)));
    }

    private static Face only(Shape shape, String slot) {
        List<Face> faces = faces(shape, slot);
        assertEquals(1, faces.size(), describe(shape));
        return faces.get(0);
    }

    private static List<Face> faces(Shape shape, String slot) {
        return shape.faces().stream().filter(f -> f.slot().equals(slot)).toList();
    }

    private static double area(Face face) {
        List<Vec3> p = face.positions();
        Vec3 sum = Vec3.ZERO;
        for (int i = 1; i + 1 < p.size(); i++) {
            sum = sum.add(p.get(i).subtract(p.get(0)).cross(p.get(i + 1).subtract(p.get(0))));
        }
        return sum.length() / 2;
    }

    private static String describe(Shape shape) {
        return shape.faces().stream()
                .map(f -> f.slot() + "/" + f.cull() + f.positions())
                .collect(Collectors.joining("\n"));
    }
}
