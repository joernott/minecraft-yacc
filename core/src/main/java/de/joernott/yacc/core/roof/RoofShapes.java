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
import java.util.Collections;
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
     * The 45° roof with a skylight, high side in the north: the slope is a frame around the window, which is open
     * down to the floor of the block. The window shows the glass skin from above and below; the walls of the
     * opening show the side skin. It is as solid as the roof for collision, but lets light through the opening.
     */
    public static Shape windowRoof() {
        double a = FRAME;
        double b = 1 - FRAME;
        List<Face> faces = new ArrayList<>();
        // The frame on the slope (y = 1 - z) and the window
        faces.add(slope(SLOPE, 0, a, 0, 1));
        faces.add(slope(SLOPE, b, 1, 0, 1));
        faces.add(slope(SLOPE, a, b, 0, a));
        faces.add(slope(SLOPE, a, b, b, 1));
        Face glass = slope(GLASS, a, b, a, b);
        faces.add(glass);
        List<Vec3> below = new ArrayList<>(glass.positions());
        Collections.reverse(below);
        faces.add(Face.of(GLASS, null, below.toArray(Vec3[]::new)));
        // The floor around the opening
        faces.add(floor(0, 1, 0, a));
        faces.add(floor(0, 1, b, 1));
        faces.add(floor(0, a, a, b));
        faces.add(floor(b, 1, a, b));
        // The back and the triangles on the sides, as on the roof
        for (Face face : roof(RoofCorner.STRAIGHT).shape(BOTTOM, SIDE).faces()) {
            if (face.slot().equals(SIDE)) {
                faces.add(face);
            }
        }
        // The walls of the opening, facing into it
        faces.add(Face.facing(SIDE, null, new Vec3(1, 0, 0), v(a, 1 - a, a), v(a, 1 - b, b), v(a, 0, b), v(a, 0, a)));
        faces.add(Face.facing(SIDE, null, new Vec3(-1, 0, 0), v(b, 1 - b, b), v(b, 1 - a, a), v(b, 0, a), v(b, 0, b)));
        faces.add(Face.facing(SIDE, null, new Vec3(0, 0, 1), v(b, 0, a), v(a, 0, a), v(a, 1 - a, a), v(b, 1 - a, a)));
        faces.add(Face.facing(SIDE, null, new Vec3(0, 0, -1), v(a, 0, b), v(b, 0, b), v(b, 1 - b, b), v(a, 1 - b, b)));
        Heightfield solid = roof(RoofCorner.STRAIGHT);
        List<Box> boxes = Voxelizer.boxes((x, y, z) -> y <= solid.height(x, z) + 1e-9, Voxelizer.STEPS);
        List<Box> occlusion = Voxelizer.boxes(
                (x, y, z) -> y <= solid.height(x, z) + 1e-9 && !(x > a && x < b && z > a && z < b), Voxelizer.STEPS);
        return new Shape(faces, boxes, occlusion);
    }

    /** A rectangle on the slope y = 1 - z, facing up. */
    private static Face slope(String slot, double x0, double x1, double z0, double z1) {
        return Face.of(slot, null, v(x0, 1 - z0, z0), v(x0, 1 - z1, z1), v(x1, 1 - z1, z1), v(x1, 1 - z0, z0));
    }

    /** A rectangle on the floor, facing down. */
    private static Face floor(double x0, double x1, double z0, double z1) {
        return Face.of(BOTTOM, Side.DOWN, v(x0, 0, z0), v(x1, 0, z0), v(x1, 0, z1), v(x0, 0, z1));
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
