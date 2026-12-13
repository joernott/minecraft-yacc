package de.joernott.yacc.block;

import de.joernott.yacc.core.geometry.Side;
import de.joernott.yacc.core.roof.TopRoofShapes.Corner;
import java.util.EnumSet;
import java.util.Locale;
import java.util.Set;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.block.state.properties.EnumProperty;

/**
 * The block state property {@code form} of top roofs (task 36.3): the sides to which the cap slopes down (the letters
 * N, E, S, W; FLAT for none) and its low corners. A corner can only be low between two sides that don't slope, so
 * of the 256 combinations of four sides and four corners only these 47 occur. Before 0.7.0 the caps had eight
 * boolean properties, which gave 256 block states for every other combination of properties.
 */
public enum TopRoofForm implements StringRepresentable {
    FLAT(0, 0),
    FLAT_LOW_NE(0, 1),
    FLAT_LOW_SE(0, 2),
    FLAT_LOW_SW(0, 4),
    FLAT_LOW_NW(0, 8),
    FLAT_LOW_NE_SE(0, 3),
    FLAT_LOW_NE_SW(0, 5),
    FLAT_LOW_NE_NW(0, 9),
    FLAT_LOW_SE_SW(0, 6),
    FLAT_LOW_SE_NW(0, 10),
    FLAT_LOW_SW_NW(0, 12),
    FLAT_LOW_NE_SE_SW(0, 7),
    FLAT_LOW_NE_SE_NW(0, 11),
    FLAT_LOW_NE_SW_NW(0, 13),
    FLAT_LOW_SE_SW_NW(0, 14),
    FLAT_LOW_NE_SE_SW_NW(0, 15),
    N(1, 0),
    N_LOW_SE(1, 2),
    N_LOW_SW(1, 4),
    N_LOW_SE_SW(1, 6),
    E(2, 0),
    E_LOW_SW(2, 4),
    E_LOW_NW(2, 8),
    E_LOW_SW_NW(2, 12),
    S(4, 0),
    S_LOW_NE(4, 1),
    S_LOW_NW(4, 8),
    S_LOW_NE_NW(4, 9),
    W(8, 0),
    W_LOW_NE(8, 1),
    W_LOW_SE(8, 2),
    W_LOW_NE_SE(8, 3),
    NE(3, 0),
    NE_LOW_SW(3, 4),
    NS(5, 0),
    NW(9, 0),
    NW_LOW_SE(9, 2),
    ES(6, 0),
    ES_LOW_NW(6, 8),
    EW(10, 0),
    SW(12, 0),
    SW_LOW_NE(12, 1),
    NES(7, 0),
    NEW(11, 0),
    NSW(13, 0),
    ESW(14, 0),
    NESW(15, 0);

    public static final EnumProperty<TopRoofForm> PROPERTY = EnumProperty.create("form", TopRoofForm.class);

    private static final Side[] SIDES = {Side.NORTH, Side.EAST, Side.SOUTH, Side.WEST};
    private static final Corner[] CORNERS = {
        Corner.NORTH_EAST, Corner.SOUTH_EAST, Corner.SOUTH_WEST, Corner.NORTH_WEST
    };
    private static final TopRoofForm[] BY_MASK = new TopRoofForm[256];

    static {
        for (TopRoofForm form : values()) {
            BY_MASK[form.slopeMask | form.cornerMask << 4] = form;
        }
    }

    private final int slopeMask;
    private final int cornerMask;

    TopRoofForm(int slopeMask, int cornerMask) {
        this.slopeMask = slopeMask;
        this.cornerMask = cornerMask;
    }

    /** The sides to which the cap slopes down. */
    public Set<Side> slopes() {
        Set<Side> slopes = EnumSet.noneOf(Side.class);
        for (int i = 0; i < SIDES.length; i++) {
            if ((slopeMask & 1 << i) != 0) {
                slopes.add(SIDES[i]);
            }
        }
        return slopes;
    }

    /** True if the cap slopes down to the side. */
    public boolean slopes(Side side) {
        return slopes().contains(side);
    }

    /** The low corners of the cap. */
    public Set<Corner> low() {
        Set<Corner> low = EnumSet.noneOf(Corner.class);
        for (int i = 0; i < CORNERS.length; i++) {
            if ((cornerMask & 1 << i) != 0) {
                low.add(CORNERS[i]);
            }
        }
        return low;
    }

    /** The form with these slopes and low corners; a corner next to a sloping side is not low. */
    public static TopRoofForm of(Set<Side> slopes, Set<Corner> low) {
        int mask = 0;
        for (int i = 0; i < SIDES.length; i++) {
            if (slopes.contains(SIDES[i])) {
                mask |= 1 << i;
            }
        }
        for (int i = 0; i < CORNERS.length; i++) {
            Corner corner = CORNERS[i];
            if (low.contains(corner)
                    && !slopes.contains(corner.northSouth())
                    && !slopes.contains(corner.eastWest())) {
                mask |= 1 << i + 4;
            }
        }
        return BY_MASK[mask];
    }

    @Override
    public String getSerializedName() {
        return name().toLowerCase(Locale.ROOT);
    }
}
