package de.joernott.yacc.core.roof;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import de.joernott.yacc.core.geometry.Face;
import de.joernott.yacc.core.geometry.Heightfield;
import de.joernott.yacc.core.geometry.Shape;
import de.joernott.yacc.core.geometry.Side;
import de.joernott.yacc.core.geometry.Vec3;
import java.util.EnumSet;
import java.util.List;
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
            // The tiles lie on the diagonal crease (x = z for a corner high in the north-west) and on top of it
            for (Face face : ridge) {
                for (Vec3 p : face.positions()) {
                    assertTrue(Math.abs(p.x() - p.z()) < 0.4, profile + " " + p);
                }
            }
            // The first tile reaches beyond the start of the crease, to overlap the ridge below
            double lowest = ridge.stream()
                    .flatMap(f -> f.positions().stream())
                    .mapToDouble(p -> p.x() + p.z())
                    .max()
                    .orElseThrow();
            double start = profile == RoofProfile.STEEP_UPPER ? 1 : 2;
            assertTrue(lowest > start, profile + " ends at " + lowest);
        }
    }

    @Test
    void steepUpperCornersHaveNoRidgeOverTheEmptyPart() {
        Shape shape = RoofShapes.shingledShape(RoofProfile.STEEP_UPPER, RoofProfile.STEEP_UPPER, RoofCorner.OUTER_LEFT);
        // Only the overlap of the first tile reaches into the empty south-east quarter, near its corner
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
        Shape ridge = TopRoofShapes.shape(EnumSet.of(Side.NORTH, Side.SOUTH), 1, 0, true);
        Shape plain = TopRoofShapes.cap(EnumSet.of(Side.NORTH, Side.SOUTH), 1, 0, true)
                .shape(RoofShapes.BOTTOM, RoofShapes.SIDE);
        assertTrue(ridge.faces().size() > plain.faces().size());
        // A pyramid: four hips from the corners to the middle
        Shape pyramid = TopRoofShapes.shape(EnumSet.allOf(Side.class), 1, 0, true);
        assertTrue(pyramid.faces().stream().flatMap(f -> f.positions().stream()).anyMatch(p -> p.x() < 0 && p.z() < 0));
        // Plain caps have none
        assertEquals(
                TopRoofShapes.cap(EnumSet.of(Side.NORTH, Side.SOUTH), 1, 0, false)
                        .shape(RoofShapes.BOTTOM, RoofShapes.SIDE)
                        .faces()
                        .size(),
                TopRoofShapes.shape(EnumSet.of(Side.NORTH, Side.SOUTH), 1, 0, false)
                        .faces()
                        .size());
    }

    @Test
    void shingledCapsStartWithAStep() {
        Heightfield ridge = TopRoofShapes.cap(EnumSet.of(Side.NORTH, Side.SOUTH), 1, 0, true);
        assertEquals(RoofProfile.STEP, ridge.height(0.5, 0), E);
        assertEquals(0.5, ridge.height(0.5, 0.5), E);
        for (var slopes : List.of(EnumSet.noneOf(Side.class), EnumSet.allOf(Side.class))) {
            Shape shape = TopRoofShapes.cap(slopes, 2, 0, true).shape(RoofShapes.BOTTOM, RoofShapes.SIDE);
            assertTrue(shape.faces().stream()
                    .allMatch(f -> f.positions().stream().allMatch(p -> p.y() <= 1 + E)));
        }
    }
}
