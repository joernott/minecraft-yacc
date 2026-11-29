package de.joernott.yacc.core.roof;

import de.joernott.yacc.core.geometry.Face;
import de.joernott.yacc.core.geometry.Vec3;
import java.util.ArrayList;
import java.util.List;

/**
 * Ridge tiles of shingled roofs (task 9.15): half cylinders lying on the crease where two slopes meet, covering the
 * edges of the shingles. A ridge consists of parts like the shingles: each part is a little wider at its lower end,
 * where it overlaps the part below, and the first part reaches a little beyond the start of the crease, so that it
 * also overlaps the ridge of the block below. The ridges are drawn only; the collision is that of the shingles.
 */
public final class RidgeTiles {
    /** Radius of the ridge tiles. */
    public static final double RADIUS = 3.0 / 16;

    /** How much wider a part is at its lower end, where it overlaps the part below. */
    public static final double FLARE = 1.0 / 16;

    /** How far a part reaches below its start along the ridge. */
    public static final double OVERLAP = 2.0 / 16;

    /** The angles of the corners of the half cylinder, from one side over the top to the other side. */
    private static final double[] ANGLES = {0, Math.PI / 4, Math.PI / 2, 3 * Math.PI / 4, Math.PI};

    private RidgeTiles() {}

    /**
     * The faces of a ridge from {@code from} (its lower or starting end) to {@code to}, on the crease of two slopes.
     *
     * @param planes the two slopes as {@code {a, b, c}} with y = a + b·x + c·z; the lower edges of the ridge rest on
     *     them
     * @param parts the number of tiles
     */
    public static List<Face> ridge(Vec3 from, Vec3 to, List<double[]> planes, int parts, String slot) {
        List<Face> faces = new ArrayList<>();
        Vec3 axis = to.subtract(from);
        double length = axis.length();
        if (length < 1e-6) {
            return faces;
        }
        Vec3 d = axis.scale(1 / length);
        Vec3 up = new Vec3(0, 1, 0);
        Vec3 n = up.subtract(d.scale(up.dot(d))).normalize();
        if (n.length() < 1e-9) {
            n = new Vec3(1, 0, 0);
        }
        Vec3 across = d.cross(n).normalize();
        for (int k = 0; k < parts; k++) {
            double start = length * k / parts - (k == 0 ? OVERLAP : OVERLAP / 2);
            double end = length * (k + 1) / parts;
            Vec3 lowEnd = from.add(d.scale(start));
            Vec3 highEnd = from.add(d.scale(end));
            List<Vec3> low = section(lowEnd, n, across, RADIUS + FLARE, planes);
            List<Vec3> high = section(highEnd, n, across, RADIUS, planes);
            for (int i = 0; i + 1 < low.size(); i++) {
                Vec3 middle = low.get(i).add(low.get(i + 1)).scale(0.5).subtract(lowEnd);
                faces.add(Face.facing(slot, null, middle, low.get(i), low.get(i + 1), high.get(i + 1), high.get(i)));
            }
            // The ends: the lower one is the visible edge of the tile
            faces.addAll(cap(low, d.scale(-1), Face.edge(slot)));
            faces.addAll(cap(high, d, Face.edge(slot)));
        }
        return faces;
    }

    /**
     * The cross section of a tile around a point of the crease: the half cylinder, and below its two sides the points
     * where it rests on the slopes.
     */
    private static List<Vec3> section(Vec3 center, Vec3 n, Vec3 across, double radius, List<double[]> planes) {
        List<Vec3> arc = new ArrayList<>();
        for (double angle : ANGLES) {
            arc.add(center.add(across.scale(radius * Math.cos(angle))).add(n.scale(radius * Math.sin(angle))));
        }
        List<Vec3> section = new ArrayList<>();
        section.add(onSlope(arc.get(0), n, planes));
        section.addAll(arc);
        section.add(onSlope(arc.get(arc.size() - 1), n, planes));
        return section;
    }

    /** The point below {@code p} (against n) on the lower of the slopes there. */
    private static Vec3 onSlope(Vec3 p, Vec3 n, List<double[]> planes) {
        double[] plane = planes.get(0);
        for (double[] candidate : planes) {
            if (height(candidate, p) < height(plane, p)) {
                plane = candidate;
            }
        }
        double denominator = n.y() - plane[1] * n.x() - plane[2] * n.z();
        if (Math.abs(denominator) < 1e-9) {
            return p;
        }
        double t = (p.y() - height(plane, p)) / denominator;
        return t <= 0 ? p : p.subtract(n.scale(t));
    }

    private static double height(double[] plane, Vec3 p) {
        return plane[0] + plane[1] * p.x() + plane[2] * p.z();
    }

    /** An end of a tile, split into convex parts of at most four corners. */
    private static List<Face> cap(List<Vec3> section, Vec3 facing, String slot) {
        List<Face> faces = new ArrayList<>();
        for (int i = 1; i + 1 < section.size(); i += 2) {
            List<Vec3> part = new ArrayList<>();
            part.add(section.get(0));
            part.add(section.get(i));
            part.add(section.get(i + 1));
            if (i + 2 < section.size()) {
                part.add(section.get(i + 2));
            }
            Vec3 normal = part.get(1).subtract(part.get(0)).cross(part.get(2).subtract(part.get(0)));
            if (normal.length() > 1e-9) {
                faces.add(Face.facing(slot, null, facing, part.toArray(Vec3[]::new)));
            }
        }
        return faces;
    }
}
