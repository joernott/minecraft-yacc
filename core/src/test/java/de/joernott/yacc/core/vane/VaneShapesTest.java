package de.joernott.yacc.core.vane;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import de.joernott.yacc.core.geometry.Face;
import de.joernott.yacc.core.geometry.Side;
import org.junit.jupiter.api.Test;

class VaneShapesTest {
    /** Every figure fits into the block, the pole goes through the whole block and only it has collision. */
    @Test
    void figuresFitIntoTheBlock() {
        for (VaneShapes.Figure figure : VaneShapes.Figure.values()) {
            for (Side facing : new Side[] {Side.NORTH, Side.EAST, Side.SOUTH, Side.WEST}) {
                var shape = VaneShapes.shape(figure, facing);
                assertEquals(1, shape.boxes().size(), figure.toString());
                assertEquals(VaneShapes.pole(), shape.boxes().get(0));
                for (Face face : shape.faces()) {
                    for (var p : face.positions()) {
                        assertTrue(
                                p.x() > -1e-9
                                        && p.x() < 1 + 1e-9
                                        && p.y() > -1e-9
                                        && p.y() < 1 + 1e-9
                                        && p.z() > -1e-9
                                        && p.z() < 1 + 1e-9,
                                figure + " " + facing + " " + p);
                    }
                }
            }
        }
    }

    /** Task 23.3: the figures use the width of the block (animals 13 to 16 pixels). */
    @Test
    void figuresUseTheWidthOfTheBlock() {
        for (VaneShapes.Figure figure : VaneShapes.Figure.values()) {
            if (figure != VaneShapes.Figure.CROSS) {
                assertTrue(figure.width() >= 13 || figure.height() >= 13, figure.toString());
            }
        }
    }

    /** Task 23.3: the crescent opens at 45° upwards: the upper right corner is empty, the lower left part is filled. */
    @Test
    void theCrescentOpensDiagonally() {
        var crescent = VaneShapes.Figure.CRESCENT;
        assertTrue(!crescent.filled(11, 4), "The opening is filled");
        assertTrue(crescent.filled(2, 12) || crescent.filled(3, 12), "The back of the crescent is empty");
    }

    /** Task 23.3: facing north, the figure stands across the block along the north-south axis. */
    @Test
    void figuresFaceTheFourSides() {
        var north = VaneShapes.shape(VaneShapes.Figure.FISH, Side.NORTH);
        for (Face face : north.faces()) {
            if (face.slot().equals(VaneShapes.FIGURE)) {
                for (var p : face.positions()) {
                    assertTrue(Math.abs(p.x() - 0.5) <= 0.5 / 16 + 1e-9, "Not across the north-south axis: " + p);
                }
            }
        }
    }
}
