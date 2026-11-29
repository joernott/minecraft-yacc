package de.joernott.yacc.core.roof;

import de.joernott.yacc.core.geometry.Box;
import de.joernott.yacc.core.geometry.Face;
import de.joernott.yacc.core.geometry.Heightfield;
import de.joernott.yacc.core.geometry.Heightfield.Piece;
import de.joernott.yacc.core.geometry.Shape;
import de.joernott.yacc.core.geometry.Side;
import de.joernott.yacc.core.geometry.Vec3;
import de.joernott.yacc.core.geometry.Voxelizer;
import de.joernott.yacc.core.skin.SkinSlot;
import java.util.ArrayList;
import java.util.List;

/**
 * The shapes of the roof blocks. All shapes are defined with the high side in the north ({@code facing = north},
 * like stairs) and then turned and, for {@code half = top}, mirrored.
 */
public final class RoofShapes {
    public static final String SLOPE = "slope";
    public static final String BOTTOM = "bottom";
    public static final String SIDE = "side";
    public static final String GLASS = "glass";

    /** Width of the frame around the window of the window roof, in blocks. */
    public static final double FRAME = 3.0 / 16;

    /** The skins of a roof block (concept: slope, bottom, side). */
    public static final List<SkinSlot> ROOF_SLOTS =
            List.of(SkinSlot.normal(SLOPE), SkinSlot.normal(BOTTOM), SkinSlot.normal(SIDE));

    /** The skins of the roof with window: those of the roof and the glass of the window. */
    public static final List<SkinSlot> WINDOW_ROOF_SLOTS = List.of(
            SkinSlot.normal(SLOPE),
            SkinSlot.normal(BOTTOM),
            SkinSlot.normal(SIDE),
            new SkinSlot(GLASS, SkinSlot.Kind.GLASS));

    private RoofShapes() {}

    /**
     * The 45° roof with a skylight, high side in the north (task 9.5): only a diagonal pane under the slope of the
     * roofs. A frame of {@link #FRAME} (as thick and as wide as a door) holds the glass, which sits in the middle of
     * the pane and shows the glass skin from both sides. Apart from the edges of the frame, the block is open: no
     * back, no sides, nothing below the pane.
     */
    public static Shape windowRoof() {
        double t = FRAME;
        // The pane lies between y = 1 - z (the slope of the roofs) and y = 1 - z - drop
        double drop = t * Math.sqrt(2);
        // Perpendicular offset of the bottom of the pane, in z and y
        double off = t / Math.sqrt(2);
        double a = FRAME;
        double b = 1 - FRAME;
        List<Face> faces = new ArrayList<>();
        // The frame on top of the pane and the frame below it, around the opening
        double[][] frame = {{0, a, 0, 1}, {b, 1, 0, 1}, {a, b, 0, a}, {a, b, b, 1}};
        for (double[] r : frame) {
            faces.add(Face.facing(
                    SLOPE, null, UP_SLOPE, top(r[0], r[2]), top(r[0], r[3]), top(r[1], r[3]), top(r[1], r[2])));
        }
        // Below, the opening is moved down the slope by the thickness of the pane; the pane ends at the block
        double end = 1 - drop;
        double[][] below = {{0, a, 0, end}, {b, 1, 0, end}, {a, b, 0, a - off}, {a, b, b - off, end}};
        for (double[] r : below) {
            faces.add(Face.facing(
                    BOTTOM,
                    null,
                    DOWN_SLOPE,
                    bottom(r[0], r[2], drop),
                    bottom(r[0], r[3], drop),
                    bottom(r[1], r[3], drop),
                    bottom(r[1], r[2], drop)));
        }
        // The glass in the middle of the pane, visible from above and below
        double mid = off / 2;
        Vec3[] glass = {under(a, a, mid), under(a, b, mid), under(b, b, mid), under(b, a, mid)};
        faces.add(Face.facing(GLASS, null, UP_SLOPE, glass));
        faces.add(Face.facing(GLASS, null, DOWN_SLOPE, glass));
        // The inner edges of the frame, facing into the opening
        faces.add(Face.facing(SIDE, null, new Vec3(1, 0, 0), top(a, a), top(a, b), under(a, b, off), under(a, a, off)));
        faces.add(
                Face.facing(SIDE, null, new Vec3(-1, 0, 0), top(b, a), top(b, b), under(b, b, off), under(b, a, off)));
        faces.add(
                Face.facing(SIDE, null, new Vec3(0, -1, 1), top(a, a), top(b, a), under(b, a, off), under(a, a, off)));
        faces.add(
                Face.facing(SIDE, null, new Vec3(0, 1, -1), top(a, b), top(b, b), under(b, b, off), under(a, b, off)));
        // The outer edges of the pane: on the west and east side, at the back and at the bottom
        for (double x : new double[] {0, 1}) {
            faces.add(Face.facing(
                    SIDE,
                    x == 0 ? Side.WEST : Side.EAST,
                    new Vec3(x == 0 ? -1 : 1, 0, 0),
                    v(x, 1, 0),
                    v(x, 0, 1),
                    v(x, 0, 1 - drop),
                    v(x, 1 - drop, 0)));
        }
        faces.add(Face.facing(
                SIDE, Side.NORTH, new Vec3(0, 0, -1), v(0, 1, 0), v(1, 1, 0), v(1, 1 - drop, 0), v(0, 1 - drop, 0)));
        faces.add(Face.facing(
                SIDE, Side.DOWN, new Vec3(0, -1, 0), v(0, 0, 1), v(1, 0, 1), v(1, 0, 1 - drop), v(0, 0, 1 - drop)));
        Voxelizer.Solid pane = (x, y, z) -> y <= 1 - z + 1e-9 && y >= 1 - z - drop - 1e-9;
        List<Box> boxes = Voxelizer.boxes(pane, Voxelizer.STEPS);
        // Light passes through the glass; only the frame on the sides blocks it
        List<Box> occlusion = Voxelizer.boxes((x, y, z) -> pane.contains(x, y, z) && (x < a || x > b), Voxelizer.STEPS);
        return new Shape(faces, boxes, occlusion);
    }

    /** Up and out of the slope of a roof facing north (towards the south). */
    private static final Vec3 UP_SLOPE = new Vec3(0, 1, 1);

    /** Into the room below a roof facing north. */
    private static final Vec3 DOWN_SLOPE = new Vec3(0, -1, -1);

    /** A point on the slope y = 1 - z. */
    private static Vec3 top(double x, double z) {
        return v(x, 1 - z, z);
    }

    /** A point on the bottom of the pane, at {@code z} on the floor plan. */
    private static Vec3 bottom(double x, double z, double drop) {
        return v(x, 1 - z - drop, z);
    }

    /** A point below the slope, moved perpendicular to it by {@code off} in z and in y. */
    private static Vec3 under(double x, double z, double off) {
        return v(x, 1 - z - off, z - off);
    }

    private static Vec3 v(double x, double y, double z) {
        return new Vec3(x, y, z);
    }

    /** The shape of a block defined facing north in a block state. */
    public static Shape shape(Shape shape, Side facing, boolean top) {
        Shape turned = shape.facing(facing);
        return top ? turned.mirrorY() : turned;
    }

    /** The 45° roof (1:1): from full height at the north side down to the floor at the south side. */
    public static Heightfield roof(RoofCorner corner) {
        return switch (corner) {
            case STRAIGHT -> Heightfield.of(Piece.through(SLOPE, p(0, 1, 0), p(1, 1, 0), p(1, 0, 1), p(0, 0, 1)));
            // High in the north-west: y = min(1 - z, 1 - x)
            case OUTER_LEFT ->
                Heightfield.of(
                        Piece.through(SLOPE, p(0, 1, 0), p(1, 0, 1), p(0, 0, 1)),
                        Piece.through(SLOPE, p(0, 1, 0), p(1, 0, 0), p(1, 0, 1)));
            // High in the north-east: y = min(1 - z, x)
            case OUTER_RIGHT ->
                Heightfield.of(
                        Piece.through(SLOPE, p(1, 1, 0), p(1, 0, 1), p(0, 0, 1)),
                        Piece.through(SLOPE, p(1, 1, 0), p(0, 0, 1), p(0, 0, 0)));
            // High along the north and the west side: y = max(1 - z, 1 - x)
            case INNER_LEFT ->
                Heightfield.of(
                        Piece.through(SLOPE, p(0, 1, 0), p(1, 1, 0), p(1, 0, 1)),
                        Piece.through(SLOPE, p(0, 1, 0), p(1, 0, 1), p(0, 1, 1)));
            // High along the north and the east side: y = max(1 - z, x)
            case INNER_RIGHT ->
                Heightfield.of(
                        Piece.through(SLOPE, p(0, 1, 0), p(1, 1, 0), p(0, 0, 1)),
                        Piece.through(SLOPE, p(1, 1, 0), p(1, 1, 1), p(0, 0, 1)));
        };
    }

    /**
     * The height of the 45° roof in each corner shape, high side in the north: from 0 at the eaves to 1 at the
     * high side. The other roofs scale and clamp it.
     */
    public static double slope(RoofCorner corner, double x, double z) {
        return switch (corner) {
            case STRAIGHT -> 1 - z;
            case OUTER_LEFT -> Math.min(1 - z, 1 - x);
            case OUTER_RIGHT -> Math.min(1 - z, x);
            case INNER_LEFT -> Math.max(1 - z, 1 - x);
            case INNER_RIGHT -> Math.max(1 - z, x);
        };
    }

    /**
     * A roof block that joins two roofs: its own profile along its slope (high side in the north) and the profile of
     * the roof on the other side of the corner along the other axis. An outer corner is the lower, an inner corner
     * the higher of both. With two equal profiles, these are the corners of that roof; with two different
     * profiles, the mixed corners where roofs of different pitch meet.
     */
    public static Heightfield corner(RoofProfile self, RoofProfile partner, RoofCorner corner) {
        return corner(self, partner, corner, false);
    }

    /** Height of the ridge on the hip of shingled outer corners above the plain slope, at the upper end of a part. */
    public static final double RIDGE = 4.0 / 16;

    /** How much higher the lower end of each part of the ridge is, where it overlaps the part below. */
    public static final double RIDGE_STEP = 2.0 / 16;

    /** Half the width of the ridge, measured along the slopes (in blocks of the slope). */
    public static final double RIDGE_WIDTH = 1.0 / 4;

    /**
     * A roof block as in {@link #corner(RoofProfile, RoofProfile, RoofCorner)}, plain or shingled (task 9.6). Shingled
     * outer corners have a raised hip where the two slopes meet.
     */
    public static Heightfield corner(RoofProfile self, RoofProfile partner, RoofCorner corner, boolean shingled) {
        if (shingled) {
            return shingledCorner(self, partner, corner);
        }
        List<double[]> planes = new ArrayList<>();
        // Own slope: u = 1 - z
        for (double[] piece : self.pieces()) {
            planes.add(new double[] {piece[0] + piece[1], 0, -piece[1]});
        }
        if (corner != RoofCorner.STRAIGHT) {
            boolean west = corner == RoofCorner.OUTER_LEFT || corner == RoofCorner.INNER_LEFT;
            for (double[] piece : partner.pieces()) {
                // The other roof rises towards the west (u = 1 - x) or towards the east (u = x)
                planes.add(
                        west ? new double[] {piece[0] + piece[1], -piece[1], 0} : new double[] {piece[0], piece[1], 0});
            }
        }
        return Heightfield.arrangement(SLOPE, (x, z) -> cornerHeight(self, partner, corner, x, z), planes);
    }

    private static Heightfield shingledCorner(RoofProfile self, RoofProfile partner, RoofCorner corner) {
        boolean west = corner == RoofCorner.OUTER_LEFT || corner == RoofCorner.INNER_LEFT;
        List<double[]> own = new ArrayList<>();
        List<double[]> other = new ArrayList<>();
        List<double[]> ownPlain = new ArrayList<>();
        List<double[]> otherPlain = new ArrayList<>();
        for (double[] piece : self.shingledPieces()) {
            own.add(alongZ(piece));
        }
        for (double[] piece : self.pieces()) {
            ownPlain.add(alongZ(piece));
        }
        List<double[]> lines = new ArrayList<>();
        for (double u : self.breaks()) {
            lines.add(new double[] {-(1 - u), 0, 1});
        }
        if (corner != RoofCorner.STRAIGHT) {
            for (double[] piece : partner.shingledPieces()) {
                other.add(alongX(piece, west));
            }
            for (double[] piece : partner.pieces()) {
                otherPlain.add(alongX(piece, west));
            }
            for (double u : partner.breaks()) {
                lines.add(west ? new double[] {-(1 - u), 1, 0} : new double[] {-u, 1, 0});
            }
            lines.addAll(between(own, other));
            if (corner == RoofCorner.OUTER_LEFT || corner == RoofCorner.OUTER_RIGHT) {
                // The ridge on the hip: where the plain slopes are within ridgeWidth of each other
                double width = ridgeWidth(self, partner);
                for (double[] p : ownPlain) {
                    for (double[] q : otherPlain) {
                        double[] difference = {p[0] - q[0], p[1] - q[1], p[2] - q[2]};
                        lines.add(difference);
                        lines.add(new double[] {difference[0] - width, difference[1], difference[2]});
                        lines.add(new double[] {difference[0] + width, difference[1], difference[2]});
                    }
                }
                List<double[]> plains = new ArrayList<>(ownPlain);
                plains.addAll(otherPlain);
                for (double[] q : plains) {
                    // Only where both roofs slope
                    lines.add(q);
                    // Where the ridge reaches the top of the block
                    for (double[] bump : ridgeBumps(self)) {
                        double[] b = alongZ(bump);
                        lines.add(new double[] {q[0] + b[0] + RIDGE - 1, q[1] + b[1], q[2] + b[2]});
                    }
                }
            }
        }
        return Heightfield.cut(SLOPE, (x, z) -> shingledHeight(self, partner, corner, x, z), lines)
                .withPlain((x, z) -> cornerHeight(self, partner, corner, x, z));
    }

    /** The lines on which a plane of the first list equals a plane of the second. */
    private static List<double[]> between(List<double[]> first, List<double[]> second) {
        List<double[]> lines = new ArrayList<>();
        for (double[] p : first) {
            for (double[] q : second) {
                lines.add(new double[] {p[0] - q[0], p[1] - q[1], p[2] - q[2]});
            }
        }
        return lines;
    }

    /** A piece a + b·u of the own profile (u = 1 - z) as plane {a, b, c} of x and z. */
    private static double[] alongZ(double[] piece) {
        return new double[] {piece[0] + piece[1], 0, -piece[1]};
    }

    /** A piece of the other profile, rising to the west (u = 1 - x) or to the east (u = x). */
    private static double[] alongX(double[] piece, boolean west) {
        return west ? new double[] {piece[0] + piece[1], -piece[1], 0} : new double[] {piece[0], piece[1], 0};
    }

    /** The height of a shingled roof block at a point of the floor. */
    public static double shingledHeight(RoofProfile self, RoofProfile partner, RoofCorner corner, double x, double z) {
        double u = 1 - z;
        double own = self.shingled(u);
        if (corner == RoofCorner.STRAIGHT) {
            return own;
        }
        double v = corner == RoofCorner.OUTER_LEFT || corner == RoofCorner.INNER_LEFT ? 1 - x : x;
        double other = partner.shingled(v);
        if (corner == RoofCorner.INNER_LEFT || corner == RoofCorner.INNER_RIGHT) {
            return Math.max(own, other);
        }
        double shingles = Math.min(own, other);
        double plainOwn = self.height(u);
        double plainOther = partner.height(v);
        double low = Math.min(plainOwn, plainOther);
        if (low > 1e-9 && Math.abs(plainOwn - plainOther) <= ridgeWidth(self, partner)) {
            // Two parts per block like the shingles: each starts higher where it overlaps the part below
            double ridge = Math.min(1, low + RIDGE + RIDGE_STEP * self.bump(u) / RoofProfile.STEP);
            return Math.max(shingles, ridge);
        }
        return shingles;
    }

    /** Half the width of the ridge as a difference of the heights of the two slopes. */
    private static double ridgeWidth(RoofProfile self, RoofProfile partner) {
        return RIDGE_WIDTH * (self.pitch() + partner.pitch()) / 2;
    }

    /** The pieces {a, b} (a + b·u) of the overlap of the parts of the ridge, and 0 outside of the sloped part. */
    private static List<double[]> ridgeBumps(RoofProfile profile) {
        List<double[]> bumps = new ArrayList<>();
        bumps.add(new double[] {0, 0});
        double[] range = profile.sloped();
        double row = (range[1] - range[0]) / RoofProfile.ROWS;
        for (int k = 0; k < RoofProfile.ROWS; k++) {
            bumps.add(new double[] {RIDGE_STEP * (1 + k) + RIDGE_STEP * range[0] / row, -RIDGE_STEP / row});
        }
        return bumps;
    }

    /** The height of {@link #corner} at a point of the floor. */
    public static double cornerHeight(RoofProfile self, RoofProfile partner, RoofCorner corner, double x, double z) {
        double own = self.height(1 - z);
        return switch (corner) {
            case STRAIGHT -> own;
            case OUTER_LEFT -> Math.min(own, partner.height(1 - x));
            case OUTER_RIGHT -> Math.min(own, partner.height(x));
            case INNER_LEFT -> Math.max(own, partner.height(1 - x));
            case INNER_RIGHT -> Math.max(own, partner.height(x));
        };
    }

    /**
     * The lower half of the steep roof (1:2): two blocks on top of each other form the slope. It rises from the
     * eaves to the top of the block at half depth and is full behind.
     */
    public static Heightfield steepLower(RoofCorner corner) {
        return Heightfield.fan(SLOPE, (x, z) -> Math.min(1, 2 * slope(corner, x, z)));
    }

    /** The upper half of the steep roof: the rest of the slope, from half depth to the high side. */
    public static Heightfield steepUpper(RoofCorner corner) {
        return Heightfield.fan(SLOPE, (x, z) -> clamp(2 * slope(corner, x, z) - 1));
    }

    /**
     * The lower half of the wide roof (2:1): two blocks next to each other form the slope. It fills the bottom of the
     * block and rises to half height at the high side.
     */
    public static Heightfield wideLower(RoofCorner corner) {
        return Heightfield.fan(SLOPE, (x, z) -> 0.5 * slope(corner, x, z));
    }

    /** The upper half of the wide roof: from half height at the eaves side to full height at the high side. */
    public static Heightfield wideUpper(RoofCorner corner) {
        return Heightfield.fan(SLOPE, (x, z) -> 0.5 + 0.5 * slope(corner, x, z));
    }

    private static double clamp(double value) {
        return Math.max(0, Math.min(1, value));
    }

    /** The shape of a roof block in a block state. */
    public static Shape shape(Heightfield heightfield, Side facing, boolean top) {
        Shape shape = heightfield.shape(BOTTOM, SIDE).facing(facing);
        return top ? shape.mirrorY() : shape;
    }

    private static double[] p(double x, double y, double z) {
        return new double[] {x, y, z};
    }
}
