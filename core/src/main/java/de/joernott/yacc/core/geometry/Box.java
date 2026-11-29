package de.joernott.yacc.core.geometry;

/** An axis-aligned box in block coordinates, used for collision and outline shapes. */
public record Box(double minX, double minY, double minZ, double maxX, double maxY, double maxZ) {
    public static final Box FULL = new Box(0, 0, 0, 1, 1, 1);

    public Box {
        if (minX >= maxX || minY >= maxY || minZ >= maxZ) {
            throw new IllegalArgumentException("Empty box");
        }
    }

    /** The box after a quarter turn clockwise seen from above (see {@link Vec3#rotateY()}). */
    public Box rotateY() {
        return new Box(1 - maxZ, minY, minX, 1 - minZ, maxY, maxX);
    }

    /** The box mirrored at the plane y = 0.5. */
    public Box mirrorY() {
        return new Box(minX, 1 - maxY, minZ, maxX, 1 - minY, maxZ);
    }

    public double volume() {
        return (maxX - minX) * (maxY - minY) * (maxZ - minZ);
    }

    /** True if the point is inside the box or on its surface. */
    public boolean contains(Vec3 p) {
        return p.x() >= minX && p.x() <= maxX && p.y() >= minY && p.y() <= maxY && p.z() >= minZ && p.z() <= maxZ;
    }
}
