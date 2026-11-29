package de.joernott.yacc.core.geometry;

/** A point or vector in block coordinates: a block spans 0 to 1 on every axis. */
public record Vec3(double x, double y, double z) {
    public static final Vec3 ZERO = new Vec3(0, 0, 0);
    private static final double EPSILON = 1e-9;

    public Vec3 add(Vec3 other) {
        return new Vec3(x + other.x, y + other.y, z + other.z);
    }

    public Vec3 subtract(Vec3 other) {
        return new Vec3(x - other.x, y - other.y, z - other.z);
    }

    public Vec3 scale(double factor) {
        return new Vec3(x * factor, y * factor, z * factor);
    }

    public double dot(Vec3 other) {
        return x * other.x + y * other.y + z * other.z;
    }

    public Vec3 cross(Vec3 other) {
        return new Vec3(y * other.z - z * other.y, z * other.x - x * other.z, x * other.y - y * other.x);
    }

    public double length() {
        return Math.sqrt(dot(this));
    }

    /** The vector with length 1, or {@link #ZERO} for the zero vector. */
    public Vec3 normalize() {
        double length = length();
        return length < EPSILON ? ZERO : scale(1 / length);
    }

    /** Rotates the point a quarter turn clockwise (seen from above) around the vertical axis x = z = 0.5. */
    public Vec3 rotateY() {
        return new Vec3(1 - z, y, x);
    }

    /** Mirrors the point at the plane y = 0.5. */
    public Vec3 mirrorY() {
        return new Vec3(x, 1 - y, z);
    }

    /** True if both points are the same within a small tolerance. */
    public boolean near(Vec3 other) {
        return subtract(other).length() < 1e-6;
    }
}
