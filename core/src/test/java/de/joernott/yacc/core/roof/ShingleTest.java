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
    void outerCornersHaveARaisedHip() {
        // On the hip, in the lower part of the ridge (u = 0.4 of the row from 0 to 0.5)
        double onHip = RoofShapes.shingledHeight(RoofProfile.ROOF, RoofProfile.ROOF, RoofCorner.OUTER_LEFT, 0.6, 0.6);
        assertEquals(0.4 + RoofShapes.RIDGE + RoofShapes.RIDGE_STEP * 0.2, onHip, E);
        // The ridge reaches the top of the block, where the ridge of the block above overlaps it
        assertEquals(
                1, RoofShapes.shingledHeight(RoofProfile.ROOF, RoofProfile.ROOF, RoofCorner.OUTER_LEFT, 0.05, 0.05), E);
        // Steep upper halves: no ridge where the block is empty
        assertEquals(
                0,
                RoofShapes.shingledHeight(
                        RoofProfile.STEEP_UPPER, RoofProfile.STEEP_UPPER, RoofCorner.OUTER_LEFT, 0.75, 0.75),
                E);
        // The ridge is as wide on all pitches: half a quarter block along the slopes on both sides
        for (RoofProfile profile : List.of(RoofProfile.ROOF, RoofProfile.STEEP_LOWER, RoofProfile.WIDE_LOWER)) {
            double x = 0.3;
            double z = 0.3 + RoofShapes.RIDGE_WIDTH - 0.01;
            double plain = RoofShapes.cornerHeight(profile, profile, RoofCorner.OUTER_LEFT, x, z);
            assertTrue(
                    RoofShapes.shingledHeight(profile, profile, RoofCorner.OUTER_LEFT, x, z)
                            >= Math.min(1, plain + RoofShapes.RIDGE) - E,
                    profile.toString());
        }
        double beside = RoofShapes.shingledHeight(RoofProfile.ROOF, RoofProfile.ROOF, RoofCorner.OUTER_LEFT, 0.9, 0.6);
        assertTrue(beside < 0.4, "beside the hip " + beside);
        // Inner corners have no raised edge
        double valley = RoofShapes.shingledHeight(RoofProfile.ROOF, RoofProfile.ROOF, RoofCorner.INNER_LEFT, 0.6, 0.6);
        assertTrue(valley < 0.4 + RoofShapes.RIDGE - E);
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
