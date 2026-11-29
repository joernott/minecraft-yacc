package de.joernott.yacc.core.geometry;

import java.util.ArrayList;
import java.util.List;

/**
 * A face with texture coordinates, ready to be turned into a quad by the mod.
 *
 * @param face the face
 * @param uvs the texture coordinates of the corners, from 0 to 1 within the texture (u to the right, v down)
 * @param textureSide the side of the skin block whose texture the face shows
 */
public record TexturedFace(Face face, List<Uv> uvs, Side textureSide) {
    public TexturedFace {
        uvs = List.copyOf(uvs);
    }

    /**
     * Textures a face like Minecraft textures the faces of block models: the corners are projected along the
     * {@link Face#projection() projection side}, so that the textures of neighbouring faces line up.
     *
     * @param rotation quarter turns of the texture, clockwise
     * @param alternate true to show the alternate texture of the skin block: the top texture on a vertical
     *     face, a side texture on a horizontal face (e.g. the end grain or the bark of a log)
     */
    public static TexturedFace of(Face face, int rotation, boolean alternate) {
        Side projection = face.projection();
        List<Uv> uvs = new ArrayList<>();
        for (Vec3 p : face.positions()) {
            uvs.add(project(p, projection).rotate(rotation));
        }
        return new TexturedFace(face, uvs, textureSide(projection, alternate));
    }

    /** The side of the skin block whose texture a face with this projection shows. */
    public static Side textureSide(Side projection, boolean alternate) {
        if (!alternate) {
            return projection;
        }
        return projection.isHorizontal() ? Side.UP : Side.NORTH;
    }

    /** The texture coordinates of a point on a face projected along {@code side}, as in Minecraft's models. */
    static Uv project(Vec3 p, Side side) {
        return switch (side) {
            case DOWN -> new Uv(p.x(), 1 - p.z());
            case UP -> new Uv(p.x(), p.z());
            case NORTH -> new Uv(1 - p.x(), 1 - p.y());
            case SOUTH -> new Uv(p.x(), 1 - p.y());
            case WEST -> new Uv(p.z(), 1 - p.y());
            case EAST -> new Uv(1 - p.z(), 1 - p.y());
        };
    }

    /** Texture coordinates. */
    public record Uv(double u, double v) {
        public Uv {
            u = clamp(u);
            v = clamp(v);
        }

        /** The coordinates after {@code quarterTurns} quarter turns of the texture clockwise around its center. */
        public Uv rotate(int quarterTurns) {
            Uv uv = this;
            for (int i = 0; i < Math.floorMod(quarterTurns, 4); i++) {
                uv = new Uv(1 - uv.v, uv.u);
            }
            return uv;
        }

        private static double clamp(double value) {
            double rounded = Math.round(value * 1e9) / 1e9;
            return Math.max(0, Math.min(1, rounded));
        }
    }
}
