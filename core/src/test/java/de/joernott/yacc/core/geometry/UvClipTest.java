package de.joernott.yacc.core.geometry;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

class UvClipTest {
    private static final double E = 1e-6;

    /** The south side of a block. */
    private static List<UvClip.Point> side() {
        Face face = Face.of(
                "slope", Side.SOUTH, new Vec3(0, 0, 1), new Vec3(1, 0, 1), new Vec3(1, 1, 1), new Vec3(0, 1, 1));
        return UvClip.points(TexturedFace.of(face, 0, false));
    }

    /** A slope from the bottom in the north to half the height in the south, textured from above. */
    private static List<UvClip.Point> slope() {
        Face face =
                Face.of("slope", null, new Vec3(0, 0.5, 1), new Vec3(1, 0.5, 1), new Vec3(1, 0, 0), new Vec3(0, 0, 0));
        return UvClip.points(TexturedFace.of(face, 0, false));
    }

    @Test
    void theWholeTextureKeepsTheFace() {
        List<UvClip.Point> clipped = UvClip.clip(side(), 0, 0, 1, 1);
        assertEquals(4, clipped.size());
        assertEquals(1, UvClip.area(clipped), E);
    }

    @Test
    void fourQuartersCoverTheFace() {
        double area = 0;
        for (int i = 0; i < 2; i++) {
            for (int j = 0; j < 2; j++) {
                List<UvClip.Point> quarter = UvClip.clip(slope(), i * 0.5, j * 0.5, i * 0.5 + 0.5, j * 0.5 + 0.5);
                assertEquals(4, quarter.size());
                for (UvClip.Point p : quarter) {
                    // The texture follows the position: seen from above, u is x and v is z
                    assertEquals(p.x(), p.u(), E);
                    assertEquals(p.z(), p.v(), E);
                    assertEquals(p.z() / 2, p.y(), E);
                    assertTrue(p.u() >= i * 0.5 - E && p.u() <= i * 0.5 + 0.5 + E);
                }
                area += UvClip.area(quarter);
            }
        }
        assertEquals(Math.sqrt(1.25), area, E);
    }

    @Test
    void aTriangleIsCutIntoPolygons() {
        // Half of the side, below its diagonal
        Face face = Face.of("slope", Side.SOUTH, new Vec3(0, 0, 1), new Vec3(1, 0, 1), new Vec3(1, 1, 1));
        List<UvClip.Point> triangle = UvClip.points(TexturedFace.of(face, 0, false));
        // On the south side u is x and v runs down from the top. Bottom left: a triangle
        assertEquals(0.125, UvClip.area(UvClip.clip(triangle, 0, 0.5, 0.5, 1)), E);
        // Bottom right: the whole quarter
        assertEquals(0.25, UvClip.area(UvClip.clip(triangle, 0.5, 0.5, 1, 1)), E);
        // Top right: a triangle; top left: nothing but a corner
        assertEquals(0.125, UvClip.area(UvClip.clip(triangle, 0.5, 0, 1, 0.5)), E);
        assertTrue(UvClip.clip(triangle, 0, 0, 0.5, 0.5).isEmpty());
    }

    @Test
    void polygonsBecomeQuadsAndTriangles() {
        // A corner cut off a square leaves five corners: a quad and a triangle
        List<UvClip.Point> pentagon = List.of(
                new UvClip.Point(0, 0, 0, 0, 0),
                new UvClip.Point(1, 0, 0, 1, 0),
                new UvClip.Point(1, 0.5, 0, 1, 0.5),
                new UvClip.Point(0.5, 1, 0, 0.5, 1),
                new UvClip.Point(0, 1, 0, 0, 1));
        List<List<UvClip.Point>> quads = UvClip.quads(pentagon);
        assertEquals(2, quads.size());
        assertEquals(4, quads.get(0).size());
        assertEquals(3, quads.get(1).size());
        double area = quads.stream().mapToDouble(UvClip::area).sum();
        assertEquals(0.875, area, E);
    }
}
