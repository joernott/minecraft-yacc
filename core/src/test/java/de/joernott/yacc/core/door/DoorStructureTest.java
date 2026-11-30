package de.joernott.yacc.core.door;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import de.joernott.yacc.core.door.DoorStructure.Cell;
import de.joernott.yacc.core.door.DoorStructure.Edge;
import de.joernott.yacc.core.door.DoorStructure.Problem;
import de.joernott.yacc.core.geometry.Box;
import de.joernott.yacc.core.geometry.Shape;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.Test;

class DoorStructureTest {
    private static final int MAX = 16;

    /** A rectangular door of width × height cells with the lower left corner at 0, 0. */
    private static Set<Cell> rectangle(int width, int height) {
        Set<Cell> cells = new HashSet<>();
        for (int u = 0; u < width; u++) {
            for (int v = 0; v < height; v++) {
                cells.add(new Cell(u, v));
            }
        }
        return cells;
    }

    /** A round door: the cells of a disc with the radius, centred on 0, 0. */
    private static Set<Cell> disc(int radius) {
        Set<Cell> cells = new HashSet<>();
        for (int u = -radius; u <= radius; u++) {
            for (int v = -radius; v <= radius; v++) {
                if (u * u + v * v <= radius * radius + radius) {
                    cells.add(new Cell(u, v));
                }
            }
        }
        return cells;
    }

    @Test
    void aSingleHingeIsADoor() {
        DoorStructure door = new DoorStructure(Set.of(new Cell(0, 0)), Map.of(new Cell(0, 0), Edge.LEFT));
        assertNull(door.problem(MAX));
        assertTrue(door.canOpen(MAX));
        assertEquals(1, door.width());
        assertEquals(1, door.height());
    }

    @Test
    void doorsWithoutHingesAreValidButCannotOpen() {
        DoorStructure door = new DoorStructure(rectangle(2, 3), Map.of());
        assertNull(door.problem(MAX));
        assertFalse(door.canOpen(MAX));
    }

    @Test
    void hehHasTwoOppositeHinges() {
        // hinge – extension – hinge: three blocks wide, opening in the middle
        DoorStructure door =
                new DoorStructure(rectangle(3, 1), Map.of(new Cell(0, 0), Edge.LEFT, new Cell(2, 0), Edge.RIGHT));
        assertNull(door.problem(MAX));
        assertEquals(Set.of(Edge.LEFT, Edge.RIGHT), door.hingeEdges());
    }

    @Test
    void hingesMustBeOnOppositeSides() {
        DoorStructure sameSide =
                new DoorStructure(rectangle(2, 2), Map.of(new Cell(0, 0), Edge.LEFT, new Cell(0, 1), Edge.LEFT));
        assertEquals(Problem.HINGES_NOT_OPPOSITE, sameSide.problem(MAX));
        DoorStructure corner =
                new DoorStructure(rectangle(2, 2), Map.of(new Cell(0, 0), Edge.LEFT, new Cell(1, 1), Edge.TOP));
        assertEquals(Problem.HINGES_NOT_OPPOSITE, corner.problem(MAX));
    }

    @Test
    void atMostTwoHinges() {
        DoorStructure door = new DoorStructure(
                rectangle(3, 2),
                Map.of(new Cell(0, 0), Edge.LEFT, new Cell(2, 0), Edge.RIGHT, new Cell(0, 1), Edge.LEFT));
        assertEquals(Problem.TOO_MANY_HINGES, door.problem(MAX));
    }

    @Test
    void hingesAreOnTheOutermostColumnOrRow() {
        DoorStructure inside = new DoorStructure(rectangle(3, 1), Map.of(new Cell(1, 0), Edge.LEFT));
        assertEquals(Problem.HINGE_NOT_AT_THE_EDGE, inside.problem(MAX));
        // A hinge on the left of the rightmost column is not at its edge either
        DoorStructure wrongEdge = new DoorStructure(rectangle(3, 1), Map.of(new Cell(2, 0), Edge.LEFT));
        assertEquals(Problem.HINGE_NOT_AT_THE_EDGE, wrongEdge.problem(MAX));
        // Garage door: a hinge on the top row
        DoorStructure garage = new DoorStructure(rectangle(4, 3), Map.of(new Cell(1, 2), Edge.TOP));
        assertNull(garage.problem(MAX));
        // Drawbridge: hinges on the bottom row
        DoorStructure drawbridge = new DoorStructure(rectangle(4, 3), Map.of(new Cell(0, 0), Edge.BOTTOM));
        assertNull(drawbridge.problem(MAX));
    }

    @Test
    void roundDoorsHaveTheirHingesOnTheOutermostColumn() {
        Set<Cell> disc = disc(3);
        // The leftmost column of the disc is in the middle rows only
        assertFalse(disc.contains(new Cell(-3, 3)));
        DoorStructure hobbit = new DoorStructure(disc, Map.of(new Cell(-3, 0), Edge.LEFT));
        assertNull(hobbit.problem(MAX));
        assertEquals(7, hobbit.width());
        assertEquals(7, hobbit.height());
        // The second column from the left is not the edge, although it is the leftmost cell of its row
        DoorStructure notAtTheEdge = new DoorStructure(disc, Map.of(new Cell(-2, 2), Edge.LEFT));
        assertEquals(Problem.HINGE_NOT_AT_THE_EDGE, notAtTheEdge.problem(MAX));
        // Two wings
        DoorStructure wings = new DoorStructure(disc, Map.of(new Cell(-3, -1), Edge.LEFT, new Cell(3, 1), Edge.RIGHT));
        assertNull(wings.problem(MAX));
    }

    @Test
    void anyConnectedShapeIsAllowed() {
        // An L
        Set<Cell> cells = Set.of(new Cell(0, 0), new Cell(0, 1), new Cell(0, 2), new Cell(1, 0), new Cell(2, 0));
        assertNull(new DoorStructure(cells, Map.of(new Cell(0, 2), Edge.LEFT)).problem(MAX));
        // Cells that only touch at a corner are not connected
        Set<Cell> diagonal = Set.of(new Cell(0, 0), new Cell(1, 1));
        assertEquals(Problem.NOT_CONNECTED, new DoorStructure(diagonal, Map.of()).problem(MAX));
    }

    @Test
    void theSizeIsLimited() {
        assertNull(new DoorStructure(rectangle(16, 16), Map.of()).problem(16));
        assertEquals(Problem.TOO_LARGE, new DoorStructure(rectangle(17, 1), Map.of()).problem(16));
        assertEquals(Problem.TOO_LARGE, new DoorStructure(rectangle(1, 17), Map.of()).problem(16));
        assertEquals(Problem.TOO_LARGE, new DoorStructure(rectangle(3, 1), Map.of()).problem(2));
    }

    @Test
    void addingBlocks() {
        DoorStructure door = new DoorStructure(Set.of(new Cell(0, 0)), Map.of(new Cell(0, 0), Edge.LEFT));
        DoorStructure wider = door.with(new Cell(1, 0), null).with(new Cell(2, 0), Edge.RIGHT);
        assertNull(wider.problem(MAX));
        assertEquals(3, wider.width());
        // An extension left of the hinge takes the hinge off the edge
        assertEquals(
                Problem.HINGE_NOT_AT_THE_EDGE, door.with(new Cell(-1, 0), null).problem(MAX));
    }

    @Test
    void breakingBlocksSplitsDoors() {
        Map<Cell, Edge> hinges = new HashMap<>();
        hinges.put(new Cell(0, 0), Edge.LEFT);
        hinges.put(new Cell(4, 0), Edge.RIGHT);
        DoorStructure door = new DoorStructure(rectangle(5, 1), hinges);
        List<DoorStructure> parts = door.without(Set.of(new Cell(2, 0)));
        assertEquals(2, parts.size());
        for (DoorStructure part : parts) {
            assertEquals(1, part.hinges().size());
            assertTrue(part.canOpen(MAX), part.toString());
        }
        // Breaking one hinge: the door stays in one piece and still opens with the other
        List<DoorStructure> oneHinge = door.without(Set.of(new Cell(0, 0)));
        assertEquals(1, oneHinge.size());
        assertTrue(oneHinge.get(0).canOpen(MAX));
        // Breaking the last hinge: the blocks remain, but the door cannot open
        List<DoorStructure> noHinge = oneHinge.get(0).without(Set.of(new Cell(4, 0)));
        assertEquals(1, noHinge.size());
        assertFalse(noHinge.get(0).canOpen(MAX));
    }

    @Test
    void panelsAreThreeSixteenthsThickAtTheBack() {
        Shape panel = DoorShapes.panel();
        assertEquals(List.of(new Box(0, 0, 13.0 / 16, 1, 1, 1)), panel.boxes());
        assertTrue(panel.occlusion().isEmpty());
        Shape hinge = DoorShapes.hinge(Edge.LEFT);
        // Seen from the front (the north), the left edge is in the east
        assertTrue(hinge.boxes().stream().skip(1).allMatch(box -> box.maxX() == 1 && box.maxZ() == 13.0 / 16));
        assertTrue(DoorShapes.hinge(Edge.TOP).boxes().stream().skip(1).allMatch(box -> box.maxY() == 1));
    }
}
