package de.joernott.yacc.core.roof;

import de.joernott.yacc.core.geometry.Heightfield;
import de.joernott.yacc.core.geometry.Heightfield.Piece;
import de.joernott.yacc.core.geometry.Shape;
import de.joernott.yacc.core.geometry.Side;
import de.joernott.yacc.core.skin.SkinSlot;
import java.util.List;

/**
 * The shapes of the roof blocks. All shapes are defined with the high side in the north ({@code facing = north},
 * like stairs) and then turned and, for {@code half = top}, mirrored.
 */
public final class RoofShapes {
    public static final String SLOPE = "slope";
    public static final String BOTTOM = "bottom";
    public static final String SIDE = "side";

    /** The skins of a roof block (concept: slope, bottom, side). */
    public static final List<SkinSlot> ROOF_SLOTS =
            List.of(SkinSlot.normal(SLOPE), SkinSlot.normal(BOTTOM), SkinSlot.normal(SIDE));

    private RoofShapes() {}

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

    /** The shape of a roof block in a block state. */
    public static Shape shape(Heightfield heightfield, Side facing, boolean top) {
        Shape shape = heightfield.shape(BOTTOM, SIDE).facing(facing);
        return top ? shape.mirrorY() : shape;
    }

    private static double[] p(double x, double y, double z) {
        return new double[] {x, y, z};
    }
}
