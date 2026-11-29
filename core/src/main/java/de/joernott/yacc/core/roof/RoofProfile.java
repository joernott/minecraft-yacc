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

    /** The family of the roofs with this profile; roofs of one family form corners with each other. */
    public String family() {
        return family;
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
