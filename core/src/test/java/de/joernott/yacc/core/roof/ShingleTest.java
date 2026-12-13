package de.joernott.yacc.core.roof;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import de.joernott.yacc.core.geometry.Face;
import de.joernott.yacc.core.geometry.Heightfield;
import de.joernott.yacc.core.geometry.Shape;
import de.joernott.yacc.core.geometry.Side;
import de.joernott.yacc.core.geometry.Vec3;
import de.joernott.yacc.core.roof.TopRoofShapes.Corner;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;

class ShingleTest {
    private static final double E = 1e-6;

    @Test
    void twoRowsPerBlock() {
        RoofProfile roof = RoofProfile.ROOF;
        // Each row starts a step above the slope and runs out at its upper edge
        assertEquals(RoofProfile.STEP, roof.shingled(0), E);
        assertEquals(0.5 + RoofProfile.STEP, roof.shingled(0.5), E);
        assertEquals(0.5, roof.shingled(0.5 - 1e-9), 1e-6);
        assertEquals(1, roof.shingled(1), E);
        // Steep halves: the rows lie on the sloped half
        assertEquals(1, RoofProfile.STEEP_LOWER.shingled(0.75), E);
        assertEquals(RoofProfile.STEP, RoofProfile.STEEP_UPPER.shingled(0.5), E);
        assertEquals(0, RoofProfile.STEEP_UPPER.shingled(0.25), E);
    }

    @Test
    void shingledShapesFollowTheirHeightAndAreValid() {
        for (RoofProfile self : RoofProfile.values()) {
            for (RoofProfile partner : RoofProfile.values()) {
                if (!self.joins(partner)) {
                    continue;
                }
                for (RoofCorner corner : RoofCorner.values()) {
                    Heightfield field = RoofShapes.corner(self, partner, corner, true);
                    // Points between the lines where the shingles jump
                    for (double x = 0.0137; x < 1; x += 0.0613) {
                        for (double z = 0.0091; z < 1; z += 0.0587) {
                            assertEquals(
                                    RoofShapes.shingledHeight(self, partner, corner, x, z),
                                    field.height(x, z),
                                    E,
                                    self + "/" + partner + "/" + corner + " at " + x + ", " + z);
                        }
                    }
                    Shape shape = field.shape(RoofShapes.BOTTOM, RoofShapes.SIDE);
                    for (Face face : shape.faces()) {
                        if (face.cull() != null) {
                            assertTrue(face.normal().near(face.cull().normal()), self + "/" + corner + " " + face);
                        }
                    }
                    assertTrue(shape.faces().stream()
                            .allMatch(f -> f.positions().stream().allMatch(p -> p.y() >= -E && p.y() <= 1 + E)));
                }
            }
        }
    }

    @Test
    void theEdgesOfTheRowsAreVisible() {
        Shape shape = RoofShapes.corner(RoofProfile.ROOF, RoofProfile.ROOF, RoofCorner.STRAIGHT, true)
                .shape(RoofShapes.BOTTOM, RoofShapes.SIDE);
        // The edge between the two rows faces down the slope (south) and is as high as the step
        List<Face> edges = shape.faces().stream()
                .filter(f -> f.cull() == null && Math.abs(f.normal().y()) < E)
                .toList();
        assertEquals(1, edges.size(), edges.toString());
        assertTrue(edges.get(0).normal().near(new Vec3(0, 0, 1)));
        double height = edges.get(0).positions().stream()
                        .mapToDouble(Vec3::y)
                        .max()
                        .orElseThrow()
                - edges.get(0).positions().stream().mapToDouble(Vec3::y).min().orElseThrow();
        assertEquals(RoofProfile.STEP, height, E);
    }

    @Test
    void theEdgesOfTheShinglesOnTheSidesShowTheSlope() {
        Shape shape = RoofShapes.corner(RoofProfile.ROOF, RoofProfile.ROOF, RoofCorner.STRAIGHT, true)
                .shape(RoofShapes.BOTTOM, RoofShapes.SIDE);
        // The eaves: only the edge of the first row of shingles
        assertTrue(shape.faces().stream()
                .filter(f -> f.cull() == Side.SOUTH)
                .allMatch(f -> f.slot().equals(Face.edge(RoofShapes.SLOPE))));
        // The triangle on the west side, with the edges of both rows above it
        List<String> west = shape.faces().stream()
                .filter(f -> f.cull() == Side.WEST)
                .map(Face::slot)
                .toList();
        assertTrue(west.contains(RoofShapes.SIDE) && west.contains(Face.edge(RoofShapes.SLOPE)), west.toString());
    }

    @Test
    void outerCornersHaveRidgeTilesOnTheCrease() {
        for (RoofProfile profile : RoofProfile.values()) {
            Shape shape = RoofShapes.shingledShape(profile, profile, RoofCorner.OUTER_LEFT);
            Shape plain = RoofShapes.corner(profile, profile, RoofCorner.OUTER_LEFT, true)
                    .shape(RoofShapes.BOTTOM, RoofShapes.SIDE);
            List<Face> ridge =
                    shape.faces().subList(plain.faces().size(), shape.faces().size());
            assertTrue(!ridge.isEmpty(), profile.toString());
            for (Face face : ridge) {
                // Evenly lit, as the tiles reach beyond the block
                assertTrue(Face.isFlat(face.slot()), face.slot());
                assertEquals(RoofShapes.RIDGE, Face.skinSlot(face.slot()));
                // The tiles lie on the diagonal crease (x = z for a corner high in the north-west)
                for (Vec3 p : face.positions()) {
                    assertTrue(Math.abs(p.x() - p.z()) < 0.4, profile + " " + p);
                }
            }
            // The first tile starts at the start of the crease; only its end, cut square to the ridge, leans back over
            // the tile below (on the steep roof by about a third of a block)
            double lowest = ridge.stream()
                    .flatMap(f -> f.positions().stream())
                    .mapToDouble(p -> p.x() + p.z())
                    .max()
                    .orElseThrow();
            double start = profile == RoofProfile.STEEP_UPPER ? 1 : 2;
            assertTrue(lowest < start + 0.4, profile + " ends at " + lowest);
        }
    }

    @Test
    void steepUpperCornersHaveNoRidgeOverTheEmptyPart() {
        Shape shape = RoofShapes.shingledShape(RoofProfile.STEEP_UPPER, RoofProfile.STEEP_UPPER, RoofCorner.OUTER_LEFT);
        assertTrue(shape.faces().stream()
                .flatMap(f -> f.positions().stream())
                .noneMatch(p -> p.x() > 0.75 && p.z() > 0.75));
    }

    @Test
    void innerCornersHaveNoRidge() {
        Shape shape = RoofShapes.shingledShape(RoofProfile.ROOF, RoofProfile.ROOF, RoofCorner.INNER_LEFT);
        Shape plain = RoofShapes.corner(RoofProfile.ROOF, RoofProfile.ROOF, RoofCorner.INNER_LEFT, true)
                .shape(RoofShapes.BOTTOM, RoofShapes.SIDE);
        assertEquals(plain.faces().size(), shape.faces().size());
    }

    @Test
    void shingledCapsHaveRidges() {
        // A ridge (^): tiles along x through the middle at half height
        assertTrue(ridgeFaces(EnumSet.of(Side.NORTH, Side.SOUTH), NONE).stream()
                .allMatch(f -> f.positions().stream().allMatch(p -> Math.abs(p.z() - 0.5) < 0.3)));
        // A pyramid: four hips from the corners to the middle
        List<Face> pyramid = ridgeFaces(EnumSet.of(Side.NORTH, Side.EAST, Side.SOUTH, Side.WEST), NONE);
        for (double[] corner : new double[][] {{0, 0}, {1, 0}, {1, 1}, {0, 1}}) {
            assertTrue(pyramid.stream()
                    .flatMap(f -> f.positions().stream())
                    .anyMatch(p -> Math.abs(p.x() - corner[0]) < 0.25 && Math.abs(p.z() - corner[1]) < 0.25));
        }
        // Plain caps have none
        assertEquals(
                TopRoofShapes.cap(EnumSet.of(Side.NORTH, Side.SOUTH), NONE, 1, 0, false)
                        .shape(RoofShapes.BOTTOM, RoofShapes.SIDE)
                        .faces()
                        .size(),
                TopRoofShapes.shape(EnumSet.of(Side.NORTH, Side.SOUTH), NONE, 1, 0, false)
                        .faces()
                        .size());
    }

    @Test
    void capsHaveRidgesOnlyWhereTheyFallToBothSides() {
        // A cap on a roof with tiles on one side only: no ridge tiles, it is flat on the other side
        assertTrue(ridgeFaces(EnumSet.of(Side.SOUTH), NONE).isEmpty());
        // The corner of an L-shaped roof: a hip in the north-west and ridges to the south and east
        List<Face> corner = ridgeFaces(EnumSet.of(Side.NORTH, Side.WEST), EnumSet.of(Corner.SOUTH_EAST));
        assertTrue(reaches(corner, 0.5, 1));
        assertTrue(reaches(corner, 1, 0.5));
        assertTrue(reaches(corner, 0, 0));
        // Without the inner corner below, there is no ridge to the south or east
        List<Face> open = ridgeFaces(EnumSet.of(Side.NORTH, Side.WEST), NONE);
        assertTrue(!reaches(open, 0.5, 1) && !reaches(open, 1, 0.5));
        // A T junction: ridges to the west, east and south
        List<Face> t = ridgeFaces(EnumSet.of(Side.NORTH), EnumSet.of(Corner.SOUTH_WEST, Corner.SOUTH_EAST));
        assertTrue(reaches(t, 0, 0.5) && reaches(t, 1, 0.5) && reaches(t, 0.5, 1) && !reaches(t, 0.5, 0));
    }

    @Test
    void ridgeTilesNeverReachBelowTheShingles() {
        // Below the shingles, the ends of the tiles would flicker with the sides of the block
        for (double pitch : new double[] {0.5, 1, 2}) {
            Set<Side> slopes = EnumSet.of(Side.NORTH, Side.SOUTH);
            for (Face face : ridgeFaces(slopes, NONE, pitch)) {
                for (Vec3 p : face.positions()) {
                    if (p.x() < 0 || p.x() > 1 || p.z() < 0 || p.z() > 1) {
                        continue;
                    }
                    double surface = TopRoofShapes.shingledHeight(p.x(), p.z(), slopes, NONE, pitch, 0);
                    assertTrue(p.y() > surface - 1e-6, pitch + " " + p + " below " + surface);
                }
            }
        }
    }

    @Test
    void steepCapRidgesAreEvenlyLit() {
        // The ridge of the steep cap lies above the block: its tiles must not use smooth lighting
        List<Face> ridge = ridgeFaces(EnumSet.of(Side.NORTH, Side.SOUTH), NONE, 2);
        assertTrue(!ridge.isEmpty());
        assertTrue(ridge.stream().allMatch(f -> Face.isFlat(f.slot())));
    }

    @Test
    void shingledCapsStartWithAStep() {
        Heightfield ridge = TopRoofShapes.cap(EnumSet.of(Side.NORTH, Side.SOUTH), NONE, 1, 0, true);
        assertEquals(RoofProfile.STEP, ridge.height(0.5, 0), E);
        assertEquals(0.5, ridge.height(0.5, 0.5), E);
        for (var slopes :
                List.of(EnumSet.noneOf(Side.class), EnumSet.of(Side.NORTH, Side.EAST, Side.SOUTH, Side.WEST))) {
            Shape shape = TopRoofShapes.cap(slopes, NONE, 2, 0, true).shape(RoofShapes.BOTTOM, RoofShapes.SIDE);
            assertTrue(shape.faces().stream()
                    .allMatch(f -> f.positions().stream().allMatch(p -> p.y() <= 1 + E)));
        }
    }

    @Test
    void roofsBackToBackCarryHalfARidgeEach() {
        // Task 34.1: a roof facing north and, north of it, a roof facing south
        List<Face> south =
                RoofShapes.ridgeHalves(RoofProfile.ROOF, RoofCorner.STRAIGHT, Side.NORTH, false, true, false);
        List<Face> north =
                RoofShapes.ridgeHalves(RoofProfile.ROOF, RoofCorner.STRAIGHT, Side.SOUTH, false, true, false);
        assertTrue(!south.isEmpty());
        assertEquals(south.size(), north.size());
        for (Face face : south) {
            assertTrue(Face.isFlat(face.slot()), face.slot());
            assertEquals(RoofShapes.RIDGE, Face.skinSlot(face.slot()));
            for (Vec3 p : face.positions()) {
                // Its own half: along the north edge, inside the block, never below the top row of the shingles
                assertTrue(p.z() >= -E && p.z() <= RidgeTiles.RADIUS + RidgeTiles.FLARE + E, p.toString());
                assertTrue(p.y() >= 1 - 0.75 * p.z() - E, p.toString());
                assertTrue(p.y() <= 1 + RidgeTiles.RADIUS + RidgeTiles.FLARE + E, p.toString());
                // The other half is its mirror image at the edge: the tiles of both blocks match
                Vec3 mirrored = new Vec3(p.x(), p.y(), 1 - p.z());
                assertTrue(
                        north.stream().flatMap(f -> f.positions().stream()).anyMatch(q -> q.near(mirrored)),
                        "No counterpart of " + p);
            }
        }
        // Two tiles per block, each wider at its western end like the ridges of top roofs
        double widthAtWest = south.stream()
                .flatMap(f -> f.positions().stream())
                .filter(p -> Math.abs(p.x()) < E)
                .mapToDouble(Vec3::z)
                .max()
                .orElseThrow();
        double widthAtEast = south.stream()
                .flatMap(f -> f.positions().stream())
                .filter(p -> Math.abs(p.x() - 1) < E)
                .mapToDouble(Vec3::z)
                .max()
                .orElseThrow();
        assertTrue(widthAtWest > widthAtEast + E, widthAtWest + " <= " + widthAtEast);
        assertTrue(south.stream().flatMap(f -> f.positions().stream()).anyMatch(p -> Math.abs(p.x() - 0.5) < E));
    }

    @Test
    void ridgeHalvesFollowTheProfileAndTheCorner() {
        // The lower half of the steep roof is flat at its high side: two of them form a plateau, not a ridge
        assertTrue(RoofShapes.ridgeHalves(RoofProfile.STEEP_LOWER, RoofCorner.STRAIGHT, Side.NORTH, false, true, false)
                .isEmpty());
        // Lower halves of the wide roof meet at half height
        List<Face> wide =
                RoofShapes.ridgeHalves(RoofProfile.WIDE_LOWER, RoofCorner.STRAIGHT, Side.NORTH, false, true, false);
        assertTrue(!wide.isEmpty());
        assertTrue(wide.stream()
                .flatMap(f -> f.positions().stream())
                .allMatch(p -> p.y() <= 0.5 + RidgeTiles.RADIUS + RidgeTiles.FLARE + E && p.y() >= 0.5 - 0.2));
        // Upside down the ridge hangs at the bottom
        assertTrue(RoofShapes.ridgeHalves(RoofProfile.ROOF, RoofCorner.STRAIGHT, Side.NORTH, true, true, false).stream()
                .flatMap(f -> f.positions().stream())
                .allMatch(p -> p.y() <= 0.25 + E));
        // An inner corner is high along two sides: its second ridge runs along the west side (left) or east (right)
        List<Face> left =
                RoofShapes.ridgeHalves(RoofProfile.ROOF, RoofCorner.INNER_LEFT, Side.NORTH, false, false, true);
        assertTrue(!left.isEmpty());
        assertTrue(left.stream().flatMap(f -> f.positions().stream()).allMatch(p -> p.x() >= -E && p.x() < 0.3));
        List<Face> right =
                RoofShapes.ridgeHalves(RoofProfile.ROOF, RoofCorner.INNER_RIGHT, Side.NORTH, false, false, true);
        assertTrue(right.stream().flatMap(f -> f.positions().stream()).allMatch(p -> p.x() <= 1 + E && p.x() > 0.7));
        // A straight roof has no second ridge, and without neighbours there is none at all
        assertTrue(RoofShapes.ridgeHalves(RoofProfile.ROOF, RoofCorner.STRAIGHT, Side.NORTH, false, false, true)
                .isEmpty());
        // Turned with the block: facing east, the ridge lies along the east side
        assertTrue(RoofShapes.ridgeHalves(RoofProfile.ROOF, RoofCorner.STRAIGHT, Side.EAST, false, true, false).stream()
                .flatMap(f -> f.positions().stream())
                .allMatch(p -> p.x() > 0.7));
    }

    private static final Set<Corner> NONE = EnumSet.noneOf(Corner.class);

    private static List<Face> ridgeFaces(Set<Side> slopes, Set<Corner> low) {
        return ridgeFaces(slopes, low, 1);
    }

    private static List<Face> ridgeFaces(Set<Side> slopes, Set<Corner> low, double pitch) {
        return TopRoofShapes.shape(slopes, low, pitch, 0, true).faces().stream()
                .filter(f -> Face.isFlat(f.slot()))
                .toList();
    }

    /** True if a ridge tile reaches the point of the floor. */
    private static boolean reaches(List<Face> ridge, double x, double z) {
        return ridge.stream()
                .flatMap(f -> f.positions().stream())
                .anyMatch(p -> Math.abs(p.x() - x) < 0.1 && Math.abs(p.z() - z) < 0.1);
    }
}
