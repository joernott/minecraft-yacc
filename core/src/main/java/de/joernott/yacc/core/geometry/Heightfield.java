package de.joernott.yacc.core.geometry;

import java.util.ArrayList;
import java.util.List;
import java.util.TreeSet;

/**
 * A solid whose top is a surface above the floor of the block, made of flat pieces: the shape of all roof blocks.
 * From the pieces, it builds the top faces (one per piece), the bottom faces and the faces on the four sides, and
 * the stepped boxes for collision.
 *
 * <p>The pieces cover the unit square in x and z without overlapping. Each piece is a convex polygon in x/z with a
 * plane {@code y = a + b·x + c·z}. A piece with height 0 everywhere is empty (no block there).
 */
public final class Heightfield {
    private static final double E = 1e-9;

    private final List<Piece> pieces;
    /** The surface without shingles, or null; the sides above it belong to the shingles. */
    private final HeightFunction plain;

    public Heightfield(List<Piece> pieces) {
        this(pieces, null);
    }

    private Heightfield(List<Piece> pieces, HeightFunction plain) {
        this.pieces = List.copyOf(pieces);
        this.plain = plain;
    }

    /**
     * The same surface, with the surface without shingles: where the sides of the block reach above it, they show
     * the edges of the shingles in the slot of the slope instead of the slot of the sides.
     */
    public Heightfield withPlain(HeightFunction plain) {
        return new Heightfield(pieces, plain);
    }

    public static Heightfield of(Piece... pieces) {
        return new Heightfield(List.of(pieces));
    }

    /** A surface given as a function of the floor: y = height(x, z). */
    @FunctionalInterface
    public interface HeightFunction {
        double height(double x, double z);
    }

    /**
     * A surface whose height is, at every point, one of the given planes {@code {a, b, c}} (y = a + b·x + c·z),
     * e.g. a minimum or maximum of them. The floor is cut along every line where two planes are equal; within each
     * cell the order of the planes is fixed, so the surface is flat there.
     */
    public static Heightfield arrangement(String slot, HeightFunction function, List<double[]> planes) {
        return cut(slot, function, equalities(planes));
    }

    /** The lines {@code {a, b, c}} (a + b·x + c·z = 0) on which two of the planes are equal. */
    public static List<double[]> equalities(List<double[]> planes) {
        List<double[]> lines = new ArrayList<>();
        for (int i = 0; i < planes.size(); i++) {
            for (int j = i + 1; j < planes.size(); j++) {
                double[] p = planes.get(i);
                double[] q = planes.get(j);
                lines.add(new double[] {p[0] - q[0], p[1] - q[1], p[2] - q[2]});
            }
        }
        return lines;
    }

    /**
     * A surface that is flat between the given lines {@code {a, b, c}} (a + b·x + c·z = 0). The surface may jump on
     * the lines (shingles); each cell takes the height of the function inside it.
     */
    public static Heightfield cut(String slot, HeightFunction function, List<double[]> lines) {
        List<List<double[]>> cells = new ArrayList<>();
        cells.add(List.of(new double[] {0, 0}, new double[] {1, 0}, new double[] {1, 1}, new double[] {0, 1}));
        java.util.Set<String> seen = new java.util.HashSet<>();
        for (double[] line : lines) {
            double a = line[0];
            double b = line[1];
            double c = line[2];
            double norm = Math.hypot(b, c);
            if (norm < E) {
                continue;
            }
            // The same line given twice (or scaled) cuts only once
            double sign = Math.abs(b) > E ? Math.signum(b) : Math.signum(c);
            String key = Math.round(a / norm * sign * 1e7) + "," + Math.round(b / norm * sign * 1e7) + ","
                    + Math.round(c / norm * sign * 1e7);
            if (!seen.add(key)) {
                continue;
            }
            List<List<double[]>> split = new ArrayList<>();
            for (List<double[]> cell : cells) {
                for (int s : new int[] {1, -1}) {
                    List<double[]> part = clip(cell, s * a, s * b, s * c);
                    if (area(part) > 1e-9) {
                        split.add(part);
                    }
                }
            }
            cells = split;
        }
        List<Piece> pieces = new ArrayList<>();
        for (List<double[]> cell : cells) {
            pieces.add(pieceOf(slot, function, cell));
        }
        return new Heightfield(pieces);
    }

    /** The part of a convex polygon where a + b·x + c·z >= 0. */
    private static List<double[]> clip(List<double[]> polygon, double a, double b, double c) {
        List<double[]> result = new ArrayList<>();
        for (int i = 0; i < polygon.size(); i++) {
            double[] p = polygon.get(i);
            double[] q = polygon.get((i + 1) % polygon.size());
            double vp = a + b * p[0] + c * p[1];
            double vq = a + b * q[0] + c * q[1];
            if (vp >= -E) {
                result.add(p);
            }
            if ((vp > E && vq < -E) || (vp < -E && vq > E)) {
                double t = vp / (vp - vq);
                result.add(new double[] {p[0] + t * (q[0] - p[0]), p[1] + t * (q[1] - p[1])});
            }
        }
        return result;
    }

    private static double area(List<double[]> polygon) {
        double sum = 0;
        for (int i = 0; i < polygon.size(); i++) {
            double[] p = polygon.get(i);
            double[] q = polygon.get((i + 1) % polygon.size());
            sum += p[0] * q[1] - q[0] * p[1];
        }
        return Math.abs(sum) / 2;
    }

    /**
     * A flat piece over a cell. The plane is measured slightly inside the cell, because the surface may jump on its
     * border; the corners get the heights of that plane.
     */
    private static Piece pieceOf(String slot, HeightFunction function, List<double[]> cell) {
        List<double[]> flat = new ArrayList<>();
        for (double[] p : cell) {
            double x = Math.round(p[0] * 1e9) / 1e9;
            double z = Math.round(p[1] * 1e9) / 1e9;
            if (flat.stream().noneMatch(q -> Math.abs(q[0] - x) < 1e-7 && Math.abs(q[1] - z) < 1e-7)) {
                flat.add(new double[] {x, z});
            }
        }
        double cx = flat.stream().mapToDouble(p -> p[0]).average().orElse(0.5);
        double cz = flat.stream().mapToDouble(p -> p[1]).average().orElse(0.5);
        double[][] inside = new double[flat.size()][];
        for (int i = 0; i < flat.size(); i++) {
            double x = flat.get(i)[0] + (cx - flat.get(i)[0]) * 1e-3;
            double z = flat.get(i)[1] + (cz - flat.get(i)[1]) * 1e-3;
            inside[i] = new double[] {x, function.height(x, z), z};
        }
        double[] plane = planeOf(inside);
        List<double[]> corners = new ArrayList<>();
        for (double[] p : flat) {
            corners.add(new double[] {p[0], plane[0] + plane[1] * p[0] + plane[2] * p[1], p[1]});
        }
        // Start with the three corners that span the largest triangle, so that they define the plane well
        int best = 0;
        double bestArea = -1;
        for (int i = 0; i < corners.size(); i++) {
            double[] p = corners.get(i);
            double[] q = corners.get((i + 1) % corners.size());
            double[] r = corners.get((i + 2) % corners.size());
            double triangle = Math.abs((q[0] - p[0]) * (r[2] - p[2]) - (r[0] - p[0]) * (q[2] - p[2]));
            if (triangle > bestArea) {
                bestArea = triangle;
                best = i;
            }
        }
        double[][] ordered = new double[corners.size()][];
        for (int i = 0; i < corners.size(); i++) {
            ordered[i] = corners.get((best + i) % corners.size());
        }
        return Piece.through(slot, ordered);
    }

    /** The plane {a, b, c} through the three points that span the largest triangle. */
    private static double[] planeOf(double[][] points) {
        double best = -1;
        double[] plane = {points[0][1], 0, 0};
        for (int i = 0; i < points.length; i++) {
            for (int j = i + 1; j < points.length; j++) {
                for (int k = j + 1; k < points.length; k++) {
                    double[] p = points[i];
                    double[] q = points[j];
                    double[] r = points[k];
                    double det = (q[0] - p[0]) * (r[2] - p[2]) - (r[0] - p[0]) * (q[2] - p[2]);
                    if (Math.abs(det) > best) {
                        best = Math.abs(det);
                        double b = ((q[1] - p[1]) * (r[2] - p[2]) - (r[1] - p[1]) * (q[2] - p[2])) / det;
                        double c = ((q[0] - p[0]) * (r[1] - p[1]) - (r[0] - p[0]) * (q[1] - p[1])) / det;
                        plane = new double[] {p[1] - b * p[0] - c * p[2], b, c};
                    }
                }
            }
        }
        return plane;
    }

    /** The center, the corners and the middles of the sides of the floor. */
    private static final double[][] RING = {{0, 0}, {0.5, 0}, {1, 0}, {1, 0.5}, {1, 1}, {0.5, 1}, {0, 1}, {0, 0.5}};

    /**
     * A surface made of the 8 triangles between the center, the corners and the middles of the sides of the floor.
     * The function must be flat within each of them, i.e. its creases lie on the diagonals and the middle lines of
     * the floor. This holds for all roof shapes: they are minima and maxima of the distances to the sides, scaled and
     * clamped at half and full heights.
     */
    public static Heightfield fan(String slot, HeightFunction function) {
        List<Piece> pieces = new ArrayList<>();
        for (int i = 0; i < RING.length; i++) {
            double[] a = RING[i];
            double[] b = RING[(i + 1) % RING.length];
            pieces.add(Piece.through(
                    slot,
                    new double[] {0.5, function.height(0.5, 0.5), 0.5},
                    new double[] {a[0], function.height(a[0], a[1]), a[1]},
                    new double[] {b[0], function.height(b[0], b[1]), b[1]}));
        }
        return new Heightfield(pieces);
    }

    /** The height of the surface at a point of the floor. */
    public double height(double x, double z) {
        for (Piece piece : pieces) {
            if (piece.contains(x, z)) {
                return piece.height(x, z);
            }
        }
        return 0;
    }

    /**
     * The shape of the solid.
     *
     * @param bottomSlot slot of the faces on the floor
     * @param sideSlot slot of the faces on the four sides
     */
    public Shape shape(String bottomSlot, String sideSlot) {
        List<Face> faces = new ArrayList<>();
        // Neighbouring pieces in the same plane become one face, so that the lighting has no seams between them
        for (Piece piece : merged(pieces)) {
            if (piece.isEmpty()) {
                continue;
            }
            List<Vec3> top = new ArrayList<>();
            List<Vec3> bottom = new ArrayList<>();
            for (double[] corner : piece.corners()) {
                top.add(new Vec3(corner[0], piece.height(corner[0], corner[1]), corner[1]));
                bottom.add(new Vec3(corner[0], 0, corner[1]));
            }
            boolean flatTop = Math.abs(piece.b) < E && Math.abs(piece.c) < E && Math.abs(piece.a - 1) < E;
            for (List<Vec3> part : convexParts(dedupe(top))) {
                faces.add(oriented(piece.slot, flatTop ? Side.UP : null, Side.UP.normal(), part));
            }
            for (List<Vec3> part : convexParts(dedupe(bottom))) {
                faces.add(oriented(bottomSlot, Side.DOWN, Side.DOWN.normal(), part));
            }
        }
        faces.addAll(stepFaces());
        for (Side side : List.of(Side.NORTH, Side.SOUTH, Side.WEST, Side.EAST)) {
            faces.addAll(sideFaces(side, sideSlot));
        }
        Shape solid = solid();
        return new Shape(faces, solid.boxes(), solid.occlusion());
    }

    /**
     * The shape of the solid without its faces (task 36.2): the hit boxes of half blocks and the occlusion in steps
     * of 1/8 block. Minecraft needs them for every block state when it starts; the faces only when a block is drawn
     * or clicked.
     */
    public Shape solid() {
        return new Shape(List.of(), Voxelizer.hitBoxes(this::height), Voxelizer.occlusion(this::height));
    }

    /**
     * The vertical faces where two neighbouring pieces have different heights along their common edge (the edges of
     * shingles and of raised hips). They face the lower piece and show the slot of the higher one.
     */
    private List<Face> stepFaces() {
        List<Face> faces = new ArrayList<>();
        for (int i = 0; i < pieces.size(); i++) {
            Piece first = pieces.get(i);
            for (int j = i + 1; j < pieces.size(); j++) {
                Piece second = pieces.get(j);
                for (double[][] edge : edges(first)) {
                    for (double[][] other : edges(second)) {
                        double[][] common = overlap(edge, other);
                        if (common != null) {
                            addStep(faces, first, second, common[0], common[1]);
                        }
                    }
                }
            }
        }
        return faces;
    }

    private static List<double[][]> edges(Piece piece) {
        List<double[][]> edges = new ArrayList<>();
        List<double[]> corners = piece.corners();
        for (int i = 0; i < corners.size(); i++) {
            edges.add(new double[][] {corners.get(i), corners.get((i + 1) % corners.size())});
        }
        return edges;
    }

    /** The common part of two edges on the same line, or null. */
    private static double[][] overlap(double[][] edge, double[][] other) {
        double[] p = edge[0];
        double[] q = edge[1];
        double dx = q[0] - p[0];
        double dz = q[1] - p[1];
        double length = Math.hypot(dx, dz);
        if (length < E) {
            return null;
        }
        for (double[] point : other) {
            // Both ends of the other edge must lie on the line of this edge
            if (Math.abs(dx * (point[1] - p[1]) - dz * (point[0] - p[0])) / length > 1e-7) {
                return null;
            }
        }
        double t0 = ((other[0][0] - p[0]) * dx + (other[0][1] - p[1]) * dz) / (length * length);
        double t1 = ((other[1][0] - p[0]) * dx + (other[1][1] - p[1]) * dz) / (length * length);
        double from = Math.max(0, Math.min(t0, t1));
        double to = Math.min(1, Math.max(t0, t1));
        if (to - from < 1e-7) {
            return null;
        }
        return new double[][] {{p[0] + from * dx, p[1] + from * dz}, {p[0] + to * dx, p[1] + to * dz}};
    }

    private static double zeroIfTiny(double value) {
        return Math.abs(value) < 1e-7 ? 0 : value;
    }

    private static void addStep(List<Face> faces, Piece first, Piece second, double[] p, double[] q) {
        double d0 = zeroIfTiny(first.height(p[0], p[1]) - second.height(p[0], p[1]));
        double d1 = zeroIfTiny(first.height(q[0], q[1]) - second.height(q[0], q[1]));
        if (Math.abs(d0) < 1e-7 && Math.abs(d1) < 1e-7) {
            return;
        }
        if (d0 * d1 < 0) {
            // The heights cross: one triangle on each side of the crossing
            double t = d0 / (d0 - d1);
            double[] m = {p[0] + t * (q[0] - p[0]), p[1] + t * (q[1] - p[1])};
            addStep(faces, first, second, p, m);
            addStep(faces, first, second, m, q);
            return;
        }
        Piece high = d0 + d1 > 0 ? first : second;
        Piece low = high == first ? second : first;
        List<Vec3> points = new ArrayList<>();
        points.add(new Vec3(p[0], low.height(p[0], p[1]), p[1]));
        points.add(new Vec3(q[0], low.height(q[0], q[1]), q[1]));
        if (Math.abs(high.height(q[0], q[1]) - low.height(q[0], q[1])) > 1e-7) {
            points.add(new Vec3(q[0], high.height(q[0], q[1]), q[1]));
        }
        if (Math.abs(high.height(p[0], p[1]) - low.height(p[0], p[1])) > 1e-7) {
            points.add(new Vec3(p[0], high.height(p[0], p[1]), p[1]));
        }
        if (points.size() < 3) {
            return;
        }
        double[] middle = low.center();
        Vec3 towardsLow = new Vec3(middle[0] - (p[0] + q[0]) / 2, 0, middle[1] - (p[1] + q[1]) / 2);
        faces.add(oriented(Face.edge(high.slot()), null, towardsLow, points));
    }

    /** The faces on one side of the block: vertical strips between the corners of the profile of the surface. */
    private List<Face> sideFaces(Side side, String slot) {
        TreeSet<Double> breaks = new TreeSet<>(List.of(0.0, 1.0));
        for (Piece piece : pieces) {
            for (double[] corner : piece.corners()) {
                if (onSide(side, corner[0], corner[1])) {
                    breaks.add(round(along(side, corner[0], corner[1])));
                }
            }
        }
        List<Face> faces = new ArrayList<>();
        Double previous = null;
        for (double t : breaks) {
            if (previous != null) {
                double h0 = heightOnSide(side, previous, t);
                double h1 = heightOnSide(side, t, previous);
                // Up to the surface without shingles the side shows the side slot, above it the edge of a shingle
                double p0 = plain == null ? h0 : Math.min(h0, plainOnSide(side, previous));
                double p1 = plain == null ? h1 : Math.min(h1, plainOnSide(side, t));
                addStrip(faces, side, slot, previous, t, 0, 0, p0, p1);
                addStrip(faces, side, Face.edge(pieces.get(0).slot()), previous, t, p0, p1, h0, h1);
            }
            previous = t;
        }
        return faces;
    }

    /** A vertical strip of a side between the heights {@code low} and {@code high} at the positions t0 and t1. */
    private static void addStrip(
            List<Face> faces,
            Side side,
            String slot,
            double t0,
            double t1,
            double low0,
            double low1,
            double high0,
            double high1) {
        if (high0 - low0 < 1e-7 && high1 - low1 < 1e-7) {
            return;
        }
        List<Vec3> points = new ArrayList<>();
        points.add(point(side, t0, low0));
        points.add(point(side, t1, low1));
        if (high1 - low1 > 1e-7) {
            points.add(point(side, t1, high1));
        }
        if (high0 - low0 > 1e-7) {
            points.add(point(side, t0, high0));
        }
        if (points.size() >= 3) {
            faces.add(oriented(slot, side, side.normal(), points));
        }
    }

    private double plainOnSide(Side side, double t) {
        Vec3 p = point(side, t, 0);
        return Math.max(0, plain.height(p.x(), p.z()));
    }

    /**
     * Pieces in the same plane with the same slot that share a whole edge, joined as long as the result stays convex.
     */
    private static List<Piece> merged(List<Piece> pieces) {
        List<Piece> result = new ArrayList<>(pieces);
        boolean changed = true;
        while (changed) {
            changed = false;
            search:
            for (int i = 0; i < result.size(); i++) {
                for (int j = i + 1; j < result.size(); j++) {
                    Piece joined = join(result.get(i), result.get(j));
                    if (joined != null) {
                        result.set(i, joined);
                        result.remove(j);
                        changed = true;
                        break search;
                    }
                }
            }
        }
        return result;
    }

    private static Piece join(Piece first, Piece second) {
        if (!first.slot.equals(second.slot)
                || Math.abs(first.a - second.a) > 1e-7
                || Math.abs(first.b - second.b) > 1e-7
                || Math.abs(first.c - second.c) > 1e-7) {
            return null;
        }
        List<double[]> a = first.corners;
        List<double[]> b = second.corners;
        for (int i = 0; i < a.size(); i++) {
            double[] a0 = a.get(i);
            double[] a1 = a.get((i + 1) % a.size());
            for (int k = 0; k < b.size(); k++) {
                double[] b0 = b.get(k);
                double[] b1 = b.get((k + 1) % b.size());
                if (same(a0, b1) && same(a1, b0)) {
                    // Walk around a up to the common edge, then around b, then back on a
                    List<double[]> union = new ArrayList<>();
                    for (int n = 0; n <= i; n++) {
                        union.add(a.get(n));
                    }
                    for (int n = 2; n < b.size(); n++) {
                        union.add(b.get((k + n) % b.size()));
                    }
                    for (int n = i + 1; n < a.size(); n++) {
                        union.add(a.get(n));
                    }
                    List<double[]> convex = withoutStraightCorners(union);
                    return convex == null ? null : new Piece(convex, first.a, first.b, first.c, first.slot);
                }
            }
        }
        return null;
    }

    private static boolean same(double[] p, double[] q) {
        return Math.abs(p[0] - q[0]) < 1e-7 && Math.abs(p[1] - q[1]) < 1e-7;
    }

    /** The polygon without corners on straight edges, or null if it is not convex. */
    private static List<double[]> withoutStraightCorners(List<double[]> polygon) {
        List<double[]> result = new ArrayList<>();
        int sign = 0;
        for (int i = 0; i < polygon.size(); i++) {
            double[] p = polygon.get((i + polygon.size() - 1) % polygon.size());
            double[] q = polygon.get(i);
            double[] r = polygon.get((i + 1) % polygon.size());
            double cross = (q[0] - p[0]) * (r[1] - q[1]) - (q[1] - p[1]) * (r[0] - q[0]);
            if (Math.abs(cross) < 1e-12) {
                continue;
            }
            int s = cross > 0 ? 1 : -1;
            if (sign != 0 && s != sign) {
                return null;
            }
            sign = s;
            result.add(q);
        }
        return result.size() >= 3 ? result : null;
    }

    /**
     * The height at position t of a side, of the piece that lies next to t in the direction of {@code towards}: at a
     * corner of the profile, the two neighbouring strips may need different heights.
     */
    private double heightOnSide(Side side, double t, double towards) {
        Vec3 exact = point(side, t, 0);
        Vec3 probe =
                point(side, t + (towards - t) * 1e-4, 0).subtract(side.normal().scale(1e-4));
        for (Piece piece : pieces) {
            if (piece.contains(probe.x(), probe.z())) {
                return round(piece.height(exact.x(), exact.z()));
            }
        }
        return 0;
    }

    private static boolean onSide(Side side, double x, double z) {
        return switch (side) {
            case NORTH -> Math.abs(z) < E;
            case SOUTH -> Math.abs(z - 1) < E;
            case WEST -> Math.abs(x) < E;
            case EAST -> Math.abs(x - 1) < E;
            default -> false;
        };
    }

    /** Position along a side: x on north and south, z on west and east. */
    private static double along(Side side, double x, double z) {
        return side == Side.NORTH || side == Side.SOUTH ? x : z;
    }

    private static Vec3 point(Side side, double t, double y) {
        return switch (side) {
            case NORTH -> new Vec3(t, y, 0);
            case SOUTH -> new Vec3(t, y, 1);
            case WEST -> new Vec3(0, y, t);
            case EAST -> new Vec3(1, y, t);
            default -> throw new IllegalArgumentException(side.name());
        };
    }

    private static double round(double value) {
        return Math.round(value * 1e9) / 1e9;
    }

    /** A convex polygon split into parts of at most 4 corners (a fan from its first corner). */
    private static List<List<Vec3>> convexParts(List<Vec3> corners) {
        // Corners in the middle of a straight edge (where a cut ended on a neighbour) are left out
        List<Vec3> polygon = new ArrayList<>();
        for (int i = 0; i < corners.size(); i++) {
            Vec3 previous = corners.get((i + corners.size() - 1) % corners.size());
            Vec3 next = corners.get((i + 1) % corners.size());
            Vec3 corner = corners.get(i);
            if (corner.subtract(previous).cross(next.subtract(corner)).length() > 1e-9) {
                polygon.add(corner);
            }
        }
        if (polygon.size() < 3) {
            return List.of();
        }
        if (polygon.size() <= 4) {
            return List.of(polygon);
        }
        List<List<Vec3>> parts = new ArrayList<>();
        for (int i = 1; i + 1 < polygon.size(); i += 2) {
            List<Vec3> part = new ArrayList<>();
            part.add(polygon.get(0));
            part.add(polygon.get(i));
            part.add(polygon.get(i + 1));
            if (i + 2 < polygon.size()) {
                part.add(polygon.get(i + 2));
            }
            parts.add(part);
        }
        return parts;
    }

    /** Removes corners that repeat the previous one (a piece ending in a point at the floor). */
    private static List<Vec3> dedupe(List<Vec3> points) {
        List<Vec3> result = new ArrayList<>();
        for (Vec3 p : points) {
            if (result.isEmpty() || !result.get(result.size() - 1).near(p)) {
                result.add(p);
            }
        }
        if (result.size() > 1 && result.get(0).near(result.get(result.size() - 1))) {
            result.remove(result.size() - 1);
        }
        return result;
    }

    /** A face with its corners in the order that makes its normal point roughly in the expected direction. */
    static Face oriented(String slot, Side cull, Vec3 expected, List<Vec3> points) {
        return Face.facing(slot, cull, expected, points.toArray(Vec3[]::new));
    }

    /**
     * A flat piece of the surface.
     *
     * @param corners the corners in x/z, as {@code {x, z}} pairs, in order around the polygon
     * @param a height at x = z = 0
     * @param b change of the height per x
     * @param c change of the height per z
     * @param slot slot of the top face
     */
    public record Piece(List<double[]> corners, double a, double b, double c, String slot) {
        public Piece {
            corners = List.copyOf(corners);
        }

        /** A piece through three points of its plane, given as its corners {@code {x, y, z}}. */
        public static Piece through(String slot, double[]... corners) {
            if (corners.length < 3) {
                throw new IllegalArgumentException("A piece needs at least 3 corners");
            }
            double[] p = corners[0];
            double[] q = corners[1];
            double[] r = corners[2];
            // Solve y = a + b·x + c·z for three points
            double det = (q[0] - p[0]) * (r[2] - p[2]) - (r[0] - p[0]) * (q[2] - p[2]);
            if (Math.abs(det) < E) {
                throw new IllegalArgumentException("The first three corners of a piece are on a line");
            }
            double b = ((q[1] - p[1]) * (r[2] - p[2]) - (r[1] - p[1]) * (q[2] - p[2])) / det;
            double c = ((q[0] - p[0]) * (r[1] - p[1]) - (r[0] - p[0]) * (q[1] - p[1])) / det;
            double a = p[1] - b * p[0] - c * p[2];
            List<double[]> xz = new ArrayList<>();
            for (double[] corner : corners) {
                xz.add(new double[] {corner[0], corner[2]});
                double expected = a + b * corner[0] + c * corner[2];
                if (Math.abs(expected - corner[1]) > 1e-6) {
                    throw new IllegalArgumentException("The corners of a piece are not on one plane");
                }
            }
            return new Piece(xz, a, b, c, slot);
        }

        public double height(double x, double z) {
            return Math.max(0, a + b * x + c * z);
        }

        /** The average of the corners. */
        public double[] center() {
            double x = corners.stream().mapToDouble(c -> c[0]).average().orElse(0.5);
            double z = corners.stream().mapToDouble(c -> c[1]).average().orElse(0.5);
            return new double[] {x, z};
        }

        public boolean isEmpty() {
            return corners.stream().allMatch(corner -> height(corner[0], corner[1]) < E);
        }

        /** True if the point is inside the polygon or on its border. */
        public boolean contains(double x, double z) {
            int sign = 0;
            for (int i = 0; i < corners.size(); i++) {
                double[] p = corners.get(i);
                double[] q = corners.get((i + 1) % corners.size());
                double cross = (q[0] - p[0]) * (z - p[1]) - (q[1] - p[1]) * (x - p[0]);
                if (Math.abs(cross) < 1e-12) {
                    continue;
                }
                int s = cross > 0 ? 1 : -1;
                if (sign != 0 && s != sign) {
                    return false;
                }
                sign = s;
            }
            return true;
        }
    }
}
