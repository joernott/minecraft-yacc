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
}
