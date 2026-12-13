package de.joernott.yacc.core.roof;

import de.joernott.yacc.core.geometry.Face;
import de.joernott.yacc.core.geometry.Vec3;
import java.util.ArrayList;
import java.util.List;

/**
 * Ridge tiles of shingled roofs (task 9.15): half cylinders lying on the crease where two slopes meet, covering the
 * edges of the shingles. A ridge consists of parts like the shingles: each part is a little wider at its lower end,
 * where it overlaps the part below. The first part starts at the block boundary, wider than the end of the ridge of
 * the block below, so that it looks like it overlaps it without leaving the block (task 9.16). The ridges are drawn
 * only, and evenly lit ({@link Face#flat}); the collision is that of the shingles.
 */
public final class RidgeTiles {
    /** Radius of the ridge tiles. */
    public static final double RADIUS = 3.0 / 16;

    /** How much wider a part is at its lower end, where it overlaps the part below. */
    public static final double FLARE = 1.0 / 16;

    /** How far a part reaches below its start along the ridge, over the part below. */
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
     * @param lift how much higher than the planes the lower end of each tile lies: the shingles of a row start this
     *     much above the slope and run out at its upper end
     */
    public static List<Face> ridge(Vec3 from, Vec3 to, List<double[]> planes, int parts, double lift, String slot) {
        slot = Face.flat(slot);
        List<Face> faces = new ArrayList<>();
        List<double[]> lifted = new ArrayList<>();
        for (double[] plane : planes) {
            lifted.add(new double[] {plane[0] + lift, plane[1], plane[2]});
        }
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
            double start = k == 0 ? 0 : length * k / parts - OVERLAP / 2;
            double end = length * (k + 1) / parts;
            // On the lifted crease, at the same place along the ridge: lifting straight up would move the start of
            // a tile on a steep ridge forward, away from the tile below (task 9.17)
            // The first tile of a block starts on the bare slope like the last tile of the block below ends, so that
            // its wider end covers that one without a gap at the block boundary (task 23.3)
            Vec3 lowEnd = k == 0 ? from : from.add(d.scale(start)).add(n.scale(lift * n.y()));
            Vec3 highEnd = from.add(d.scale(end));
            List<Vec3> low = section(lowEnd, n, across, RADIUS + FLARE, k == 0 ? planes : lifted);
            List<Vec3> high = section(highEnd, n, across, RADIUS, planes);
            for (int i = 0; i + 1 < low.size(); i++) {
                Vec3 middle = low.get(i).add(low.get(i + 1)).scale(0.5).subtract(lowEnd);
                faces.add(Face.facing(slot, null, middle, low.get(i), low.get(i + 1), high.get(i + 1), high.get(i)));
            }
            // The ends: the lower one is the visible edge of the tile
            faces.addAll(cap(low, lowEnd, d.scale(-1), Face.edge(slot)));
            faces.addAll(cap(high, highEnd, d, Face.edge(slot)));
        }
        return faces;
    }

    /**
     * One half of a ridge tile along an edge of the block (task 34.1): the ridge where two roofs meet back to back.
     * Each of the two blocks draws the half on its side of the edge, a quarter cylinder resting on its own slope.
     *
     * @param plane the slope of this block as {@code {a, b, c}} with y = a + b·x + c·z
     * @param inside a direction from the edge into the block
     */
    public static List<Face> half(Vec3 from, Vec3 to, double[] plane, Vec3 inside, String slot) {
        slot = Face.flat(slot);
        List<Face> faces = new ArrayList<>();
        Vec3 axis = to.subtract(from);
        double length = axis.length();
        if (length < 1e-6) {
            return faces;
        }
        Vec3 d = axis.scale(1 / length);
        Vec3 n = new Vec3(0, 1, 0);
        Vec3 across = d.cross(n).normalize();
        boolean positive = across.dot(inside) > 0;
        List<double[]> planes = List.of(plane);
        List<Vec3> low = halfSection(from, n, across, RADIUS + FLARE, planes, positive);
        List<Vec3> high = halfSection(to, n, across, RADIUS, planes, positive);
        for (int i = 0; i + 1 < low.size(); i++) {
            Vec3 middle = low.get(i).add(low.get(i + 1)).scale(0.5).subtract(from);
            faces.add(Face.facing(slot, null, middle, low.get(i), low.get(i + 1), high.get(i + 1), high.get(i)));
        }
        faces.addAll(cap(low, from, d.scale(-1), Face.edge(slot)));
        faces.addAll(cap(high, to, d, Face.edge(slot)));
        return faces;
    }

    /** The half of {@link #section} on one side of the crease: from the slope up to the top of the tile. */
    private static List<Vec3> halfSection(
            Vec3 center, Vec3 n, Vec3 across, double radius, List<double[]> planes, boolean positive) {
        List<Vec3> section = new ArrayList<>();
        int middle = ANGLES.length / 2;
        for (int i = 0; i <= middle; i++) {
            double angle = ANGLES[positive ? i : ANGLES.length - 1 - i];
            Vec3 point = center.add(across.scale(radius * Math.cos(angle))).add(n.scale(radius * Math.sin(angle)));
            if (i == 0) {
                section.add(onSlope(point, n, planes));
            }
            section.add(point);
        }
        return section;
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

    /**
     * An end of a tile: triangles from the point on the crease to the edge of the cross section. Its lower edge
     * follows the slopes, so it never reaches below the shingles (where it would flicker with the side of the block,
     * task 9.16).
     */
    private static List<Face> cap(List<Vec3> section, Vec3 crease, Vec3 facing, String slot) {
        List<Face> faces = new ArrayList<>();
        for (int i = 0; i + 1 < section.size(); i++) {
            Vec3 a = section.get(i);
            Vec3 b = section.get(i + 1);
            Vec3 normal = a.subtract(crease).cross(b.subtract(crease));
            if (normal.length() > 1e-9) {
                faces.add(Face.facing(slot, null, facing, crease, a, b));
            }
        }
        return faces;
    }
}
