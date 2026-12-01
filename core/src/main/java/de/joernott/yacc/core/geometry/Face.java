package de.joernott.yacc.core.geometry;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * A flat face of a block shape: a convex polygon with 3 or 4 corners, given counter-clockwise when seen from
 * outside the block.
 *
 * @param vertices the corners
 * @param slot the ID of the skin slot whose texture the face shows
 * @param cull the side of the block on which the face lies, or {@code null} if it lies inside the block. A face
 *     on a side is hidden when the neighbour on that side covers it.
 */
public record Face(List<Vertex> vertices, String slot, Side cull) {
    public Face {
        vertices = List.copyOf(vertices);
        Objects.requireNonNull(slot);
        if (vertices.size() < 3 || vertices.size() > 4) {
            throw new IllegalArgumentException("A face has 3 or 4 corners, not " + vertices.size());
        }
        if (normalOf(vertices).length() < 1e-9) {
            throw new IllegalArgumentException("The corners of a face don't span a plane: " + vertices);
        }
    }

    /** Suffix of the slot of edge faces: the edges of shingles and ridges (see {@link #edge}). */
    public static final String EDGE = ":edge";

    /**
     * The slot of an edge face of a slot: it shows the skin of the slot, but always its side texture and a bit
     * darker, so that the edges of shingles and ridges stand out.
     */
    public static String edge(String slot) {
        return isEdge(slot) ? slot : slot + EDGE;
    }

    /** True for the slot of an edge face. */
    public static boolean isEdge(String slot) {
        return slot.contains(EDGE);
    }

    /**
     * Suffix of the slot of faces that are lit evenly, without ambient occlusion (task 9.16): the ridge tiles, which
     * reach beyond their block. Minecraft's smooth lighting extrapolates the light of such faces and gets wrong, dark
     * or coloured results.
     */
    public static final String FLAT = ":flat";

    /** The slot of a face of a slot that is lit evenly (see {@link #FLAT}). */
    public static String flat(String slot) {
        return isFlat(slot) ? slot : skinSlot(slot) + FLAT + (isEdge(slot) ? EDGE : "");
    }

    /** True for the slot of a face that is lit evenly. */
    public static boolean isFlat(String slot) {
        return slot.contains(FLAT);
    }

    /** The skin slot whose skin a face shows: the slot without the suffixes. */
    public static String skinSlot(String slot) {
        int colon = slot.indexOf(':');
        return colon < 0 ? slot : slot.substring(0, colon);
    }

    /** A face whose corners are given as positions. The face lies on side {@code cull} or inside the block. */
    public static Face of(String slot, Side cull, Vec3... corners) {
        List<Vertex> vertices = new ArrayList<>();
        for (Vec3 corner : corners) {
            vertices.add(new Vertex(corner));
        }
        return new Face(vertices, slot, cull);
    }

    /**
     * A face whose corners are put in the order that makes its normal point into the direction of {@code
     * expected} (more or less), so that it is visible from there.
     */
    public static Face facing(String slot, Side cull, Vec3 expected, Vec3... corners) {
        Face face = of(slot, cull, corners);
        if (face.normal().dot(expected) >= 0) {
            return face;
        }
        Vec3[] reversed = new Vec3[corners.length];
        for (int i = 0; i < corners.length; i++) {
            reversed[i] = corners[corners.length - 1 - i];
        }
        return of(slot, cull, reversed);
    }

    /** The unit normal, pointing out of the block. */
    public Vec3 normal() {
        return normalOf(vertices);
    }

    /** The side along which the face is textured (see {@link Side#projection}). */
    public Side projection() {
        return Side.projection(normal());
    }

    /** The positions of the corners. */
    public List<Vec3> positions() {
        return vertices.stream().map(Vertex::position).toList();
    }

    /** The points the corners take their texture from (usually their positions). */
    public List<Vec3> texturePositions() {
        return vertices.stream().map(Vertex::texture).toList();
    }

    /** The side along which the face is textured: the projection of its texture points. */
    public Side textureProjection() {
        List<Vertex> points =
                vertices.stream().map(v -> new Vertex(v.texture())).toList();
        return Side.projection(normalOf(points));
    }

    /** The face with texture points computed from the positions of its corners. */
    public Face withTexture(java.util.function.UnaryOperator<Vec3> texture) {
        return new Face(
                vertices.stream()
                        .map(v -> new Vertex(v.position(), texture.apply(v.position())))
                        .toList(),
                slot,
                cull);
    }

    /** The face after a quarter turn clockwise seen from above. */
    public Face rotateY() {
        return new Face(
                vertices.stream()
                        .map(v -> new Vertex(v.position().rotateY(), v.texture().rotateY()))
                        .toList(),
                slot,
                cull == null ? null : cull.rotateY());
    }

    /** The face mirrored at the plane y = 0.5. The corners are reversed, so that they stay counter-clockwise. */
    public Face mirrorY() {
        List<Vertex> mirrored = new ArrayList<>();
        for (int i = vertices.size() - 1; i >= 0; i--) {
            Vertex vertex = vertices.get(i);
            mirrored.add(
                    new Vertex(vertex.position().mirrorY(), vertex.texture().mirrorY()));
        }
        return new Face(mirrored, slot, cull == null ? null : cull.mirrorY());
    }

    /** The shortest distance from a point to the face (to the polygon, not just its plane). */
    public double distanceTo(Vec3 point) {
        Vec3 normal = normal();
        List<Vec3> corners = positions();
        double planeDistance = point.subtract(corners.get(0)).dot(normal);
        Vec3 onPlane = point.subtract(normal.scale(planeDistance));
        if (contains(onPlane, corners, normal)) {
            return Math.abs(planeDistance);
        }
        double best = Double.MAX_VALUE;
        for (int i = 0; i < corners.size(); i++) {
            best = Math.min(best, distanceToSegment(point, corners.get(i), corners.get((i + 1) % corners.size())));
        }
        return best;
    }

    private static boolean contains(Vec3 point, List<Vec3> corners, Vec3 normal) {
        for (int i = 0; i < corners.size(); i++) {
            Vec3 a = corners.get(i);
            Vec3 b = corners.get((i + 1) % corners.size());
            if (b.subtract(a).cross(point.subtract(a)).dot(normal) < -1e-9) {
                return false;
            }
        }
        return true;
    }

    private static double distanceToSegment(Vec3 point, Vec3 a, Vec3 b) {
        Vec3 ab = b.subtract(a);
        double t = Math.max(0, Math.min(1, point.subtract(a).dot(ab) / ab.dot(ab)));
        return point.subtract(a.add(ab.scale(t))).length();
    }

    private static Vec3 normalOf(List<Vertex> vertices) {
        // Newell's method: robust for polygons whose corners are not exactly in one plane
        double x = 0;
        double y = 0;
        double z = 0;
        for (int i = 0; i < vertices.size(); i++) {
            Vec3 a = vertices.get(i).position();
            Vec3 b = vertices.get((i + 1) % vertices.size()).position();
            x += (a.y() - b.y()) * (a.z() + b.z());
            y += (a.z() - b.z()) * (a.x() + b.x());
            z += (a.x() - b.x()) * (a.y() + b.y());
        }
        return new Vec3(x, y, z).normalize();
    }

    /** A corner of a face. */
    /**
     * A corner of a face.
     *
     * @param position where the corner is
     * @param texture where the corner takes its texture from: usually its position, but the blocks of an open door
     *     keep the texture of their closed position (task 13.11)
     */
    public record Vertex(Vec3 position, Vec3 texture) {
        public Vertex {
            Objects.requireNonNull(position);
            if (texture == null) {
                texture = position;
            }
        }

        public Vertex(Vec3 position) {
            this(position, position);
        }
    }
}
