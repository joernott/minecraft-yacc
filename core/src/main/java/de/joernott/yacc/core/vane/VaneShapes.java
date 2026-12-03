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
 * The shapes of the weather vanes (sprint 22, task 23.3): a pole of 2 × 2 pixels through the whole block, and a
 * figure 1 pixel thick across the middle of the block, up to the full width of the block. The animals are the side
 * views of Minecraft's animals (computed by the development tool {@code Silhouettes}), the pole goes through them.
 * Weather vanes face one of the four sides; only the pole has collision. The pole without a figure is its own block,
 * so that vanes can stand on poles several blocks high.
 */
public final class VaneShapes {
    public static final String ROD = "rod";
    public static final String FIGURE = "figure";

    /** The skins of weather vanes. */
    public static final List<SkinSlot> SLOTS = List.of(SkinSlot.normal(ROD), SkinSlot.normal(FIGURE));

    /** The skin of the pole. */
    public static final List<SkinSlot> POLE_SLOTS = List.of(SkinSlot.normal(ROD));

    private static final double PIXEL = 1.0 / 16;
    private static final double POLE_FROM = 7.0 / 16;
    private static final double POLE_TO = 9.0 / 16;

    private VaneShapes() {}

    /** The figures on the pole: a cross, a crescent, an eight-pointed star and animals. */
    public enum Figure {
        /** A cross: a beam of 2 × 2 pixels crossing the pole (no pixel map). */
        CROSS(null),
        /** A crescent opening at 45° upwards, computed from two circles. */
        CRESCENT(crescent()),
        STAR(new String[] {
            ".......#.......",
            ".......#.......",
            "..#....#....#..",
            "...#...#...#...",
            "....#..#..#....",
            ".....#.#.#.....",
            "......###......",
            "###############",
            "......###......",
            ".....#.#.#.....",
            "....#..#..#....",
            "...#...#...#...",
            "..#....#....#..",
            ".......#.......",
            ".......#.......",
        }),
        ROOSTER(new String[] {
            "........###..",
            "........###..",
            "........#####",
            "........#####",
            "############.",
            "############.",
            "#########....",
            "########.....",
            "########.....",
            "########.....",
            "########.....",
            "...###.......",
            "...###.......",
            "...###.......",
            "...###.......",
            "...###.......",
        }),
        COW(new String[] {
            ".............#.",
            "............###",
            "###############",
            "###############",
            "###############",
            "###############",
            "###########....",
            "###########....",
            "####.....##....",
            ".##......##....",
            ".##......##....",
            ".##......##....",
            ".##......##....",
            ".##......##....",
            ".##......##....",
            ".##......##....",
        }),
        PIG(new String[] {
            "..........#####.",
            ".##############.",
            ".##############.",
            ".###############",
            ".###############",
            ".##########.....",
            ".##########.....",
            "###.....###.....",
            "###.....###.....",
            "###.....###.....",
            "###.....###.....",
        }),
        SHEEP(new String[] {
            "...........#####",
            "...........#####",
            "..........######",
            ".###############",
            ".###########....",
            ".###########....",
            ".###########....",
            "###.....###.....",
            "###.....###.....",
            "###.....###.....",
            "###.....###.....",
            "###.....###.....",
            "###.....###.....",
            "###.....###.....",
            "###.....###.....",
        }),
        HORSE(new String[] {
            ".............#..",
            "............###.",
            "...........#####",
            "...........####.",
            "..........#####.",
            ".........#####..",
            "...###########..",
            "..###########...",
            "..###########...",
            ".############...",
            ".#.##.......##..",
            "##.##.......##..",
            "...##.......##..",
            "...##.......##..",
            "...##.......##..",
        }),
        WOLF(new String[] {
            "................",
            "........######..",
            "..############..",
            "..##############",
            ".###############",
            "##.##.....##....",
            "....#.....#.....",
            "....#.....#.....",
            "....#.....#.....",
            "....#.....#.....",
        }),
        CAT(new String[] {
            ".............#..",
            "...#############",
            "..##############",
            ".#..########....",
            "#...##....##....",
            "....#.....#.....",
            "....#.....#.....",
            "................",
            "................",
        }),
        FOX(new String[] {
            "...##...........",
            "##############..",
            "##############..",
            ".....###########",
            "......#.........",
            "......#.........",
        }),
        RABBIT(new String[] {
            "..........#....",
            "..........#....",
            "..........#....",
            "..........#....",
            "..........#....",
            "..........####.",
            ".........######",
            "......########.",
            "...########....",
            ".##########....",
            ".##########....",
            "###########....",
            "#######..##....",
            ".#####....#....",
            "..#.......##...",
            "..#######.##...",
        }),
        FISH(new String[] {
            ".......######...",
            "################",
            "################",
            "################",
            "###############.",
            "...........##...",
        });

        private final String[] pixels;

        Figure(String[] pixels) {
            this.pixels = pixels;
            if (pixels != null) {
                for (String row : pixels) {
                    if (row.length() != pixels[0].length() || row.length() > 16) {
                        throw new IllegalArgumentException(name() + ": rows of different length or too long");
                    }
                }
            }
        }

        /** The name of the figure in IDs, e.g. {@code rooster}. */
        public String id() {
            return name().toLowerCase(Locale.ROOT);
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

    /**
     * The crescent: the pixels inside a circle of 15 pixels and outside a circle of 13 pixels moved by 3 pixels
     * towards the upper right, so that it opens at 45° and is 4 pixels thick at its back.
     */
    private static String[] crescent() {
        String[] rows = new String[16];
        double offset = 3 / Math.sqrt(2);
        for (int row = 0; row < 16; row++) {
            StringBuilder line = new StringBuilder();
            for (int column = 0; column < 16; column++) {
                double x = column + 0.5 - 8;
                double y = 8 - (row + 0.5);
                boolean outer = x * x + y * y <= 7.5 * 7.5;
                double ix = x - offset;
                double iy = y - offset;
                boolean inner = ix * ix + iy * iy <= 6.5 * 6.5;
                line.append(outer && !inner ? '#' : '.');
            }
            rows[row] = line.toString();
        }
        return rows;
    }

    /** The pole of a weather vane, through the whole block. */
    public static Box pole() {
        return new Box(POLE_FROM, 0, POLE_FROM, POLE_TO, 1, POLE_TO);
    }

    /** The pole without a figure (its own block, for vanes several blocks high). */
    public static Shape pole(Side facing) {
        Box pole = pole();
        return new Shape(Shapes.boxFaces(pole, side -> ROD), List.of(pole), List.of());
    }

    /**
     * The weather vane with a figure facing {@code facing} (a horizontal side): the heads of the animals point there,
     * and the figure stands across the block along that direction.
     */
    public static Shape shape(Figure figure, Side facing) {
        Box pole = pole();
        List<Face> faces = new ArrayList<>(Shapes.boxFaces(pole, side -> ROD));
        if (figure == Figure.CROSS) {
            faces.addAll(Shapes.boxFaces(
                    new Box(3 * PIXEL, 10 * PIXEL, POLE_FROM, 13 * PIXEL, 12 * PIXEL, POLE_TO), side -> FIGURE));
        } else {
            faces.addAll(figureFaces(figure));
        }
        // Defined facing east (the heads to +x), turned in quarter turns
        Shape shape = new Shape(faces, List.of(pole), List.of());
        int turns = Math.floorMod(facing.quarterTurnsFromNorth() - Side.EAST.quarterTurnsFromNorth(), 4);
        for (int i = 0; i < turns; i++) {
            shape = shape.rotateY();
        }
        return shape;
    }

    /**
     * The faces of a figure facing east, in the middle of the block: front and back of each run of pixels in a row,
     * and the edges where a neighbouring pixel is empty.
     */
    static List<Face> figureFaces(Figure figure) {
        double x0 = (16 - figure.width()) / 2 * PIXEL;
        double top = 1 - (16 - figure.height()) / 2 * PIXEL;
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
                        FIGURE,
                        sideAt(xa),
                        new Vec3(-1, 0, 0),
                        v(xa, y0, z0),
                        v(xa, y0, z1),
                        v(xa, y1, z1),
                        v(xa, y1, z0)));
                faces.add(Face.facing(
                        FIGURE,
                        sideAt(xb),
                        new Vec3(1, 0, 0),
                        v(xb, y0, z0),
                        v(xb, y0, z1),
                        v(xb, y1, z1),
                        v(xb, y1, z0)));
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
                            y1 >= 1 ? Side.UP : null,
                            new Vec3(0, 1, 0),
                            v(xa, y1, z0),
                            v(xb, y1, z0),
                            v(xb, y1, z1),
                            v(xa, y1, z1)));
                }
                if (!figure.filled(column, row + 1)) {
                    faces.add(Face.facing(
                            FIGURE,
                            y0 <= 0 ? Side.DOWN : null,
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

    /** The side a face at {@code x} lies on: the west or east side of the block for figures of full width. */
    private static Side sideAt(double x) {
        return x <= 0 ? Side.WEST : x >= 1 ? Side.EAST : null;
    }

    private static Vec3 v(double x, double y, double z) {
        return new Vec3(x, y, z);
    }
}
