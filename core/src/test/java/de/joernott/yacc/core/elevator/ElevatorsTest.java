package de.joernott.yacc.core.elevator;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import de.joernott.yacc.core.geometry.Face;
import de.joernott.yacc.core.geometry.Side;
import de.joernott.yacc.core.geometry.Vec3;
import java.util.OptionalInt;
import java.util.Set;
import org.junit.jupiter.api.Test;

class ElevatorsTest {
    private static final Set<Integer> ELEVATORS = Set.of(-60, -50, 0, 200, 310);

    private static OptionalInt target(int from, boolean up, Set<Integer> blocked) {
        return Elevators.target(from, -64, 319, up, ELEVATORS::contains, y -> !blocked.contains(y));
    }

    @Test
    void theNextElevatorUpOrDown() {
        assertEquals(OptionalInt.of(0), target(-50, true, Set.of()));
        assertEquals(OptionalInt.of(-60), target(-50, false, Set.of()));
    }

    @Test
    void thereIsNoLimitOfDistance() {
        assertEquals(OptionalInt.of(200), target(0, true, Set.of()));
        assertEquals(OptionalInt.of(310), target(200, true, Set.of()));
    }

    @Test
    void elevatorsWithoutRoomAreSkipped() {
        assertEquals(OptionalInt.of(200), target(-50, true, Set.of(0)));
        assertEquals(OptionalInt.empty(), target(310, true, Set.of()));
        assertEquals(OptionalInt.empty(), target(-60, false, Set.of()));
    }

    @Test
    void arrowsLieJustInFrontOfTheirSide() {
        for (Side side : Elevators.ARROW_SIDES) {
            Face arrow = Elevators.arrow(side);
            assertEquals(side, arrow.cull());
            assertTrue(arrow.normal().subtract(side.normal()).length() < 1e-9, side.name());
            for (Vec3 p : arrow.positions()) {
                double depth = p.dot(side.normal());
                assertTrue(depth > 0 || side.normal().x() + side.normal().z() < 0, side + " " + p);
            }
            assertEquals(Elevators.FACE_SLOTS.get(side), arrow.slot());
        }
    }
}
