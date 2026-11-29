package de.joernott.yacc.core.roof;

import de.joernott.yacc.core.geometry.Heightfield;
import de.joernott.yacc.core.geometry.Heightfield.Piece;
import de.joernott.yacc.core.geometry.Side;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * The shapes of top roofs: the caps that finish roofs of odd width. Each of the four sides of a cap either slopes
 * down (a roof below or next to it leads up to it) or is open (the ridge continues there, or the cap ends with a
 * gable). One rule covers all shapes of the concept: the ridge ({@code ^}, two opposite slopes), the hip end
 * (three), the pyramid (four), the ridge corner (two neighbouring slopes), the T junction (one) and the crossing
 * (none).
 *
 * <p>The height of a cap is {@code base + pitch · f(x, z)}, at most 1. {@code f} is the maximum over the open
 * sides of the ridge that runs towards that side: {@code min(distance to the two sides next to it, distance to
 * the side opposite)}; without open sides it is the distance to the nearest side (a pyramid). For the 45° roof the
 * pitch is 1 and the cap reaches half a block in the middle.
 */
public final class TopRoofShapes {
    /** The center, the corners and the middles of the sides: the cap is flat in each of the 8 triangles. */
    private static final double[][] RING = {{0, 0}, {0.5, 0}, {1, 0}, {1, 0.5}, {1, 1}, {0.5, 1}, {0, 1}, {0, 0.5}};

    private TopRoofShapes() {}

    /**
     * The cap with the sloped sides {@code slopes} (horizontal sides of a block facing north).
     *
     * @param pitch height gained per block towards the middle: 1 for the 45° roof, 2 for the steep, 0.5 for the wide
     * @param base height of the edges of the slopes
     */
    public static Heightfield cap(Set<Side> slopes, double pitch, double base) {
        List<Piece> pieces = new ArrayList<>();
        for (int i = 0; i < RING.length; i++) {
            double[] a = RING[i];
            double[] b = RING[(i + 1) % RING.length];
            pieces.add(Piece.through(
                    RoofShapes.SLOPE,
                    point(0.5, 0.5, slopes, pitch, base),
                    point(a[0], a[1], slopes, pitch, base),
                    point(b[0], b[1], slopes, pitch, base)));
        }
        return new Heightfield(pieces);
    }

    /** The height of the cap at a point of the floor. */
    public static double height(double x, double z, Set<Side> slopes, double pitch, double base) {
        double f;
        if (slopes.size() == 4) {
            f = Math.min(Math.min(x, 1 - x), Math.min(z, 1 - z));
        } else {
            f = 0;
            for (Side open : List.of(Side.NORTH, Side.EAST, Side.SOUTH, Side.WEST)) {
                if (!slopes.contains(open)) {
                    f = Math.max(f, arm(x, z, open));
                }
            }
        }
        return Math.min(1, base + pitch * f);
    }

    /** The ridge running towards an open side. */
    private static double arm(double x, double z, Side open) {
        return switch (open) {
            case NORTH -> Math.min(Math.min(x, 1 - x), 1 - z);
            case SOUTH -> Math.min(Math.min(x, 1 - x), z);
            case WEST -> Math.min(Math.min(z, 1 - z), 1 - x);
            case EAST -> Math.min(Math.min(z, 1 - z), x);
            default -> throw new IllegalArgumentException(open.name());
        };
    }

    private static double[] point(double x, double z, Set<Side> slopes, double pitch, double base) {
        return new double[] {x, height(x, z, slopes, pitch, base), z};
    }
}
