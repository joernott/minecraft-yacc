package de.joernott.yacc.core.roof;

import de.joernott.yacc.core.geometry.Box;
import de.joernott.yacc.core.geometry.Face;
import de.joernott.yacc.core.geometry.Heightfield;
import de.joernott.yacc.core.geometry.Shape;
import de.joernott.yacc.core.geometry.Shapes;
import de.joernott.yacc.core.geometry.Side;
import java.util.ArrayList;
import java.util.List;

/**
 * The anchor of roof blocks (sprint 21): a box of 4 × 4 pixels, the size of the knob of a lightning rod, in the middle
 * of the block, from the roof surface up to the top of the block. A lightning rod or a weather vane stands on it; on an
 * upside-down roof (mirrored) a lamp hangs from it.
 */
public final class Anchor {
    /** The skin slot of the anchor. */
    public static final String SLOT = "anchor";

    private static final double FROM = 6.0 / 16;
    private static final double TO = 10.0 / 16;

    private Anchor() {}

    /**
     * The shape (a roof facing north, before it is turned) with the anchor standing on {@code surface}. The box starts
     * at the lowest point of the surface under it and has no bottom face, so nothing flickers where it meets the roof.
     */
    public static Shape add(Shape shape, Heightfield surface) {
        double low = 1;
        for (double[] p : new double[][] {{FROM, FROM}, {FROM, TO}, {TO, FROM}, {TO, TO}, {0.5, 0.5}}) {
            low = Math.min(low, surface.height(p[0], p[1]));
        }
        if (low >= 1 - 1e-9) {
            return shape;
        }
        Box box = new Box(FROM, Math.max(0, low), FROM, TO, 1, TO);
        List<Face> faces = new ArrayList<>(shape.faces());
        for (Face face : Shapes.boxFaces(box, side -> SLOT)) {
            if (face.normal().y() > -0.5) {
                faces.add(face);
            }
        }
        List<Box> boxes = new ArrayList<>(shape.boxes());
        boxes.add(box);
        return new Shape(faces, boxes, shape.occlusion());
    }

    /** The box of the anchor from height {@code from} to {@code to} (the anchor slab, sprint 27). */
    public static Box box(double from, double to) {
        return new Box(FROM, from, FROM, TO, to, TO);
    }

    /** The side on which the anchor reaches out of the block: the top, or the bottom of an upside-down roof. */
    public static Side side(boolean upsideDown) {
        return upsideDown ? Side.DOWN : Side.UP;
    }
}
