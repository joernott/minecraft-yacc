package de.joernott.yacc.core.roof;

import java.util.List;

/**
 * The height of a roof block along its slope, as a function of {@code u}: 0 at the eaves side of the block, 1 at
 * the high side. A corner joins the profiles of two roofs: the outer corner is the lower, the inner corner the
 * higher of the two.
 */
public enum RoofProfile {
    /** The 45° roof: rises one block over one block. */
    ROOF("roof", true) {
        @Override
        public double height(double u) {
            return u;
        }
    },
    /** The lower half of the steep roof: reaches the top at half depth. */
    STEEP_LOWER("steep_lower", true) {
        @Override
        public double height(double u) {
            return Math.min(1, 2 * u);
        }
    },
    /** The upper half of the steep roof: starts at half depth. */
    STEEP_UPPER("steep_upper", false) {
        @Override
        public double height(double u) {
            return Math.max(0, 2 * u - 1);
        }
    },
    /** The lower half of the wide roof: rises to half height. */
    WIDE_LOWER("wide_lower", true) {
        @Override
        public double height(double u) {
            return 0.5 * u;
        }
    },
    /** The upper half of the wide roof: from half to full height. */
    WIDE_UPPER("wide_upper", false) {
        @Override
        public double height(double u) {
            return 0.5 + 0.5 * u;
        }
    };

    private final String family;
    private final boolean eaves;

    RoofProfile(String family, boolean eaves) {
        this.family = family;
        this.eaves = eaves;
    }

    /** The height at {@code u} (0 at the eaves side, 1 at the high side of the block). */
    public abstract double height(double u);

    /** Number of rows of shingles per block. */
    public static final int ROWS = 2;

    /** How far the lower edge of a row of shingles sticks out above the slope (2/16 block). */
    public static final double STEP = 2.0 / 16;

    /** The part of the block along the slope that slopes: from {@code [0]} to {@code [1]}. */
    public double[] sloped() {
        return switch (this) {
            case STEEP_LOWER -> new double[] {0, 0.5};
            case STEEP_UPPER -> new double[] {0.5, 1};
            default -> new double[] {0, 1};
        };
    }

    /**
     * The height of the shingled version: the sloped part is covered by {@link #ROWS} rows of tiles. Each row starts
     * {@link #STEP} above the slope at its lower edge and runs out on the slope at its upper edge, where the edge of
     * the next row overlaps it.
     */
    public double shingled(double u) {
        return height(u) + bump(u);
    }

    /** What the shingles add to the slope at {@code u}. */
    public double bump(double u) {
        double[] range = sloped();
        if (u < range[0] - 1e-12 || u > range[1] + 1e-12) {
            return 0;
        }
        double row = (range[1] - range[0]) / ROWS;
        double position = (u - range[0]) / row;
        int index = Math.min((int) Math.floor(position + 1e-12), ROWS - 1);
        return STEP * (1 - (position - index));
    }

    /** The values of u where the shingled profile has a corner or a jump. */
    public List<Double> breaks() {
        double[] range = sloped();
        List<Double> breaks = new java.util.ArrayList<>();
        for (int i = 0; i <= ROWS; i++) {
            breaks.add(range[0] + i * (range[1] - range[0]) / ROWS);
        }
        return breaks;
    }

    /**
     * The linear pieces of the shingled profile, as {@code {a, b}} with height {@code a + b·u}: every piece of the
     * slope with and without the shingle of every row.
     */
    List<double[]> shingledPieces() {
        List<double[]> pieces = new java.util.ArrayList<>(pieces());
        double[] range = sloped();
        double row = (range[1] - range[0]) / ROWS;
        for (double[] piece : pieces()) {
            for (int k = 0; k < ROWS; k++) {
                // STEP * (1 - ((u - start) / row - k))
                double a = STEP * (1 + k) + STEP * range[0] / row;
                double b = -STEP / row;
                pieces.add(new double[] {piece[0] + a, piece[1] + b});
            }
        }
        return pieces;
    }

    /**
     * True if the roof still rises at its high side, so that two such roofs back to back form a ridge (task 34.1). The
     * lower half of the steep roof is flat there.
     */
    public boolean ridged() {
        return sloped()[1] >= 1 - 1e-9;
    }

    /** The top row of the shingles as {@code {a, b}} with height {@code a + b·u}. */
    double[] topRow() {
        double[] piece = pieces().get(0);
        double[] range = sloped();
        double row = (range[1] - range[0]) / ROWS;
        return new double[] {piece[0] + STEP * ROWS + STEP * range[0] / row, piece[1] - STEP / row};
    }

    /** The family of the roofs with this profile; roofs of one family form corners with each other. */
    public String family() {
        return family;
    }

    /** Height gained per block along the slope: 1 for the 45° roof, 2 for the steep and 0.5 for the wide roof. */
    public double pitch() {
        return switch (this) {
            case ROOF -> 1;
            case STEEP_LOWER, STEEP_UPPER -> 2;
            case WIDE_LOWER, WIDE_UPPER -> 0.5;
        };
    }

    /**
     * True for the parts that start at the eaves (45° roof, lower halves). They also form mixed corners with each
     * other; upper halves only form corners with their own family.
     */
    public boolean atEaves() {
        return eaves;
    }

    /** True if roofs of these two profiles form corners with each other. */
    public boolean joins(RoofProfile other) {
        return this == other || (eaves && other.eaves);
    }

    /** The profile of a family, or null. */
    public static RoofProfile ofFamily(String family) {
        for (RoofProfile profile : values()) {
            if (profile.family.equals(family)) {
                return profile;
            }
        }
        return null;
    }

    /** The linear pieces of the profile, as {@code {a, b}} with height {@code a + b·u}. */
    List<double[]> pieces() {
        return switch (this) {
            case ROOF -> List.of(new double[] {0, 1});
            case STEEP_LOWER -> List.of(new double[] {0, 2}, new double[] {1, 0});
            case STEEP_UPPER -> List.of(new double[] {-1, 2}, new double[] {0, 0});
            case WIDE_LOWER -> List.of(new double[] {0, 0.5});
            case WIDE_UPPER -> List.of(new double[] {0.5, 0.5});
        };
    }
}
