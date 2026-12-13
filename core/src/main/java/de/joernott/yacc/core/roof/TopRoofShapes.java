package de.joernott.yacc.core.roof;

import de.joernott.yacc.core.geometry.Face;
import de.joernott.yacc.core.geometry.Heightfield;
import de.joernott.yacc.core.geometry.Shape;
import de.joernott.yacc.core.geometry.Side;
import de.joernott.yacc.core.geometry.Vec3;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

/**
 * The shapes of top roofs: the caps that finish roofs of odd width. The cap slopes down to the roofs below that lead
 * up to it, and nowhere else (task 9.16):
 *
 * <ul>
 *   <li>a side slopes if the roof next to the block below rises along that whole side (a straight roof facing the
 *       cap or an inner corner);
 *   <li>a corner is low if a roof below rises to it only there: an inner corner or a roof diagonally below, as in
 *       the inside of an L-shaped roof;
 *   <li>everywhere else the cap stays at the height of its ridge, so a cap on a roof with tiles on one side only
 *       slopes to that side and is flat on the other.
 * </ul>
 *
 * <p>The height of a cap is {@code base + pitch · f(x, z)}, at most 1, with {@code f} the distance to the nearest
 * sloping side or low corner, at most one half. This covers all shapes of the concept: the ridge ({@code ^}, two
 * opposite slopes), the hip end (three), the pyramid (four), the ridge corner (two neighbouring slopes and the low
 * corner between the other two), the T junction (one slope and two low corners) and the crossing (four low
 * corners). For the 45° roof the pitch is 1 and the cap reaches half a block in the middle.
 */
public final class TopRoofShapes {
    private TopRoofShapes() {}

    /** A corner of the floor of a cap. */
    public enum Corner {
        NORTH_EAST(Side.NORTH, Side.EAST, 1, 0),
        SOUTH_EAST(Side.SOUTH, Side.EAST, 1, 1),
        SOUTH_WEST(Side.SOUTH, Side.WEST, 0, 1),
        NORTH_WEST(Side.NORTH, Side.WEST, 0, 0);

        private final Side northSouth;
        private final Side eastWest;
        private final double x;
        private final double z;

        Corner(Side northSouth, Side eastWest, double x, double z) {
            this.northSouth = northSouth;
            this.eastWest = eastWest;
            this.x = x;
            this.z = z;
        }

        /** The north or south side at the corner. */
        public Side northSouth() {
            return northSouth;
        }

        /** The east or west side at the corner. */
        public Side eastWest() {
            return eastWest;
        }

        /** The corner between two neighbouring horizontal sides, in any order. */
        public static Corner of(Side a, Side b) {
            for (Corner corner : values()) {
                if ((corner.northSouth == a && corner.eastWest == b)
                        || (corner.northSouth == b && corner.eastWest == a)) {
                    return corner;
                }
            }
            throw new IllegalArgumentException(a + " and " + b + " are no neighbouring sides");
        }
    }

    /** A plain cap without low corners (see {@link #cap(Set, Set, double, double, boolean)}). */
    public static Heightfield cap(Set<Side> slopes, double pitch, double base) {
        return cap(slopes, EnumSet.noneOf(Corner.class), pitch, base, false);
    }

    /**
     * The cap with the sloped sides {@code slopes} and the low corners {@code low} (horizontal sides of a block facing
     * north), plain or shingled (task 9.6). A shingled cap has one row of tiles on each slope: it starts {@link
     * RoofProfile#STEP} higher at the edge and runs out at the ridge.
     *
     * @param pitch height gained per block towards the middle: 1 for the 45° roof, 2 for the steep, 0.5 for the wide
     * @param base height of the edges of the slopes
     */
    public static Heightfield cap(Set<Side> slopes, Set<Corner> low, double pitch, double base, boolean shingled) {
        if (!shingled) {
            return Heightfield.fan(RoofShapes.SLOPE, (x, z) -> height(x, z, slopes, low, pitch, base));
        }
        return Heightfield.fan(RoofShapes.SLOPE, (x, z) -> shingledHeight(x, z, slopes, low, pitch, base))
                .withPlain((x, z) -> height(x, z, slopes, low, pitch, base));
    }

    /**
     * The shape of a cap (task 9.15). A shingled cap has ridge tiles lying on its shingles: on the hips from every
     * corner between two slopes to the middle, and on every ridge from the middle to a side that does not slope but
     * whose surface falls to both of its neighbouring sides, so that the ridges of neighbouring caps continue each
     * other. Ridges along x overlap towards the east, ridges along z towards the south.
     */
    public static Shape shape(Set<Side> slopes, Set<Corner> low, double pitch, double base, boolean shingled) {
        return shape(slopes, low, pitch, base, shingled, false);
    }

    /** The top roof with the anchor in its middle if {@code anchor} (sprint 21); it ends in the square of the anchor. */
    public static Shape shape(
            Set<Side> slopes, Set<Corner> low, double pitch, double base, boolean shingled, boolean anchor) {
        Shape plain = shapeWithoutAnchor(slopes, low, pitch, base, shingled);
        return anchor ? Anchor.add(plain, cap(slopes, low, pitch, base, false)) : plain;
    }

    /** The hit boxes and the occlusion of a cap without the faces of the roof (task 36.2). */
    public static Shape solid(
            Set<Side> slopes, Set<Corner> low, double pitch, double base, boolean shingled, boolean anchor) {
        Shape solid = cap(slopes, low, pitch, base, shingled).solid();
        return anchor ? Anchor.add(solid, cap(slopes, low, pitch, base, false)) : solid;
    }

    private static Shape shapeWithoutAnchor(
            Set<Side> slopes, Set<Corner> low, double pitch, double base, boolean shingled) {
        Shape shape =
                RoofShapes.sides(cap(slopes, low, pitch, base, shingled).shape(RoofShapes.BOTTOM, RoofShapes.SIDE));
        if (!shingled) {
            return shape;
        }
        double peak = Math.min(1, base + pitch * 0.5);
        // The shingles: one row per slope, from STEP above the edge to the ridge
        double edge = base + RoofProfile.STEP;
        double rise = 2 * (peak - edge);
        double[] north = {edge, 0, rise};
        double[] south = {edge + rise, 0, -rise};
        double[] west = {edge, rise, 0};
        double[] east = {edge + rise, -rise, 0};
        Vec3 middle = new Vec3(0.5, peak, 0.5);
        List<Face> faces = new ArrayList<>(shape.faces());
        String slot = RoofShapes.RIDGE;
        List<double[]> alongX = List.of(north, south);
        List<double[]> alongZ = List.of(west, east);
        if (ridgeTowards(Side.WEST, slopes, low)) {
            faces.addAll(RidgeTiles.ridge(new Vec3(0, peak, 0.5), middle, alongX, 1, 0, slot));
        }
        if (ridgeTowards(Side.EAST, slopes, low)) {
            faces.addAll(RidgeTiles.ridge(middle, new Vec3(1, peak, 0.5), alongX, 1, 0, slot));
        }
        if (ridgeTowards(Side.NORTH, slopes, low)) {
            faces.addAll(RidgeTiles.ridge(new Vec3(0.5, peak, 0), middle, alongZ, 1, 0, slot));
        }
        if (ridgeTowards(Side.SOUTH, slopes, low)) {
            faces.addAll(RidgeTiles.ridge(middle, new Vec3(0.5, peak, 1), alongZ, 1, 0, slot));
        }
        // Hips: from a corner between two slopes up to the middle. They start at the bare corner, where the hip of the
        // corner block below ends: starting at the edge of the shingles, STEP higher, left a gap on steep roofs (23.3)
        for (Corner corner : Corner.values()) {
            if (slopes.contains(corner.northSouth) && slopes.contains(corner.eastWest)) {
                List<double[]> planes = List.of(
                        corner.northSouth == Side.NORTH ? north : south, corner.eastWest == Side.WEST ? west : east);
                faces.addAll(RidgeTiles.ridge(new Vec3(corner.x, base, corner.z), middle, planes, 1, 0, slot));
            }
        }
        return new Shape(faces, shape.boxes(), shape.occlusion());
    }

    /**
     * True if a ridge runs from the middle to the side: the side does not slope, and the cap falls to both sides
     * next to it, to a slope or to the low corner on the way to the side.
     */
    private static boolean ridgeTowards(Side side, Set<Side> slopes, Set<Corner> low) {
        if (slopes.contains(side)) {
            return false;
        }
        List<Side> flanks = side == Side.WEST || side == Side.EAST
                ? List.of(Side.NORTH, Side.SOUTH)
                : List.of(Side.WEST, Side.EAST);
        for (Side flank : flanks) {
            if (!slopes.contains(flank) && !low.contains(Corner.of(side, flank))) {
                return false;
            }
        }
        return true;
    }

    /** The height of the shingled cap. */
    public static double shingledHeight(
            double x, double z, Set<Side> slopes, Set<Corner> low, double pitch, double base) {
        double f = distance(x, z, slopes, low);
        double bump = f < 0.5 ? RoofProfile.STEP * (1 - 2 * f) : 0;
        return Math.min(1, base + pitch * f + bump);
    }

    /** The height of the cap at a point of the floor. */
    public static double height(double x, double z, Set<Side> slopes, Set<Corner> low, double pitch, double base) {
        return Math.min(1, base + pitch * distance(x, z, slopes, low));
    }

    /** The distance to the nearest slope or low corner, at most one half. */
    private static double distance(double x, double z, Set<Side> slopes, Set<Corner> low) {
        double f = 0.5;
        for (Side side : slopes) {
            f = Math.min(
                    f,
                    switch (side) {
                        case NORTH -> z;
                        case SOUTH -> 1 - z;
                        case WEST -> x;
                        case EAST -> 1 - x;
                        default -> 0.5;
                    });
        }
        for (Corner corner : low) {
            f = Math.min(f, Math.max(Math.abs(x - corner.x), Math.abs(z - corner.z)));
        }
        return f;
    }
}
