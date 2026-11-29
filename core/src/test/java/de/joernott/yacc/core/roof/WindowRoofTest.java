package de.joernott.yacc.core.roof;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import de.joernott.yacc.core.geometry.Box;
import de.joernott.yacc.core.geometry.Face;
import de.joernott.yacc.core.geometry.Shape;
import de.joernott.yacc.core.geometry.Side;
import de.joernott.yacc.core.geometry.Vec3;
import java.util.List;
import org.junit.jupiter.api.Test;

class WindowRoofTest {
    private static final double E = 1e-6;
    private final Shape shape = RoofShapes.windowRoof();

    @Test
    void theWindowShowsTheGlassFromAboveAndBelow() {
        List<Face> glass = faces(RoofShapes.GLASS);
        assertEquals(2, glass.size());
        assertTrue(glass.get(0).normal().near(new Vec3(0, 1, 1).normalize()));
        assertTrue(glass.get(1).normal().near(new Vec3(0, -1, -1).normalize()));
    }

    @Test
    void theFloorHasAHoleUnderTheWindow() {
        double floor = faces(RoofShapes.BOTTOM).stream()
                .mapToDouble(WindowRoofTest::area)
                .sum();
        double hole = Math.pow(1 - 2 * RoofShapes.FRAME, 2);
        assertEquals(1 - hole, floor, E);
        assertTrue(faces(RoofShapes.BOTTOM).stream().allMatch(f -> f.cull() == Side.DOWN));
    }

    @Test
    void theWallsOfTheOpeningFaceIntoIt() {
        List<Face> walls = shape.faces().stream()
                .filter(f -> f.slot().equals(RoofShapes.SIDE) && f.cull() == null)
                .toList();
        assertEquals(4, walls.size());
        for (Face wall : walls) {
            Vec3 center = wall.positions().stream()
                    .reduce(Vec3.ZERO, Vec3::add)
                    .scale(1.0 / wall.positions().size());
            Vec3 towardsMiddle = new Vec3(0.5 - center.x(), 0, 0.5 - center.z());
            assertTrue(wall.normal().dot(towardsMiddle) > 0, "Wall faces away from the opening: " + wall);
        }
    }

    @Test
    void solidForCollisionButOpenForLight() {
        double solid = shape.boxes().stream().mapToDouble(Box::volume).sum();
        double occluding = shape.occlusion().stream().mapToDouble(Box::volume).sum();
        assertEquals(0.5625, solid, E);
        assertTrue(occluding < solid - 0.1, "occlusion " + occluding);
        // Nothing blocks the light straight down through the middle of the window
        assertTrue(shape.occlusion().stream().noneMatch(b -> b.contains(new Vec3(0.5, 0.25, 0.5))));
    }

    @Test
    void allFacesAreValidWhenTurnedAndUpsideDown() {
        for (Side facing : List.of(Side.NORTH, Side.EAST, Side.SOUTH, Side.WEST)) {
            for (boolean top : List.of(false, true)) {
                Shape turned = RoofShapes.shape(shape, facing, top);
                assertEquals(shape.faces().size(), turned.faces().size());
                for (Face face : turned.faces()) {
                    if (face.cull() != null) {
                        assertTrue(face.normal().near(face.cull().normal()), facing + " " + top + " " + face);
                    }
                }
            }
        }
    }

    private List<Face> faces(String slot) {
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
}
