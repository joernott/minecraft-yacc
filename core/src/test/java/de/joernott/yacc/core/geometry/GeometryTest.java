package de.joernott.yacc.core.geometry;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import de.joernott.yacc.core.geometry.TexturedFace.Uv;
import java.util.List;
import org.junit.jupiter.api.Test;

class GeometryTest {
    private static final double E = 1e-9;

    @Test
    void sidesMatchTheOrderOfMinecraft() {
        assertEquals(
                List.of("DOWN", "UP", "NORTH", "SOUTH", "WEST", "EAST"),
                java.util.Arrays.stream(Side.values()).map(Enum::name).toList());
    }

    @Test
    void rotatingTurnsClockwiseSeenFromAbove() {
        assertEquals(Side.EAST, Side.NORTH.rotateY());
        assertEquals(Side.WEST, Side.NORTH.rotateY(3));
        assertTrue(new Vec3(1, 0.3, 0.5).near(new Vec3(0.5, 0.3, 0).rotateY()));
        assertEquals(new Box(0.5, 0, 0, 1, 1, 1), new Box(0, 0, 0, 1, 1, 0.5).rotateY());
    }

    @Test
    void facesOfTheTestCubePointOutwards() {
        for (Face face : Shapes.testCube().faces()) {
            Side side = Side.valueOf(face.slot().toUpperCase(java.util.Locale.ROOT));
            assertTrue(face.normal().near(side.normal()), face.slot() + " " + face.normal());
            assertEquals(side, face.cull());
            assertEquals(side, face.projection());
        }
    }

    @Test
    void rotationKeepsSlotsAndTurnsCulling() {
        Shape east = Shapes.testCube().facing(Side.EAST);
        Face front = east.faces().stream()
                .filter(f -> f.slot().equals("north"))
                .findFirst()
                .orElseThrow();
        assertEquals(Side.EAST, front.cull());
        assertTrue(front.normal().near(Side.EAST.normal()));
    }

    @Test
    void mirroringKeepsTheFacesPointingOutwards() {
        Shape mirrored = Shapes.testCube().mirrorY();
        for (Face face : mirrored.faces()) {
            Side side =
                    Side.valueOf(face.slot().toUpperCase(java.util.Locale.ROOT)).mirrorY();
            assertTrue(face.normal().near(side.normal()), face.slot() + " " + face.normal());
        }
    }

    @Test
    void aFaceNeedsThreeCornersThatSpanAPlane() {
        assertThrows(IllegalArgumentException.class, () -> Face.of("s", null, Vec3.ZERO, new Vec3(1, 0, 0)));
        assertThrows(
                IllegalArgumentException.class,
                () -> Face.of("s", null, Vec3.ZERO, new Vec3(1, 0, 0), new Vec3(2, 0, 0)));
    }

    @Test
    void slopesAreProjectedHorizontallyAndFlatSlopesVertically() {
        assertEquals(Side.NORTH, Side.projection(new Vec3(0, 1, -1).normalize()));
        assertEquals(Side.UP, Side.projection(new Vec3(0, 2, -1).normalize()));
        assertEquals(Side.NORTH, Side.projection(new Vec3(0, 1, -2).normalize()));
        assertEquals(Side.SOUTH, Side.projection(new Vec3(1, 0, 1).normalize()));
    }

    @Test
    void uvsFollowTheConventionsOfMinecraftModels() {
        Face north = face(Side.NORTH);
        TexturedFace textured = TexturedFace.of(north, 0, false);
        // NORTH: u = 1 - x, v = 1 - y; the first corner of the north face is (0, 0, 0)
        assertEquals(new Uv(1, 1), textured.uvs().get(0));
        assertEquals(Side.NORTH, textured.textureSide());
        Face up = face(Side.UP);
        assertEquals(new Uv(0, 0), TexturedFace.of(up, 0, false).uvs().get(0));
    }

    @Test
    void alternateTexturesSwapTopAndSide() {
        assertEquals(Side.UP, TexturedFace.textureSide(Side.EAST, true));
        assertEquals(Side.NORTH, TexturedFace.textureSide(Side.UP, true));
        assertEquals(Side.DOWN, TexturedFace.textureSide(Side.DOWN, false));
    }

    @Test
    void textureRotationTurnsTheCoordinates() {
        Uv uv = new Uv(0, 0);
        assertEquals(new Uv(1, 0), uv.rotate(1));
        assertEquals(new Uv(1, 1), uv.rotate(2));
        assertEquals(new Uv(0, 1), uv.rotate(3));
        assertEquals(uv, uv.rotate(4));
    }

    @Test
    void slopeIsTexturedOverItsWholeHeight() {
        // A 45° slope facing north: from the bottom front edge to the top back edge
        Face slope = Face.of("slope", null, new Vec3(0, 0, 0), new Vec3(0, 1, 1), new Vec3(1, 1, 1), new Vec3(1, 0, 0));
        assertTrue(slope.normal().near(new Vec3(0, 1, -1).normalize()));
        assertNull(slope.cull());
        List<Uv> uvs = TexturedFace.of(slope, 0, false).uvs();
        assertEquals(List.of(new Uv(1, 1), new Uv(1, 0), new Uv(0, 0), new Uv(0, 1)), uvs);
    }

    @Test
    void distanceToAFace() {
        Face up = face(Side.UP);
        assertEquals(0, up.distanceTo(new Vec3(0.5, 1, 0.5)), E);
        assertEquals(0.5, up.distanceTo(new Vec3(0.5, 0.5, 0.5)), E);
        // Outside of the polygon: distance to the nearest edge
        assertEquals(0.5, up.distanceTo(new Vec3(1.5, 1, 0.5)), E);
    }

    @Test
    void theClickedFaceIsTheNearestOne() {
        Shape cube = Shapes.testCube();
        assertEquals("up", cube.faceAt(new Vec3(0.5, 1, 0.5), Side.UP).slot());
        assertEquals("west", cube.faceAt(new Vec3(0, 0.5, 0.5), Side.WEST).slot());
        // On an edge, the clicked side decides
        assertEquals("north", cube.faceAt(new Vec3(0.5, 1, 0), Side.NORTH).slot());
        assertEquals("up", cube.faceAt(new Vec3(0.5, 1, 0), Side.UP).slot());
    }

    @Test
    void theClickedFaceOfASteppedSlopeIsTheSlope() {
        Face slope = Face.of("slope", null, new Vec3(0, 0, 0), new Vec3(0, 1, 1), new Vec3(1, 1, 1), new Vec3(1, 0, 0));
        Face bottom = Face.of(
                "bottom", Side.DOWN, new Vec3(0, 0, 0), new Vec3(1, 0, 0), new Vec3(1, 0, 1), new Vec3(0, 0, 1));
        Shape shape = new Shape(List.of(slope, bottom), List.of());
        // The top of a step of the outline, between the slope and the bottom
        assertEquals("slope", shape.faceAt(new Vec3(0.5, 0.375, 0.5), Side.UP).slot());
    }

    @Test
    void voxelizingAFullBlockGivesOneBox() {
        assertEquals(List.of(Box.FULL), Voxelizer.boxes((x, y, z) -> true, 8));
        assertEquals(List.of(), Voxelizer.boxes((x, y, z) -> false, 8));
    }

    @Test
    void voxelizingASlopeGivesSteps() {
        List<Box> boxes = Voxelizer.boxes((x, y, z) -> y <= z, Voxelizer.STEPS);
        assertEquals(8, boxes.size());
        double volume = boxes.stream().mapToDouble(Box::volume).sum();
        assertEquals(0.5625, volume, E);
        assertTrue(boxes.contains(new Box(0, 0, 0, 1, 0.125, 1)));
        assertTrue(boxes.contains(new Box(0, 0.875, 0.875, 1, 1, 1)));
    }

    private static Face face(Side side) {
        return Shapes.boxFaces(Box.FULL, s -> s.name()).stream()
                .filter(f -> f.cull() == side)
                .findFirst()
                .orElseThrow();
    }
}
