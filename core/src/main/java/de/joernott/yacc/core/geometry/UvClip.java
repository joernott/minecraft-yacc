package de.joernott.yacc.core.geometry;

import java.util.ArrayList;
import java.util.List;

/**
 * Cuts textured faces along rectangles of their texture (sprint 40). The models of some mods with connected textures
 * draw a side of a block in several pieces, each with its own part of a texture: a face of a yacc block that shows
 * such a skin is cut along the borders of the pieces.
 */
public final class UvClip {
    private UvClip() {}

    private static final double EPSILON = 1e-7;

    /** A corner of a face: its position and its texture coordinates (0 to 1 within the texture). */
    public record Point(double x, double y, double z, double u, double v) {
        /** The point between this one and another, {@code t} of the way. */
        Point towards(Point other, double t) {
            return new Point(
                    x + (other.x - x) * t,
                    y + (other.y - y) * t,
                    z + (other.z - z) * t,
                    u + (other.u - u) * t,
                    v + (other.v - v) * t);
        }

        private double coordinate(boolean vertical) {
            return vertical ? v : u;
        }
    }

    /** The corners of a textured face. */
    public static List<Point> points(TexturedFace textured) {
        List<Vec3> positions = textured.face().positions();
        List<Point> points = new ArrayList<>();
        for (int i = 0; i < positions.size(); i++) {
            Vec3 p = positions.get(i);
            TexturedFace.Uv uv = textured.uvs().get(i);
            points.add(new Point(p.x(), p.y(), p.z(), uv.u(), uv.v()));
        }
        return points;
    }

    /**
     * The part of a convex polygon whose texture coordinates lie within a rectangle; empty if nothing of it does
     * (or only an edge).
     */
    public static List<Point> clip(List<Point> polygon, double u0, double v0, double u1, double v1) {
        List<Point> result = polygon;
        result = cut(result, false, u0, true);
        result = cut(result, false, u1, false);
        result = cut(result, true, v0, true);
        result = cut(result, true, v1, false);
        result = withoutRepeats(result);
        return result.size() < 3 || area(result) < EPSILON ? List.of() : result;
    }

    /** Keeps the part of the polygon on one side of a line of constant u or v (Sutherland-Hodgman). */
    private static List<Point> cut(List<Point> polygon, boolean vertical, double limit, boolean keepAbove) {
        List<Point> result = new ArrayList<>();
        for (int i = 0; i < polygon.size(); i++) {
            Point a = polygon.get(i);
            Point b = polygon.get((i + 1) % polygon.size());
            double da = keepAbove ? a.coordinate(vertical) - limit : limit - a.coordinate(vertical);
            double db = keepAbove ? b.coordinate(vertical) - limit : limit - b.coordinate(vertical);
            boolean aInside = da >= -EPSILON;
            boolean bInside = db >= -EPSILON;
            if (aInside) {
                result.add(a);
            }
            if (aInside != bInside) {
                result.add(a.towards(b, da / (da - db)));
            }
        }
        return result;
    }

    private static List<Point> withoutRepeats(List<Point> polygon) {
        List<Point> result = new ArrayList<>();
        for (Point p : polygon) {
            if (result.isEmpty() || distance(result.get(result.size() - 1), p) > EPSILON) {
                result.add(p);
            }
        }
        while (result.size() > 1 && distance(result.get(0), result.get(result.size() - 1)) <= EPSILON) {
            result.remove(result.size() - 1);
        }
        return result;
    }

    private static double distance(Point a, Point b) {
        return Math.abs(a.x - b.x) + Math.abs(a.y - b.y) + Math.abs(a.z - b.z);
    }

    /** The area of a polygon in the world. */
    public static double area(List<Point> polygon) {
        double x = 0;
        double y = 0;
        double z = 0;
        Point origin = polygon.get(0);
        for (int i = 1; i + 1 < polygon.size(); i++) {
            Point a = polygon.get(i);
            Point b = polygon.get(i + 1);
            double ax = a.x - origin.x;
            double ay = a.y - origin.y;
            double az = a.z - origin.z;
            double bx = b.x - origin.x;
            double by = b.y - origin.y;
            double bz = b.z - origin.z;
            x += ay * bz - az * by;
            y += az * bx - ax * bz;
            z += ax * by - ay * bx;
        }
        return Math.sqrt(x * x + y * y + z * z) / 2;
    }

    /**
     * A convex polygon as quads and triangles (three or four corners each), in the same winding: Minecraft draws
     * nothing else.
     */
    public static List<List<Point>> quads(List<Point> polygon) {
        List<List<Point>> result = new ArrayList<>();
        if (polygon.size() < 3) {
            return result;
        }
        for (int i = 1; i + 1 < polygon.size(); i += 2) {
            List<Point> part = new ArrayList<>();
            part.add(polygon.get(0));
            part.add(polygon.get(i));
            part.add(polygon.get(i + 1));
            if (i + 2 < polygon.size()) {
                part.add(polygon.get(i + 2));
            }
            if (area(part) >= EPSILON) {
                result.add(part);
            }
        }
        return result;
    }
}
