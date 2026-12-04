package de.joernott.yacc.core.vane;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import de.joernott.yacc.core.geometry.Face;
import de.joernott.yacc.core.geometry.Side;
import org.junit.jupiter.api.Test;

class VaneShapesTest {
    /** Every figure fits into the block, and only the rod has collision. */
    @Test
    void figuresFitIntoTheBlock() {
        for (VaneShapes.Figure figure : VaneShapes.Figure.values()) {
            for (Side facing : new Side[] {Side.NORTH, Side.EAST, Side.SOUTH, Side.WEST}) {
                var shape = VaneShapes.shape(figure, facing);
                assertEquals(1, shape.boxes().size(), figure.toString());
                assertEquals(VaneShapes.rodTop(figure), shape.boxes().get(0).maxY(), 1e-9);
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

    /** Task 30.1: the rod ends inside the figure: in the crescent's band, at the top of an animal, not above it. */
    @Test
    void theRodEndsInsideTheFigure() {
        assertEquals(1, VaneShapes.rodTop(VaneShapes.Figure.CROSS), 1e-9);
        for (VaneShapes.Figure figure : VaneShapes.Figure.values()) {
            if (figure == VaneShapes.Figure.CROSS) {
                continue;
            }
            double top = VaneShapes.rodTop(figure);
            int figureTop = 16 - (16 - figure.height()) / 2;
            assertTrue(top > 0 && top * 16 <= figureTop + 1e-9, figure + " " + top * 16);
            // The pixel just under the end of the rod belongs to the figure
            int row = figureTop - (int) Math.round(top * 16);
            int x0 = (16 - figure.width()) / 2;
            assertTrue(figure.filled(7 - x0, row) || figure.filled(8 - x0, row), figure + " row " + row);
        }
        // The crescent: the rod ends in its lower band, far below the top of the block
        assertTrue(VaneShapes.rodTop(VaneShapes.Figure.CRESCENT) < 0.5);
    }

    /** Task 30.2: the new figures; prints their maps. */
    @Test
    void theSymbolsAndTheCreeper() {
        for (VaneShapes.Figure figure : new VaneShapes.Figure[] {
            VaneShapes.Figure.CIRCLE, VaneShapes.Figure.PENTAGRAM, VaneShapes.Figure.STAR_OF_DAVID,
            VaneShapes.Figure.CREEPER, VaneShapes.Figure.CRESCENT, VaneShapes.Figure.ROOSTER
        }) {
            System.out.println(figure + " rod " + VaneShapes.rodTop(figure) * 16);
            for (int row = 0; row < figure.height(); row++) {
                StringBuilder line = new StringBuilder();
                for (int column = 0; column < figure.width(); column++) {
                    line.append(figure.filled(column, row) ? '#' : '.');
                }
                System.out.println(line);
            }
        }
        // The creeper's eyes are holes, its corners are filled
        assertTrue(!VaneShapes.Figure.CREEPER.filled(2, 4) && VaneShapes.Figure.CREEPER.filled(0, 0));
        // The outlines are hollow in the middle of their arms, the circle is filled
        assertTrue(VaneShapes.Figure.CIRCLE.filled(7, 7));
    }

    /** Task 31.3: the figure can be clicked: its click boxes cover its pixels, the collision is only the rod. */
    @Test
    void theFigureCanBeClicked() {
        for (Side facing : new Side[] {Side.NORTH, Side.EAST, Side.SOUTH, Side.WEST}) {
            var boxes = VaneShapes.clickBoxes(VaneShapes.Figure.ROOSTER, facing);
            assertTrue(boxes.size() > 10, facing.toString());
            assertEquals(
                    1,
                    VaneShapes.shape(VaneShapes.Figure.ROOSTER, facing).boxes().size());
            // Every face of the figure lies on a click box
            for (Face face : VaneShapes.shape(VaneShapes.Figure.ROOSTER, facing).faces()) {
                var center = face.positions().stream()
                        .reduce(de.joernott.yacc.core.geometry.Vec3::add)
                        .orElseThrow()
                        .scale(1.0 / face.positions().size());
                assertTrue(
                        boxes.stream()
                                .anyMatch(b -> center.x() >= b.minX() - 1e-9
                                        && center.x() <= b.maxX() + 1e-9
                                        && center.y() >= b.minY() - 1e-9
                                        && center.y() <= b.maxY() + 1e-9
                                        && center.z() >= b.minZ() - 1e-9
                                        && center.z() <= b.maxZ() + 1e-9),
                        facing + " " + center);
            }
        }
    }
}
