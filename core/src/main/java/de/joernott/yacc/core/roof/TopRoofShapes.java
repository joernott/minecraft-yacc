package de.joernott.yacc.core.roof;

import de.joernott.yacc.core.geometry.Heightfield;
import de.joernott.yacc.core.geometry.Side;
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
    private TopRoofShapes() {}

    /**
     * The cap with the sloped sides {@code slopes} (horizontal sides of a block facing north).
     *
     * @param pitch height gained per block towards the middle: 1 for the 45° roof, 2 for the steep, 0.5 for the wide
     * @param base height of the edges of the slopes
     */
    public static Heightfield cap(Set<Side> slopes, double pitch, double base) {
        return cap(slopes, pitch, base, false);
    }

    /**
     * The cap, plain or shingled (task 9.6). A shingled cap has one row of tiles on each slope: it starts
     * {@link RoofProfile#STEP} higher at the edge and runs out at the ridge.
     */
    public static Heightfield cap(Set<Side> slopes, double pitch, double base, boolean shingled) {
        if (!shingled) {
            return Heightfield.fan(RoofShapes.SLOPE, (x, z) -> height(x, z, slopes, pitch, base));
        }
        return Heightfield.fan(RoofShapes.SLOPE, (x, z) -> shingledHeight(x, z, slopes, pitch, base))
                .withPlain((x, z) -> height(x, z, slopes, pitch, base));
    }

    /** The height of the shingled cap. */
    public static double shingledHeight(double x, double z, Set<Side> slopes, double pitch, double base) {
        double plain = height(x, z, slopes, pitch, base);
        double f = (plain - base) / pitch;
        double bump = f < 0.5 ? RoofProfile.STEP * (1 - 2 * f) : 0;
        return Math.min(1, plain + bump);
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
}
