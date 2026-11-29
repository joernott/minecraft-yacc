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

    public Heightfield(List<Piece> pieces) {
        this.pieces = List.copyOf(pieces);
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
        List<List<double[]>> cells = new ArrayList<>();
        cells.add(List.of(new double[] {0, 0}, new double[] {1, 0}, new double[] {1, 1}, new double[] {0, 1}));
        for (int i = 0; i < planes.size(); i++) {
            for (int j = i + 1; j < planes.size(); j++) {
                double[] p = planes.get(i);
                double[] q = planes.get(j);
                double a = p[0] - q[0];
                double b = p[1] - q[1];
                double c = p[2] - q[2];
                if (Math.abs(b) < E && Math.abs(c) < E) {
                    continue;
                }
                List<List<double[]>> split = new ArrayList<>();
                for (List<double[]> cell : cells) {
                    for (int sign : new int[] {1, -1}) {
                        List<double[]> part = clip(cell, sign * a, sign * b, sign * c);
                        if (area(part) > 1e-9) {
                            split.add(part);
                        }
                    }
                }
                cells = split;
            }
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

    /** A flat piece over a cell, through the heights of the function at its corners. */
    private static Piece pieceOf(String slot, HeightFunction function, List<double[]> cell) {
        List<double[]> corners = new ArrayList<>();
        for (double[] p : cell) {
            double x = Math.round(p[0] * 1e9) / 1e9;
            double z = Math.round(p[1] * 1e9) / 1e9;
            if (corners.stream().noneMatch(q -> Math.abs(q[0] - x) < 1e-7 && Math.abs(q[2] - z) < 1e-7)) {
                corners.add(new double[] {x, function.height(x, z), z});
            }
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
        for (Piece piece : pieces) {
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
            faces.add(oriented(piece.slot, flatTop ? Side.UP : null, Side.UP.normal(), dedupe(top)));
            faces.add(oriented(bottomSlot, Side.DOWN, Side.DOWN.normal(), bottom));
        }
        for (Side side : List.of(Side.NORTH, Side.SOUTH, Side.WEST, Side.EAST)) {
            faces.addAll(sideFaces(side, sideSlot));
        }
        List<Box> boxes = Voxelizer.boxes((x, y, z) -> y <= height(x, z) + E, Voxelizer.STEPS);
        return new Shape(faces, boxes);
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
                if (h0 > E || h1 > E) {
                    List<Vec3> points = new ArrayList<>();
                    points.add(point(side, previous, 0));
                    points.add(point(side, t, 0));
                    if (h1 > E) {
                        points.add(point(side, t, h1));
                    }
                    if (h0 > E) {
                        points.add(point(side, previous, h0));
                    }
                    faces.add(oriented(slot, side, side.normal(), points));
                }
            }
            previous = t;
        }
        return faces;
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
