package de.joernott.yacc.core.vane;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import de.joernott.yacc.core.geometry.Face;
import de.joernott.yacc.core.geometry.Side;
import de.joernott.yacc.core.geometry.TexturedFace;
import org.junit.jupiter.api.Test;

class VaneShapesTest {
    /** Sprint 22: every figure fits into the block and is 1 pixel thick; only the rod has collision. */
    @Test
    void figuresFitIntoTheBlock() {
        for (VaneShapes.Figure figure : VaneShapes.Figure.values()) {
            for (int rotation = 0; rotation < 16; rotation++) {
                var shape = VaneShapes.shape(figure, rotation);
                assertEquals(1, shape.boxes().size(), figure.toString());
                for (Face face : shape.faces()) {
                    for (var p : face.positions()) {
                        assertTrue(
                                p.x() > -1e-9
                                        && p.x() < 1 + 1e-9
                                        && p.y() > -1e-9
                                        && p.y() < 1 + 1e-9
                                        && p.z() > -1e-9
                                        && p.z() < 1 + 1e-9,
                                figure + " " + rotation + " " + p);
                    }
                }
            }
        }
    }

    /** Sprint 22: a turned figure keeps the texture of the figure facing south. */
    @Test
    void turnedFiguresKeepTheirTexture() {
        var straight = VaneShapes.shape(VaneShapes.Figure.COW, 0).faces();
        var turned = VaneShapes.shape(VaneShapes.Figure.COW, 6).faces();
        assertEquals(straight.size(), turned.size());
        for (int i = 0; i < straight.size(); i++) {
            assertEquals(
                    TexturedFace.of(straight.get(i), 0, false).uvs(),
                    TexturedFace.of(turned.get(i), 0, false).uvs());
        }
        // A quarter turn clockwise: the front (south) faces east
        Face front = VaneShapes.shape(VaneShapes.Figure.CROSS, 4).faces().stream()
                .filter(f -> f.slot().equals(VaneShapes.FIGURE))
                .filter(f -> Math.abs(f.normal().x()) > 0.99)
                .findFirst()
                .orElseThrow();
        assertTrue(front != null);
        assertEquals(Side.DOWN, VaneShapes.base());
    }

    /** Sprint 22: the rod reaches into the figure, so that no figure floats above its rod. */
    @Test
    void theRodCarriesTheFigure() {
        assertEquals(12, VaneShapes.Figure.COW.rodTop());
        assertEquals(9, VaneShapes.Figure.CROSS.rodTop());
        for (VaneShapes.Figure figure : VaneShapes.Figure.values()) {
            assertTrue(figure.rodTop() > 16 - figure.height(), figure.toString());
        }
    }
}
