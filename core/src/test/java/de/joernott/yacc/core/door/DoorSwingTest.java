package de.joernott.yacc.core.door;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import de.joernott.yacc.core.door.DoorStructure.Cell;
import de.joernott.yacc.core.door.DoorStructure.Edge;
import de.joernott.yacc.core.door.DoorSwing.Move;
import de.joernott.yacc.core.door.DoorSwing.Part;
import de.joernott.yacc.core.door.DoorSwing.Pos;
import de.joernott.yacc.core.door.DoorSwing.Wing;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;

class DoorSwingTest {
    private static Set<Cell> rectangle(int width, int height) {
        Set<Cell> cells = new HashSet<>();
        for (int u = 0; u < width; u++) {
            for (int v = 0; v < height; v++) {
                cells.add(new Cell(u, v));
            }
        }
        return cells;
    }

    private static Map<Cell, Move> byCell(Wing wing) {
        return wing.moves().stream().collect(Collectors.toMap(Move::cell, move -> move));
    }

    @Test
    void aDoorWithoutHingeDoesNotOpen() {
        assertThrows(
                IllegalArgumentException.class, () -> DoorSwing.wings(new DoorStructure(rectangle(2, 1), Map.of())));
    }

    @Test
    void theDoorSwingsForwardsAroundItsHinge() {
        // Three blocks wide, hinge on the left: block k from the hinge ends up k in front of the hinge column
        DoorStructure door = new DoorStructure(rectangle(3, 2), Map.of(new Cell(0, 0), Edge.LEFT));
        List<Wing> wings = DoorSwing.wings(door);
        assertEquals(1, wings.size());
        Map<Cell, Move> moves = byCell(wings.get(0));
        assertEquals(6, moves.size());
        for (int u = 0; u < 3; u++) {
            for (int v = 0; v < 2; v++) {
                Move move = moves.get(new Cell(u, v));
                assertEquals(new Pos(0, v, u), move.open());
                assertEquals(Part.FULL, move.part());
            }
        }
        // Hinge on the right: mirrored
        DoorStructure right = new DoorStructure(rectangle(3, 1), Map.of(new Cell(2, 0), Edge.RIGHT));
        Map<Cell, Move> rightMoves = byCell(DoorSwing.wings(right).get(0));
        assertEquals(new Pos(2, 0, 2), rightMoves.get(new Cell(0, 0)).open());
        assertEquals(new Pos(2, 0, 0), rightMoves.get(new Cell(2, 0)).open());
    }

    @Test
    void theSweepIsTheQuarterCircleInFrontOfTheDoor() {
        DoorStructure door = new DoorStructure(rectangle(3, 1), Map.of(new Cell(0, 0), Edge.LEFT));
        Set<Pos> sweep = DoorSwing.wings(door).get(0).sweep();
        // The open blocks
        assertTrue(sweep.containsAll(Set.of(new Pos(0, 0, 1), new Pos(0, 0, 2))));
        // Inside the quarter circle of radius 3
        assertTrue(sweep.contains(new Pos(1, 0, 1)));
        assertTrue(sweep.contains(new Pos(2, 0, 2)));
        assertTrue(sweep.contains(new Pos(2, 0, 1)));
        // Outside: behind the door, beyond the radius, in other rows
        assertFalse(sweep.stream().anyMatch(pos -> pos.w() < 0 || pos.w() > 2 || pos.v() != 0));
        // The closed door itself is not part of the sweep
        assertFalse(sweep.contains(new Pos(1, 0, 0)));
        assertFalse(sweep.contains(new Pos(2, 0, 0)));
    }

    @Test
    void hehOpensIntoTwoWingsOfOneAndAHalfBlocks() {
        DoorStructure heh =
                new DoorStructure(rectangle(3, 1), Map.of(new Cell(0, 0), Edge.LEFT, new Cell(2, 0), Edge.RIGHT));
        List<Wing> wings = DoorSwing.wings(heh);
        assertEquals(2, wings.size());
        Map<Edge, Wing> byEdge = new HashMap<>();
        wings.forEach(wing -> byEdge.put(wing.hinge(), wing));
        Map<Cell, Move> left = byCell(byEdge.get(Edge.LEFT));
        Map<Cell, Move> right = byCell(byEdge.get(Edge.RIGHT));
        assertEquals(Set.of(new Cell(0, 0), new Cell(1, 0)), left.keySet());
        assertEquals(Set.of(new Cell(2, 0), new Cell(1, 0)), right.keySet());
        // The middle block is split: each wing takes the half next to it
        assertEquals(new Move(new Cell(1, 0), Part.HALF, new Pos(0, 0, 1)), left.get(new Cell(1, 0)));
        assertEquals(new Move(new Cell(1, 0), Part.HALF, new Pos(2, 0, 1)), right.get(new Cell(1, 0)));
        assertEquals(Part.FULL, left.get(new Cell(0, 0)).part());
        // The wings sweep only their own half
        assertFalse(byEdge.get(Edge.LEFT).sweep().stream().anyMatch(pos -> pos.u() > 1));
        assertFalse(byEdge.get(Edge.RIGHT).sweep().stream().anyMatch(pos -> pos.u() < 1));
    }

    @Test
    void evenDoorsWithTwoHingesSplitBetweenTheBlocks() {
        DoorStructure door =
                new DoorStructure(rectangle(4, 1), Map.of(new Cell(0, 0), Edge.LEFT, new Cell(3, 0), Edge.RIGHT));
        for (Wing wing : DoorSwing.wings(door)) {
            assertEquals(2, wing.moves().size());
            assertTrue(wing.moves().stream().allMatch(move -> move.part() == Part.FULL));
        }
    }

    @Test
    void garageDoorsAndDrawbridgesSwingAroundHorizontalAxes() {
        // Garage door: hinge at the top, the door ends up lying in front of the top row
        DoorStructure garage = new DoorStructure(rectangle(2, 3), Map.of(new Cell(0, 2), Edge.TOP));
        Map<Cell, Move> moves = byCell(DoorSwing.wings(garage).get(0));
        assertEquals(new Pos(1, 2, 0), moves.get(new Cell(1, 2)).open());
        assertEquals(new Pos(1, 2, 2), moves.get(new Cell(1, 0)).open());
        // Drawbridge: hinge at the bottom, the door lies in front of the bottom row
        DoorStructure bridge = new DoorStructure(rectangle(2, 3), Map.of(new Cell(0, 0), Edge.BOTTOM));
        Map<Cell, Move> bridgeMoves = byCell(DoorSwing.wings(bridge).get(0));
        assertEquals(new Pos(0, 0, 2), bridgeMoves.get(new Cell(0, 2)).open());
        assertTrue(DoorSwing.wings(bridge).get(0).sweep().stream().allMatch(pos -> pos.v() <= 2 && pos.w() <= 2));
    }

    @Test
    void roundDoorsTurnAsOneBlock() {
        // A door with a narrower top row: all rows turn around the same axis
        Set<Cell> cells = new HashSet<>(rectangle(4, 3));
        cells.remove(new Cell(0, 2));
        cells.remove(new Cell(1, 2));
        DoorStructure door = new DoorStructure(cells, Map.of(new Cell(0, 0), Edge.LEFT));
        Wing wing = DoorSwing.wings(door).get(0);
        Map<Cell, Move> moves = byCell(wing);
        // The top row starts two blocks from the axis
        assertEquals(new Pos(0, 2, 2), moves.get(new Cell(2, 2)).open());
        // Its sweep is a ring: the blocks near the axis are not passed
        assertFalse(wing.sweep().contains(new Pos(0, 2, 0)));
        assertTrue(wing.sweep().contains(new Pos(0, 2, 3)));
    }

    @Test
    void closingIsTheInverseOfOpening() {
        DoorStructure heh =
                new DoorStructure(rectangle(5, 2), Map.of(new Cell(0, 0), Edge.LEFT, new Cell(4, 1), Edge.RIGHT));
        for (Wing wing : DoorSwing.wings(heh)) {
            int axis = DoorSwing.axisOf(heh, wing.hinge());
            for (Move move : wing.moves()) {
                assertEquals(move.cell(), DoorSwing.closed(wing.hinge(), axis, move.open()));
            }
        }
        DoorStructure garage = new DoorStructure(rectangle(2, 3), Map.of(new Cell(0, 2), Edge.TOP));
        Wing wing = DoorSwing.wings(garage).get(0);
        for (Move move : wing.moves()) {
            assertEquals(move.cell(), DoorSwing.closed(Edge.TOP, DoorSwing.axisOf(garage, Edge.TOP), move.open()));
        }
    }
}
