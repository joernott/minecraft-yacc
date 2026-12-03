package de.joernott.yacc.core.vane;

import de.joernott.yacc.core.geometry.Box;
import de.joernott.yacc.core.geometry.Face;
import de.joernott.yacc.core.geometry.Shape;
import de.joernott.yacc.core.geometry.Shapes;
import de.joernott.yacc.core.geometry.Side;
import de.joernott.yacc.core.geometry.Vec3;
import de.joernott.yacc.core.skin.SkinSlot;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * The shapes of the weather vanes (sprint 22): the rod of the lightning rod without its knob, standing on the block
 * below, with a figure at the top. The figures are pixel maps (1 pixel = 1/16 block), 1 pixel thick, standing upright
 * in the middle of the block; they turn in 16 directions like signs. The rod doesn't turn; only it has collision.
 */
public final class VaneShapes {
    public static final String ROD = "rod";
    public static final String FIGURE = "figure";

    /** The skins of weather vanes. */
    public static final List<SkinSlot> SLOTS = List.of(SkinSlot.normal(ROD), SkinSlot.normal(FIGURE));

    private static final double PIXEL = 1.0 / 16;
    private static final double ROD_FROM = 7.0 / 16;
    private static final double ROD_TO = 9.0 / 16;

    private VaneShapes() {}

    /** The figures on top of the rod: a cross, a crescent on a ball, an eight-pointed star and animals. */
    public enum Figure {
        CROSS(new String[] {
            "...##...", "...##...", "########", "########", "...##...", "...##...", "...##...", "...##...",
        }),
        CRESCENT(new String[] {
            "#......#", "#......#", "##....##", ".##..##.", "..####..", "...##...", "..####..", "..####..",
        }),
        STAR(new String[] {
            "....#....",
            ".#..#..#.",
            "..#.#.#..",
            "...###...",
            "#########",
            "...###...",
            "..#.#.#..",
            ".#..#..#.",
            "....#....",
        }),
        ROOSTER(new String[] {
            "........#...",
            ".......###..",
            "##.....####.",
            "###...###...",
            ".########...",
            "..######....",
            "...#..#.....",
            "...#..#.....",
        }),
        COW(new String[] {
            "..........#.",
            "#........###",
            "##########..",
            "##########..",
            "##########..",
            ".#.#....#.#.",
            ".#.#....#.#.",
            ".#.#....#.#.",
        }),
        PIG(new String[] {
            "............",
            "#...........",
            ".#########..",
            "###########.",
            ".###########",
            ".#########..",
            ".#.#...#.#..",
            ".#.#...#.#..",
        }),
        SHEEP(new String[] {
            "............",
            "..########..",
            ".##########.",
            ".###########",
            ".##########.",
            "..########..",
            "..#.#..#.#..",
            "..#.#..#.#..",
        }),
        HORSE(new String[] {
            ".........##.",
            "........###.",
            "........##..",
            "#########...",
            "##########..",
            ".#########..",
            ".#.#...#.#..",
            ".#.#...#.#..",
        }),
        WOLF(new String[] {
            "..........#.",
            ".........###",
            "#.......####",
            ".#########..",
            "..########..",
            "..########..",
            "..#.#..#.#..",
            "..#.#..#.#..",
        }),
        CAT(new String[] {
            "#...........",
            "#.........#.",
            "#........##.",
            ".#.......###",
            ".#########..",
            "..#######...",
            "..#.#..#.#..",
            "..#.#..#.#..",
        }),
        FOX(new String[] {
            "..........#.",
            ".........###",
            "##.......###",
            "###########.",
            ".#########..",
            "..#######...",
            "...#.#.#.#..",
            "...#.#.#.#..",
        }),
        RABBIT(new String[] {
            "........#.#.",
            "........#.#.",
            "........#.#.",
            ".......####.",
            "..#########.",
            ".##########.",
            ".#########..",
            "..##...##...",
        }),
        FISH(new String[] {
            "............",
            "#.....####..",
            "##..#######.",
            "############",
            "############",
            "##..#######.",
            "#.....####..",
            "............",
        });

        private final String[] pixels;

        Figure(String[] pixels) {
            this.pixels = pixels;
            for (String row : pixels) {
                if (row.length() != pixels[0].length()) {
                    throw new IllegalArgumentException(name() + ": rows of different length");
                }
            }
        }

        /** The name of the figure in IDs, e.g. {@code rooster}. */
        public String id() {
            return name().toLowerCase(Locale.ROOT);
        }

        /**
         * The top of the rod in pixels: it reaches into the lowest pixel of the figure above the middle of the rod, so
         * that the figure doesn't float (between the legs of the animals there is nothing to stand on).
         */
        int rodTop() {
            int left = (width() - 1) / 2;
            int right = width() / 2;
            for (int row = height() - 1; row >= 0; row--) {
                if (filled(left, row) || filled(right, row)) {
                    return 16 - row;
                }
            }
            return 16 - height();
        }

        int width() {
            return pixels[0].length();
        }

        int height() {
            return pixels.length;
        }

        boolean filled(int column, int row) {
            return row >= 0 && row < height() && column >= 0 && column < width() && pixels[row].charAt(column) == '#';
        }
    }

    /** The weather vane with a figure, turned by {@code rotation} sixteenths of a full turn clockwise. */
    public static Shape shape(Figure figure, int rotation) {
        Box rod = new Box(ROD_FROM, 0, ROD_FROM, ROD_TO, figure.rodTop() * PIXEL, ROD_TO);
        List<Face> faces = new ArrayList<>(Shapes.boxFaces(rod, side -> ROD));
        double angle = Math.toRadians(rotation * 22.5);
        for (Face face : figureFaces(figure)) {
            faces.add(turn(face, angle));
        }
        return new Shape(faces, List.of(rod), List.of());
    }

    /**
     * The faces of the figure facing south: front and back of each run of pixels in a row, and the edges where a
     * neighbouring pixel is empty. The figure ends at the top of the block and is centered on the rod.
     */
    static List<Face> figureFaces(Figure figure) {
        double x0 = 0.5 - figure.width() * PIXEL / 2;
        double top = 1;
        double z0 = 0.5 - PIXEL / 2;
        double z1 = 0.5 + PIXEL / 2;
        List<Face> faces = new ArrayList<>();
        for (int row = 0; row < figure.height(); row++) {
            double y1 = top - row * PIXEL;
            double y0 = y1 - PIXEL;
            int column = 0;
            while (column < figure.width()) {
                if (!figure.filled(column, row)) {
                    column++;
                    continue;
                }
                int start = column;
                while (column < figure.width() && figure.filled(column, row)) {
                    column++;
                }
                double xa = x0 + start * PIXEL;
                double xb = x0 + column * PIXEL;
                faces.add(Face.facing(
                        FIGURE, null, new Vec3(0, 0, 1), v(xa, y0, z1), v(xb, y0, z1), v(xb, y1, z1), v(xa, y1, z1)));
                faces.add(Face.facing(
                        FIGURE, null, new Vec3(0, 0, -1), v(xa, y0, z0), v(xb, y0, z0), v(xb, y1, z0), v(xa, y1, z0)));
                faces.add(Face.facing(
                        FIGURE, null, new Vec3(-1, 0, 0), v(xa, y0, z0), v(xa, y0, z1), v(xa, y1, z1), v(xa, y1, z0)));
                faces.add(Face.facing(
                        FIGURE, null, new Vec3(1, 0, 0), v(xb, y0, z0), v(xb, y0, z1), v(xb, y1, z1), v(xb, y1, z0)));
            }
            for (column = 0; column < figure.width(); column++) {
                if (!figure.filled(column, row)) {
                    continue;
                }
                double xa = x0 + column * PIXEL;
                double xb = xa + PIXEL;
                if (!figure.filled(column, row - 1)) {
                    faces.add(Face.facing(
                            FIGURE,
                            null,
                            new Vec3(0, 1, 0),
                            v(xa, y1, z0),
                            v(xb, y1, z0),
                            v(xb, y1, z1),
                            v(xa, y1, z1)));
                }
                if (!figure.filled(column, row + 1)) {
                    faces.add(Face.facing(
                            FIGURE,
                            null,
                            new Vec3(0, -1, 0),
                            v(xa, y0, z0),
                            v(xb, y0, z0),
                            v(xb, y0, z1),
                            v(xa, y0, z1)));
                }
            }
        }
        return faces;
    }

    /** A face turned clockwise (seen from above) around the middle of the block; its texture stays unturned. */
    static Face turn(Face face, double angle) {
        double cos = Math.cos(angle);
        double sin = Math.sin(angle);
        List<Face.Vertex> vertices = new ArrayList<>();
        for (Face.Vertex vertex : face.vertices()) {
            Vec3 p = vertex.position();
            double dx = p.x() - 0.5;
            double dz = p.z() - 0.5;
            // Clockwise seen from above: north (-z) turns to east (+x)
            Vec3 turned = new Vec3(0.5 + dx * cos - dz * sin, p.y(), 0.5 + dx * sin + dz * cos);
            vertices.add(new Face.Vertex(turned, vertex.texture()));
        }
        return new Face(vertices, face.slot(), null);
    }

    private static Vec3 v(double x, double y, double z) {
        return new Vec3(x, y, z);
    }

    /** The side the vane stands on. */
    public static Side base() {
        return Side.DOWN;
    }
}
