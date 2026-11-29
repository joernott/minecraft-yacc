package de.joernott.yacc.core.geometry;

import java.util.Comparator;
import java.util.List;

/**
 * The shape of a yacc block in one block state: the faces that are rendered, the boxes for collision and outline,
 * and the boxes that block light and hide the faces of neighbours (usually the same, but a window lets light
 * through and is still solid). Shapes are defined facing north and rotated to the {@code facing} of the block.
 */
public record Shape(List<Face> faces, List<Box> boxes, List<Box> occlusion) {
    public Shape {
        faces = List.copyOf(faces);
        boxes = List.copyOf(boxes);
        occlusion = List.copyOf(occlusion);
    }

    /** A shape whose occlusion is its collision. */
    public Shape(List<Face> faces, List<Box> boxes) {
        this(faces, boxes, boxes);
    }

    /** The shape after a quarter turn clockwise seen from above. */
    public Shape rotateY() {
        return new Shape(
                faces.stream().map(Face::rotateY).toList(),
                boxes.stream().map(Box::rotateY).toList(),
                occlusion.stream().map(Box::rotateY).toList());
    }

    /** The shape of a block defined facing north, turned to face {@code facing} (a horizontal side). */
    public Shape facing(Side facing) {
        Shape shape = this;
        for (int i = 0; i < facing.quarterTurnsFromNorth(); i++) {
            shape = shape.rotateY();
        }
        return shape;
    }

    /** The shape upside down (mirrored at the plane y = 0.5). */
    public Shape mirrorY() {
        return new Shape(
                faces.stream().map(Face::mirrorY).toList(),
                boxes.stream().map(Box::mirrorY).toList(),
                occlusion.stream().map(Box::mirrorY).toList());
    }

    /**
     * The face that a player clicked: the face nearest to the hit point. The hit point lies on the outline,
     * which only approximates slopes, so it is rarely exactly on a face. If two faces are equally near (an edge),
     * the one that faces the clicked side of the outline wins.
     *
     * @param hit the hit point in block coordinates
     * @param side the side of the outline box that was hit
     */
    public Face faceAt(Vec3 hit, Side side) {
        return faces.stream()
                .min(Comparator.<Face>comparingDouble(f -> Math.round(f.distanceTo(hit) * 1e6) / 1e6)
                        .thenComparing(f -> -f.normal().dot(side.normal())))
                .orElseThrow(() -> new IllegalStateException("A shape without faces"));
    }
}
