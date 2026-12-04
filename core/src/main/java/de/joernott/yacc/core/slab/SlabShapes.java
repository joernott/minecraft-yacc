package de.joernott.yacc.core.slab;

import de.joernott.yacc.core.geometry.Box;
import de.joernott.yacc.core.geometry.Face;
import de.joernott.yacc.core.geometry.Shape;
import de.joernott.yacc.core.geometry.Shapes;
import de.joernott.yacc.core.geometry.Side;
import de.joernott.yacc.core.roof.Anchor;
import de.joernott.yacc.core.skin.SkinSlot;
import java.util.ArrayList;
import java.util.List;

/**
 * The anchor slab (sprint 27, concept review of the elevator and the anchor slab): a bottom or top slab with the anchor
 * of the roofs in its middle, reaching from the slab to the top of the block (bottom slab) or to its bottom (top slab).
 */
public final class SlabShapes {
    public static final String TOP = "up";
    public static final String BOTTOM = "down";
    public static final String SIDE = "side";

    /** The slots: top, bottom and side of the slab, and the anchor (decision A3). */
    public static final List<SkinSlot> SLOTS =
            List.of(SkinSlot.normal(TOP), SkinSlot.normal(BOTTOM), SkinSlot.normal(SIDE), SkinSlot.normal(Anchor.SLOT));

    private SlabShapes() {}

    /** The shape of the bottom slab ({@code top == false}) or the top slab. */
    public static Shape shape(boolean top) {
        Box slab = top ? new Box(0, 0.5, 0, 1, 1, 1) : new Box(0, 0, 0, 1, 0.5, 1);
        Box anchor = top ? Anchor.box(0, 0.5) : Anchor.box(0.5, 1);
        List<Face> faces = new ArrayList<>(Shapes.boxFaces(slab, side -> switch (side) {
            case UP -> TOP;
            case DOWN -> BOTTOM;
            default -> SIDE;
        }));
        // The anchor has no face where it meets the slab
        Side hidden = top ? Side.UP : Side.DOWN;
        for (Face face : Shapes.boxFaces(anchor, side -> side == hidden ? "" : Anchor.SLOT)) {
            if (!face.slot().isEmpty()) {
                faces.add(face);
            }
        }
        return new Shape(faces, List.of(slab, anchor));
    }
}
