package de.joernott.yacc.core.slab;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import de.joernott.yacc.core.geometry.Box;
import de.joernott.yacc.core.geometry.Face;
import de.joernott.yacc.core.geometry.Shape;
import de.joernott.yacc.core.roof.Anchor;
import org.junit.jupiter.api.Test;

class SlabShapesTest {
    @Test
    void theBottomSlabCarriesItsAnchorToTheTop() {
        Shape shape = SlabShapes.shape(false);
        Box anchor = shape.boxes().get(1);
        assertEquals(0.5, shape.boxes().get(0).maxY(), 1e-9);
        assertEquals(0.5, anchor.minY(), 1e-9);
        assertEquals(1, anchor.maxY(), 1e-9);
        assertEquals(4.0 / 16, anchor.maxX() - anchor.minX(), 1e-9);
    }

    @Test
    void theTopSlabLetsItsAnchorHangToTheBottom() {
        Shape shape = SlabShapes.shape(true);
        Box anchor = shape.boxes().get(1);
        assertEquals(0.5, shape.boxes().get(0).minY(), 1e-9);
        assertEquals(0, anchor.minY(), 1e-9);
        assertEquals(0.5, anchor.maxY(), 1e-9);
    }

    @Test
    void everyFaceBelongsToASlot() {
        for (boolean top : new boolean[] {false, true}) {
            Shape shape = SlabShapes.shape(top);
            // Six faces of the slab, five of the anchor
            assertEquals(11, shape.faces().size());
            for (Face face : shape.faces()) {
                String slot = Face.skinSlot(face.slot());
                assertTrue(SlabShapes.SLOTS.stream().anyMatch(s -> s.id().equals(slot)), slot);
            }
            assertEquals(
                    5,
                    shape.faces().stream()
                            .filter(f -> f.slot().equals(Anchor.SLOT))
                            .count());
        }
    }
}
