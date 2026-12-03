package de.joernott.yacc.core.rod;

import de.joernott.yacc.core.geometry.Box;
import de.joernott.yacc.core.geometry.Face;
import de.joernott.yacc.core.geometry.Shape;
import de.joernott.yacc.core.geometry.Shapes;
import de.joernott.yacc.core.geometry.Side;
import de.joernott.yacc.core.skin.SkinSlot;
import java.util.ArrayList;
import java.util.List;

/**
 * The shapes of the lightning rod (sprint 20): Minecraft's rod of 2 × 2 pixels and 12 pixels length with a knob of
 * 4 × 4 × 4 pixels at its tip, pointing in any of six directions.
 */
public final class RodShapes {
    public static final String ROD = "rod";
    public static final String KNOB = "knob";

    /** The skins of the lightning rod. */
    public static final List<SkinSlot> LIGHTNING_ROD_SLOTS = List.of(SkinSlot.normal(ROD), SkinSlot.normal(KNOB));

    private static final double ROD_FROM = 7.0 / 16;
    private static final double ROD_TO = 9.0 / 16;
    private static final double ROD_LENGTH = 12.0 / 16;
    private static final double KNOB_FROM = 6.0 / 16;
    private static final double KNOB_TO = 10.0 / 16;

    private RodShapes() {}

    /** The lightning rod pointing towards {@code facing}: it stands on the opposite side of the block. */
    public static Shape lightningRod(Side facing) {
        Box rod = along(facing, 0, ROD_LENGTH, ROD_FROM, ROD_TO);
        Box knob = along(facing, ROD_LENGTH, 1, KNOB_FROM, KNOB_TO);
        List<Face> faces = new ArrayList<>(Shapes.boxFaces(rod, side -> ROD));
        faces.addAll(Shapes.boxFaces(knob, side -> KNOB));
        // Like Minecraft's rod, it hides nothing behind it
        return new Shape(faces, List.of(rod, knob), List.of());
    }

    /**
     * A box along the axis of {@code facing}, from {@code h0} to {@code h1} (0 at the base, 1 at the tip), with the
     * square cross section from {@code c0} to {@code c1} in both other directions.
     */
    static Box along(Side facing, double h0, double h1, double c0, double c1) {
        return switch (facing) {
            case UP -> new Box(c0, h0, c0, c1, h1, c1);
            case DOWN -> new Box(c0, 1 - h1, c0, c1, 1 - h0, c1);
            case NORTH -> new Box(c0, c0, 1 - h1, c1, c1, 1 - h0);
            case SOUTH -> new Box(c0, c0, h0, c1, c1, h1);
            case WEST -> new Box(1 - h1, c0, c0, 1 - h0, c1, c1);
            case EAST -> new Box(h0, c0, c0, h1, c1, c1);
        };
    }
}
