package de.joernott.yacc.core.door;

import de.joernott.yacc.core.door.DoorStructure.Edge;
import de.joernott.yacc.core.geometry.Box;
import de.joernott.yacc.core.geometry.Face;
import de.joernott.yacc.core.geometry.Shape;
import de.joernott.yacc.core.geometry.Shapes;
import de.joernott.yacc.core.geometry.Side;
import de.joernott.yacc.core.geometry.Vec3;
import java.util.ArrayList;
import java.util.List;

/**
 * The shapes of door blocks (task 10.1), defined facing north: a panel 3/16 thick at the back of the block, like
 * vanilla doors. Hinges have two knuckles on the front of the panel at their edge. Seen from the front (from the
 * north), the left edge is in the east and the right edge in the west.
 */
public final class DoorShapes {
    /** The skin slot of door blocks before sprint 17, now the front. */
    public static final String SLOT = "door";

    /** The skin slots of door blocks (sprint 17): the faces of the panel, its edges and the hinges. */
    public static final String FRONT_SLOT = "front";

    public static final String BACK_SLOT = "back";
    public static final String EDGE_SLOT = "edge";
    public static final String HINGE_SLOT = "hinge";

    /** Thickness of the panel. */
    public static final double THICKNESS = 3.0 / 16;

    private static final double FRONT = 1 - THICKNESS;
    private static final double KNUCKLE = 1.0 / 16;
    private static final double KNUCKLE_WIDTH = 2.0 / 16;
    private static final double[][] KNUCKLE_SPANS = {{2.0 / 16, 6.0 / 16}, {10.0 / 16, 14.0 / 16}};
    /** The large bands (sprint 19): 2 pixels wide where the knuckles are, 12 pixels (3/4 of the block) long. */
    private static final double[][] BAND_SPANS = {{3.0 / 16, 5.0 / 16}, {11.0 / 16, 13.0 / 16}};

    private static final double BAND_LENGTH = 12.0 / 16;

    private DoorShapes() {}

    /** The panel of an extension block. */
    public static Shape panel() {
        Box panel = new Box(0, 0, FRONT, 1, 1, 1);
        List<Face> faces = Shapes.boxFaces(panel, DoorShapes::slot);
        // Doors let light through like vanilla doors and don't hide the faces behind them (see-through skins)
        return new Shape(faces, List.of(panel), List.of());
    }

    /** The panel of a hinge with the knuckles at {@code edge}. */
    public static Shape hinge(Edge edge) {
        return hinge(edge, HingeStyle.SMALL);
    }

    /**
     * The panel of a hinge at {@code edge} in a style (sprint 19): no hinges, two small knuckles, or two large bands
     * of 12 × 2 pixels at the heights of the knuckles, across the panel from the hinge edge.
     */
    public static Shape hinge(Edge edge, HingeStyle style) {
        Shape panel = panel();
        if (style == HingeStyle.NONE) {
            return panel;
        }
        List<Face> faces = new ArrayList<>(panel.faces());
        List<Box> boxes = new ArrayList<>(panel.boxes());
        for (double[] span : style == HingeStyle.LARGE ? BAND_SPANS : KNUCKLE_SPANS) {
            Box knuckle = style == HingeStyle.LARGE ? band(edge, span[0], span[1]) : knuckle(edge, span[0], span[1]);
            boxes.add(knuckle);
            faces.addAll(Shapes.boxFaces(knuckle, side -> HINGE_SLOT));
        }
        return new Shape(faces, boxes, List.of());
    }

    /**
     * The panel of an open door block (task 11.5), defined for a door facing north: it lies at the side of the hinge
     * edge of its wing (seen from the front of the closed door), reaching from the back of the block to the front, or
     * only over the back half for a half of the split middle block (see {@link DoorSwing}).
     */
    public static Shape open(Edge wing, boolean half) {
        double front = half ? 0.5 : 0;
        Box panel = switch (wing) {
            case LEFT -> new Box(1 - THICKNESS, 0, front, 1, 1, 1);
            case RIGHT -> new Box(0, 0, front, THICKNESS, 1, 1);
            case BOTTOM -> new Box(0, 0, front, 1, THICKNESS, 1);
            case TOP -> new Box(0, 1 - THICKNESS, front, 1, 1, 1);
        };
        // The large faces show the skins of the front and the back, the narrow ones the edge. The front of the
        // closed door (north) turns to the outer side of the hinge edge
        Side frontSide = switch (wing) {
            case LEFT -> Side.EAST;
            case RIGHT -> Side.WEST;
            case BOTTOM -> Side.DOWN;
            case TOP -> Side.UP;
        };
        List<Face> faces = new ArrayList<>();
        for (Face face : Shapes.boxFaces(
                panel,
                side -> side == frontSide
                        ? FRONT_SLOT
                        : side == frontSide.opposite() ? BACK_SLOT : Face.edge(EDGE_SLOT))) {
            // The texture stays where it was on the closed door, e.g. the bark of a log on a drawbridge (task 13.11)
            faces.add(face.withTexture(point -> closedPoint(wing, point)));
        }
        return new Shape(faces, List.of(panel), List.of());
    }

    /**
     * The point of the closed door that a point of an open block was before the door opened: the point turned back
     * around the axis of the wing. Whole blocks between the two don't matter for the texture.
     */
    static Vec3 closedPoint(Edge wing, Vec3 open) {
        double h = THICKNESS / 2;
        // Opening turns the inside of the door (seen from the axis) to the front (north): closing turns it back
        return switch (wing) {
            case LEFT -> {
                double ax = 1 - h;
                double az = 1 - h;
                double dx = open.x() - ax;
                double dz = open.z() - az;
                yield new Vec3(ax + dz, open.y(), az - dx);
            }
            case RIGHT -> {
                double ax = h;
                double az = 1 - h;
                double dx = open.x() - ax;
                double dz = open.z() - az;
                yield new Vec3(ax - dz, open.y(), az + dx);
            }
            case BOTTOM -> {
                double ay = h;
                double az = 1 - h;
                double dy = open.y() - ay;
                double dz = open.z() - az;
                yield new Vec3(open.x(), ay - dz, az + dy);
            }
            case TOP -> {
                double ay = 1 - h;
                double az = 1 - h;
                double dy = open.y() - ay;
                double dz = open.z() - az;
                yield new Vec3(open.x(), ay + dz, az - dy);
            }
        };
    }

    /** A large band: 12 pixels from the hinge edge across the front of the panel (sprint 19). */
    private static Box band(Edge edge, double from, double to) {
        double z0 = FRONT - KNUCKLE;
        return switch (edge) {
            case LEFT -> new Box(1 - BAND_LENGTH, from, z0, 1, to, FRONT);
            case RIGHT -> new Box(0, from, z0, BAND_LENGTH, to, FRONT);
            case BOTTOM -> new Box(from, 0, z0, to, BAND_LENGTH, FRONT);
            case TOP -> new Box(from, 1 - BAND_LENGTH, z0, to, 1, FRONT);
        };
    }

    private static Box knuckle(Edge edge, double from, double to) {
        double z0 = FRONT - KNUCKLE;
        return switch (edge) {
            case LEFT -> new Box(1 - KNUCKLE_WIDTH, from, z0, 1, to, FRONT);
            case RIGHT -> new Box(0, from, z0, KNUCKLE_WIDTH, to, FRONT);
            case BOTTOM -> new Box(from, 0, z0, to, KNUCKLE_WIDTH, FRONT);
            case TOP -> new Box(from, 1 - KNUCKLE_WIDTH, z0, to, 1, FRONT);
        };
    }

    /** The front and back of the panel show the skin, the narrow sides its edge. */
    /** The slot of a face of the closed panel: front (north), back (south), the others the edge. */
    private static String slot(Side side) {
        return side == Side.NORTH ? FRONT_SLOT : side == Side.SOUTH ? BACK_SLOT : Face.edge(EDGE_SLOT);
    }
}
