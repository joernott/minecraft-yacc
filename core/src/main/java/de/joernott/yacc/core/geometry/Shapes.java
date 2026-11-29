package de.joernott.yacc.core.geometry;

import java.util.ArrayList;
import java.util.List;

/** Building blocks for shapes. */
public final class Shapes {
    private Shapes() {}

    /** The faces of an axis-aligned box. Faces on the sides of the block cull against their neighbour. */
    public static List<Face> boxFaces(Box box, SlotNames slots) {
        double x0 = box.minX();
        double y0 = box.minY();
        double z0 = box.minZ();
        double x1 = box.maxX();
        double y1 = box.maxY();
        double z1 = box.maxZ();
        List<Face> faces = new ArrayList<>();
        faces.add(Face.of(
                slots.of(Side.DOWN),
                y0 == 0 ? Side.DOWN : null,
                new Vec3(x0, y0, z0),
                new Vec3(x1, y0, z0),
                new Vec3(x1, y0, z1),
                new Vec3(x0, y0, z1)));
        faces.add(Face.of(
                slots.of(Side.UP),
                y1 == 1 ? Side.UP : null,
                new Vec3(x0, y1, z0),
                new Vec3(x0, y1, z1),
                new Vec3(x1, y1, z1),
                new Vec3(x1, y1, z0)));
        faces.add(Face.of(
                slots.of(Side.NORTH),
                z0 == 0 ? Side.NORTH : null,
                new Vec3(x0, y0, z0),
                new Vec3(x0, y1, z0),
                new Vec3(x1, y1, z0),
                new Vec3(x1, y0, z0)));
        faces.add(Face.of(
                slots.of(Side.SOUTH),
                z1 == 1 ? Side.SOUTH : null,
                new Vec3(x0, y0, z1),
                new Vec3(x1, y0, z1),
                new Vec3(x1, y1, z1),
                new Vec3(x0, y1, z1)));
        faces.add(Face.of(
                slots.of(Side.WEST),
                x0 == 0 ? Side.WEST : null,
                new Vec3(x0, y0, z0),
                new Vec3(x0, y0, z1),
                new Vec3(x0, y1, z1),
                new Vec3(x0, y1, z0)));
        faces.add(Face.of(
                slots.of(Side.EAST),
                x1 == 1 ? Side.EAST : null,
                new Vec3(x1, y0, z0),
                new Vec3(x1, y1, z0),
                new Vec3(x1, y1, z1),
                new Vec3(x1, y0, z1)));
        return faces;
    }

    /**
     * The test cube of the framework (sprint 2): a full block with one skin slot per side, named after the side
     * when the block faces north ({@code down}, {@code up}, {@code north}, …).
     */
    public static Shape testCube() {
        return new Shape(boxFaces(Box.FULL, side -> side.name().toLowerCase(java.util.Locale.ROOT)), List.of(Box.FULL));
    }

    /** The slot of each side of a box. */
    @FunctionalInterface
    public interface SlotNames {
        String of(Side side);
    }
}
