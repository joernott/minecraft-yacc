package de.joernott.yacc.core.door;

import de.joernott.yacc.core.door.DoorStructure.Cell;
import de.joernott.yacc.core.door.DoorStructure.Edge;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * The geometry of an opening door (task 11.1). Positions are given in the coordinates of the door: {@code u} to the
 * right and {@code v} up as in {@link DoorStructure}, and {@code w} forwards, towards the side the door faces. The
 * closed door lies in the blocks with w = 0, its panel at their back.
 *
 * <p>Every wing swings a quarter turn forwards around the axis at its hinge edge, which runs along the middle of the
 * panel. A block at the distance {@code k} from the axis ends up in the block k in front of the axis, its panel at the
 * side of the hinge edge: the open door is the closed door turned exactly, block for block. A door with two hinges
 * opens into two wings that meet in the middle; with an odd width, the middle block is split and each wing takes
 * half of it (hinge – extension – hinge: two wings of 1.5 blocks).
 */
public final class DoorSwing {
    private DoorSwing() {}

    /** A block position in the coordinates of a door. */
    public record Pos(int u, int v, int w) {}

    /** Which part of a closed block moves with a wing. */
    public enum Part {
        /** The whole block. */
        FULL,
        /** The half next to the hinge of the wing, of the split middle block. */
        HALF
    }

    /**
     * Where a part of a closed block goes when the door opens.
     *
     * @param cell the closed block
     * @param part the part of it
     * @param open the block the part takes when the door is open; its panel lies at the side of the hinge edge, a half
     *     in the back half of the block
     */
    public record Move(Cell cell, Part part, Pos open) {}

    /**
     * One wing of an open door.
     *
     * @param hinge the edge of the hinges of the wing, where its axis lies
     * @param moves where its blocks go
     * @param sweep the blocks the wing passes through while it swings, including its open blocks but not the closed
     *     door; they must be free (or belong to the door) for the door to open
     */
    public record Wing(Edge hinge, List<Move> moves, Set<Pos> sweep) {}

    /**
     * The wings of a door that can open ({@link DoorStructure#canOpen}): one for each hinge edge.
     *
     * @throws IllegalArgumentException if the door has no hinge
     */
    public static List<Wing> wings(DoorStructure door) {
        Set<Edge> edges = door.hingeEdges();
        if (edges.isEmpty()) {
            throw new IllegalArgumentException("A door without hinges does not open");
        }
        // The axis of each wing: the outermost coordinate of the door on its side
        Map<Edge, Integer> axes = new LinkedHashMap<>();
        for (Edge edge : edges) {
            axes.put(edge, axis(door, edge));
        }
        // With two hinges the door opens in the middle between the two axes
        Edge first = edges.iterator().next();
        double middle = edges.size() == 2 ? (axes.get(first) + axes.get(first.opposite())) / 2.0 : Double.NaN;
        List<Wing> wings = new ArrayList<>();
        for (Edge edge : edges) {
            int axis = axes.get(edge);
            List<Move> moves = new ArrayList<>();
            Set<Pos> sweep = new LinkedHashSet<>();
            for (Cell cell : door.cells()) {
                // Distance of the near and the far side of the block from the axis
                double near = Math.abs(along(cell, edge) - axis);
                double far = near + 1;
                if (!Double.isNaN(middle)) {
                    double limit = Math.abs(middle - axis);
                    if (near >= limit) {
                        continue;
                    }
                    far = Math.min(far, limit);
                }
                Part part = far - near < 1 ? Part.HALF : Part.FULL;
                int k = (int) near;
                moves.add(new Move(cell, part, open(cell, edge, axis, k)));
                addSweep(sweep, cell, edge, axis, near, far);
            }
            // The closed door is free once it opens
            for (Cell cell : door.cells()) {
                sweep.remove(new Pos(cell.u(), cell.v(), 0));
            }
            wings.add(new Wing(edge, moves, sweep));
        }
        return wings;
    }

    /**
     * The coordinate of the axis of a wing: the outer edge of the outermost blocks on the side of the hinge, in the
     * coordinate across the axis ({@code u} for left and right, {@code v} for bottom and top).
     */
    private static int axis(DoorStructure door, Edge edge) {
        boolean low = edge == Edge.LEFT || edge == Edge.BOTTOM;
        int result = low ? Integer.MAX_VALUE : Integer.MIN_VALUE;
        for (Cell cell : door.cells()) {
            int c = (int) along(cell, edge);
            result = low ? Math.min(result, c) : Math.max(result, c);
        }
        return result;
    }

    /** The coordinate of the near side of the cell across the axis of the edge. */
    private static double along(Cell cell, Edge edge) {
        return switch (edge) {
            case LEFT -> cell.u();
            case RIGHT -> cell.u() + 1;
            case BOTTOM -> cell.v();
            case TOP -> cell.v() + 1;
        };
    }

    /** The open block of the part of a cell at the distance k from the axis. */
    private static Pos open(Cell cell, Edge edge, int axis, int k) {
        return switch (edge) {
            case LEFT -> new Pos(axis, cell.v(), k);
            case RIGHT -> new Pos(axis - 1, cell.v(), k);
            case BOTTOM -> new Pos(cell.u(), axis, k);
            case TOP -> new Pos(cell.u(), axis - 1, k);
        };
    }

    /**
     * The closed cell of an open block of the wing with the hinge edge whose axis is at {@code axis}: the inverse of
     * the opening, used to close a door from its open blocks.
     */
    public static Cell closed(Edge edge, int axis, Pos open) {
        return switch (edge) {
            case LEFT -> new Cell(axis + open.w(), open.v());
            case RIGHT -> new Cell(axis - 1 - open.w(), open.v());
            case BOTTOM -> new Cell(open.u(), axis + open.w());
            case TOP -> new Cell(open.u(), axis - 1 - open.w());
        };
    }

    /**
     * The axis of a wing of the door: the outer edge of its outermost blocks on the side of the hinge, in the
     * coordinate across the axis ({@code u} for left and right hinges, {@code v} for bottom and top hinges).
     */
    public static int axisOf(DoorStructure door, Edge edge) {
        return axis(door, edge);
    }

    /**
     * Adds the blocks that the part of a cell from {@code near} to {@code far} from the axis passes through: the
     * quarter ring between these radii in front of the axis, in the row (or column) of the cell.
     */
    private static void addSweep(Set<Pos> sweep, Cell cell, Edge edge, int axis, double near, double far) {
        int size = (int) Math.ceil(far);
        for (int i = 0; i < size; i++) {
            for (int j = 0; j < size; j++) {
                // The block i away from the axis across the door and j in front of it
                double closest = Math.hypot(i, j);
                double farthest = Math.hypot(i + 1, j + 1);
                if (closest >= far || farthest <= near) {
                    continue;
                }
                sweep.add(at(cell, edge, axis, i, j));
            }
        }
    }

    /** The block i away from the axis (towards the door) and j in front of it, in the row or column of the cell. */
    private static Pos at(Cell cell, Edge edge, int axis, int i, int j) {
        return switch (edge) {
            case LEFT -> new Pos(axis + i, cell.v(), j);
            case RIGHT -> new Pos(axis - 1 - i, cell.v(), j);
            case BOTTOM -> new Pos(cell.u(), axis + i, j);
            case TOP -> new Pos(cell.u(), axis - 1 - i, j);
        };
    }
}
