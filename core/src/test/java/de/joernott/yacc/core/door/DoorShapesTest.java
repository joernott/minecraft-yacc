package de.joernott.yacc.core.door;

import static org.junit.jupiter.api.Assertions.assertEquals;

import de.joernott.yacc.core.door.DoorStructure.Edge;
import de.joernott.yacc.core.geometry.Face;
import de.joernott.yacc.core.geometry.Side;
import de.joernott.yacc.core.geometry.TexturedFace;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;

class DoorShapesTest {
    /** The texture sides and coordinates of the large faces of a panel. */
    private static Set<String> textures(List<Face> faces) {
        Set<String> textures = new HashSet<>();
        for (Face face : faces) {
            if (Face.isEdge(face.slot())) {
                continue;
            }
            TexturedFace textured = TexturedFace.of(face, 0, false);
            Set<String> uvs = new HashSet<>();
            for (TexturedFace.Uv uv : textured.uvs()) {
                uvs.add(Math.round(uv.u() * 1000) + "/" + Math.round(uv.v() * 1000));
            }
            textures.add(textured.textureSide() + " " + new java.util.TreeSet<>(uvs));
        }
        return textures;
    }

    /** Task 13.11: an open door shows the same texture as the closed one (the bark of a log, not its end grain). */
    @Test
    void openPanelsKeepTheTextureOfTheClosedPanel() {
        Set<String> closed = textures(DoorShapes.panel().faces());
        for (Edge wing : Edge.values()) {
            Set<String> open = textures(DoorShapes.open(wing, false).faces());
            assertEquals(closed, open, wing.toString());
        }
    }

    @Test
    void openPanelsAreTexturedLikeAVerticalPanel() {
        // A drawbridge lies flat when it is open, but keeps the side texture
        for (Face face : DoorShapes.open(Edge.BOTTOM, false).faces()) {
            if (!Face.isEdge(face.slot())) {
                Side side = TexturedFace.of(face, 0, false).textureSide();
                assertEquals(true, side == Side.NORTH || side == Side.SOUTH, side.toString());
            }
        }
    }

    /** Sprint 17: the panel has the slots front (north), back and edge; the knuckles are the hinge. */
    @Test
    void panelsAndHingesHaveTheirSlots() {
        var hinge = DoorShapes.hinge(Edge.LEFT);
        Set<String> slots = new HashSet<>();
        hinge.faces().forEach(f -> slots.add(Face.skinSlot(f.slot())));
        assertEquals(
                Set.of(DoorShapes.FRONT_SLOT, DoorShapes.BACK_SLOT, DoorShapes.EDGE_SLOT, DoorShapes.HINGE_SLOT),
                slots);
        assertEquals(
                DoorShapes.FRONT_SLOT,
                DoorShapes.panel()
                        .faceAt(new de.joernott.yacc.core.geometry.Vec3(0.5, 0.5, 13.0 / 16), Side.NORTH)
                        .slot());
        // The open panel of a wing with the hinge on the left (east) shows its front to the east
        for (Face face : DoorShapes.open(Edge.LEFT, false).faces()) {
            if (face.cull() == Side.EAST || face.normal().x() > 0.9) {
                assertEquals(DoorShapes.FRONT_SLOT, face.slot());
            }
        }
    }

    /** Sprint 19: no hinges, small knuckles, or large bands of 12 pixels from the hinge edge. */
    @Test
    void hingeStyles() {
        assertEquals(
                DoorShapes.panel().boxes().size(),
                DoorShapes.hinge(Edge.LEFT, HingeStyle.NONE).boxes().size());
        var large = DoorShapes.hinge(Edge.LEFT, HingeStyle.LARGE).boxes();
        assertEquals(3, large.size());
        // The hinge edge LEFT is in the east: the bands reach from x = 1 to x = 1/4
        assertEquals(4.0 / 16, large.get(1).minX(), 1e-9);
        assertEquals(1.0, large.get(1).maxX(), 1e-9);
        assertEquals(2.0 / 16, large.get(1).maxY() - large.get(1).minY(), 1e-9);
        // A drawbridge (hinge at the bottom) has upright bands
        var bottom = DoorShapes.hinge(Edge.BOTTOM, HingeStyle.LARGE).boxes();
        assertEquals(12.0 / 16, bottom.get(1).maxY(), 1e-9);
    }
}
