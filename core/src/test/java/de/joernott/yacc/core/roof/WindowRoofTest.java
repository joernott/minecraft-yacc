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
    private final Shape shape = RoofShapes.windowRoof();

    @Test
    void theGlassIsVisibleFromAboveAndBelow() {
        List<Face> glass = faces(RoofShapes.GLASS);
        assertEquals(2, glass.size());
        assertTrue(glass.get(0).normal().near(new Vec3(0, 1, 1).normalize()));
        assertTrue(glass.get(1).normal().near(new Vec3(0, -1, -1).normalize()));
    }

    @Test
    void theFrameIsAsWideAsADoor() {
        double frame = faces(RoofShapes.SLOPE).stream()
                .mapToDouble(WindowRoofTest::area)
                .sum();
        double slope = Math.sqrt(2);
        double opening = (1 - 2 * RoofShapes.FRAME) * (1 - 2 * RoofShapes.FRAME) * slope;
        assertEquals(slope - opening, frame, 1e-6);
    }

    @Test
    void onlyTheEdgesOfThePaneAreOnTheSidesOfTheBlock() {
        for (Face face : shape.faces()) {
            if (face.cull() == null) {
                continue;
            }
            assertTrue(face.slot().equals(RoofShapes.SIDE), face.toString());
            // The edges are narrow strips (the back) or thin parallelograms (west and east)
            double area = area(face);
            double drop = RoofShapes.FRAME * Math.sqrt(2);
            double expected = face.cull() == Side.WEST || face.cull() == Side.EAST ? drop - drop * drop / 2 : drop;
            assertEquals(expected, area, 1e-6, face.toString());
        }
    }

    @Test
    void facesPointWhereTheyAreSeen() {
        for (Face face : shape.faces()) {
            if (face.cull() != null) {
                assertTrue(face.normal().near(face.cull().normal()), face.toString());
            }
        }
    }

    @Test
    void aStairForCollisionAndOpenForLight() {
        // Sprint 36: the hit boxes of the 45° roof
        double solid = shape.boxes().stream().mapToDouble(Box::volume).sum();
        assertEquals(0.75, solid, 1e-9);
        assertTrue(shape.occlusion().stream().noneMatch(b -> b.contains(new Vec3(0.5, 0.4, 0.5))));
    }

    @Test
    void validWhenTurnedAndUpsideDown() {
        for (Side facing : List.of(Side.NORTH, Side.EAST, Side.SOUTH, Side.WEST)) {
            for (boolean top : List.of(false, true)) {
                for (Face face : RoofShapes.shape(shape, facing, top).faces()) {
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
