package de.joernott.yacc.core.door;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Deque;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * A door as the mod sees it (concept, "Scalable door"; task 10.3): a connected set of cells in the plane of the door
 * and the hinges among them. Cells have the coordinates {@code u} (to the right, seen from the front of the door) and
 * {@code v} (up). Any connected shape is allowed, so round doors can be built.
 *
 * @param cells the positions of all door blocks, hinges included
 * @param hinges the hinge blocks and the edge of each hinge, where the axis of the door lies
 */
public record DoorStructure(Set<Cell> cells, Map<Cell, Edge> hinges) {
    public DoorStructure {
        cells = Set.copyOf(cells);
        hinges = Map.copyOf(hinges);
        if (!cells.containsAll(hinges.keySet())) {
            throw new IllegalArgumentException("Hinges outside the door: " + hinges.keySet());
        }
    }

    /** A position in the plane of a door. */
    public record Cell(int u, int v) {
        /** The neighbouring cell across the edge. */
        public Cell next(Edge edge) {
            return new Cell(u + edge.du, v + edge.dv);
        }
    }

    /** An edge of a door block, seen from the front of the door. */
    public enum Edge {
        LEFT(-1, 0),
        RIGHT(1, 0),
        BOTTOM(0, -1),
        TOP(0, 1);

        private final int du;
        private final int dv;

        Edge(int du, int dv) {
            this.du = du;
            this.dv = dv;
        }

        public Edge opposite() {
            return switch (this) {
                case LEFT -> RIGHT;
                case RIGHT -> LEFT;
                case BOTTOM -> TOP;
                case TOP -> BOTTOM;
            };
        }

        /** True for the top and bottom edge: the door swings up (garage door) or down (drawbridge). */
        public boolean isHorizontal() {
            return this == BOTTOM || this == TOP;
        }
    }

    /** Why a door is not valid. */
    public enum Problem {
        /** The cells are not connected. */
        NOT_CONNECTED,
        /** Wider or higher than the configured maximum. */
        TOO_LARGE,
        /** More than two hinges. */
        TOO_MANY_HINGES,
        /** Two hinges that are not on opposite sides of the door. */
        HINGES_NOT_OPPOSITE,
        /** A hinge that is not on the outermost row or column of the door on its side. */
        HINGE_NOT_AT_THE_EDGE
    }

    /** The width of the door: the number of columns from the leftmost to the rightmost cell. */
    public int width() {
        return max(Edge.RIGHT) + max(Edge.LEFT) + 1;
    }

    /** The height of the door: the number of rows from the lowest to the highest cell. */
    public int height() {
        return max(Edge.TOP) + max(Edge.BOTTOM) + 1;
    }

    /**
     * The outermost coordinate of the door towards the edge, signed so that larger is further out: the largest
     * {@code u} for {@link Edge#RIGHT}, the negated smallest {@code u} for {@link Edge#LEFT}.
     */
    private int max(Edge edge) {
        int result = Integer.MIN_VALUE;
        for (Cell cell : cells) {
            result = Math.max(result, outwards(cell, edge));
        }
        return result;
    }

    private static int outwards(Cell cell, Edge edge) {
        return cell.u * edge.du + cell.v * edge.dv;
    }

    /** True if the cell is on the outermost row or column of the door towards the edge. */
    public boolean isOutermost(Cell cell, Edge edge) {
        return outwards(cell, edge) == max(edge);
    }

    /** The edges of the hinges: none, one, or two opposite ones. */
    public Set<Edge> hingeEdges() {
        Set<Edge> edges = EnumSet.noneOf(Edge.class);
        edges.addAll(hinges.values());
        return edges;
    }

    /** True if the door has a hinge and is valid, so that it can open (sprint 11). */
    public boolean canOpen(int maxSize) {
        return !hinges.isEmpty() && problem(maxSize) == null;
    }

    /** The first problem of the door, or null if it is valid. A door without hinges is valid but cannot open. */
    public Problem problem(int maxSize) {
        if (cells.isEmpty() || components(cells).size() > 1) {
            return Problem.NOT_CONNECTED;
        }
        if (width() > maxSize || height() > maxSize) {
            return Problem.TOO_LARGE;
        }
        if (hinges.size() > 2) {
            return Problem.TOO_MANY_HINGES;
        }
        if (hinges.size() == 2) {
            List<Edge> edges = new ArrayList<>(hinges.values());
            if (edges.get(0).opposite() != edges.get(1)) {
                return Problem.HINGES_NOT_OPPOSITE;
            }
        }
        for (Map.Entry<Cell, Edge> hinge : hinges.entrySet()) {
            if (!isOutermost(hinge.getKey(), hinge.getValue())) {
                return Problem.HINGE_NOT_AT_THE_EDGE;
            }
        }
        return null;
    }

    /** The door with one more block, a hinge if {@code hinge} is not null. */
    public DoorStructure with(Cell cell, Edge hinge) {
        Set<Cell> newCells = new HashSet<>(cells);
        newCells.add(cell);
        Map<Cell, Edge> newHinges = new LinkedHashMap<>(hinges);
        if (hinge != null) {
            newHinges.put(cell, hinge);
        } else {
            newHinges.remove(cell);
        }
        return new DoorStructure(newCells, newHinges);
    }

    /**
     * The doors that remain when blocks are taken away: one per connected part (a door split into two), each with
     * the hinges in it. Parts without a hinge stay as they are, but cannot open until a hinge is added.
     */
    public List<DoorStructure> without(Collection<Cell> removed) {
        Set<Cell> rest = new HashSet<>(cells);
        rest.removeAll(removed);
        List<DoorStructure> doors = new ArrayList<>();
        for (Set<Cell> part : components(rest)) {
            Map<Cell, Edge> partHinges = new LinkedHashMap<>();
            hinges.forEach((cell, edge) -> {
                if (part.contains(cell)) {
                    partHinges.put(cell, edge);
                }
            });
            doors.add(new DoorStructure(part, partHinges));
        }
        return doors;
    }

    /** The connected parts of a set of cells (neighbours share an edge). */
    public static List<Set<Cell>> components(Set<Cell> cells) {
        List<Set<Cell>> parts = new ArrayList<>();
        Set<Cell> seen = new HashSet<>();
        for (Cell start : cells) {
            if (!seen.add(start)) {
                continue;
            }
            Set<Cell> part = new HashSet<>();
            Deque<Cell> queue = new ArrayDeque<>(List.of(start));
            while (!queue.isEmpty()) {
                Cell cell = queue.removeFirst();
                part.add(cell);
                for (Edge edge : Edge.values()) {
                    Cell next = cell.next(edge);
                    if (cells.contains(next) && seen.add(next)) {
                        queue.addLast(next);
                    }
                }
            }
            parts.add(part);
        }
        return parts;
    }
}
