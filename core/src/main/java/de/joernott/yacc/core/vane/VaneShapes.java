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
        }),
        /** A big filled circle (task 30.2). */
        CIRCLE(disc()),
        /** A pentagram: the outline of a five-pointed star drawn with five lines (task 30.2). */
        PENTAGRAM(outline(pentagram())),
        /** The star of David: the outlines of two triangles (task 30.2). */
        STAR_OF_DAVID(outline(starOfDavid())),
        /** The head of a creeper, with holes for its eyes and mouth (task 30.2). */
        CREEPER(creeper());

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

    /** The size of the map of the circle: like the eight-pointed star. */
    private static final int SYMBOL = 15;

    /** The size of the maps of the pentagram and the star of David: the whole block, symmetric (task 31.1). */
    private static final int OUTLINE = 16;

    /** The circle: the pixels within 7.5 pixels of the middle of the map. */
    private static String[] disc() {
        String[] rows = new String[SYMBOL];
        double middle = SYMBOL / 2.0;
        for (int row = 0; row < SYMBOL; row++) {
            StringBuilder line = new StringBuilder();
            for (int column = 0; column < SYMBOL; column++) {
                double x = column + 0.5 - middle;
                double y = middle - (row + 0.5);
                line.append(x * x + y * y <= middle * middle ? '#' : '.');
            }
            rows[row] = line.toString();
        }
        return rows;
    }

    /** A point on the circle around the middle of the map, at an angle in degrees from the right, counter-clockwise. */
    private static double[] corner(double degrees) {
        double radius = OUTLINE / 2.0 - 0.6;
        double angle = Math.toRadians(degrees);
        return new double[] {radius * Math.cos(angle), radius * Math.sin(angle)};
    }

    /** The five lines of the pentagram, pointing up: each corner joined to the second next. */
    private static List<double[][]> pentagram() {
        List<double[][]> lines = new ArrayList<>();
        for (int k = 0; k < 5; k++) {
            lines.add(new double[][] {corner(90 + 72 * k), corner(90 + 72 * (k + 2))});
        }
        return lines;
    }

    /** The six lines of the star of David: a triangle pointing up and one pointing down. */
    private static List<double[][]> starOfDavid() {
        List<double[][]> lines = new ArrayList<>();
        for (int start : new int[] {90, 270}) {
            for (int k = 0; k < 3; k++) {
                lines.add(new double[][] {corner(start + 120 * k), corner(start + 120 * (k + 1))});
            }
        }
        return lines;
    }

    /** The pixels near the lines (x right, y up, from the middle of the map): outlines two pixels thick (31.1). */
    private static String[] outline(List<double[][]> lines) {
        String[] rows = new String[OUTLINE];
        double middle = OUTLINE / 2.0;
        for (int row = 0; row < OUTLINE; row++) {
            StringBuilder line = new StringBuilder();
            for (int column = 0; column < OUTLINE; column++) {
                double x = column + 0.5 - middle;
                double y = middle - (row + 0.5);
                boolean near = false;
                for (double[][] segment : lines) {
                    near |= distance(x, y, segment[0], segment[1]) <= 0.85;
                }
                line.append(near ? '#' : '.');
            }
            rows[row] = line.toString();
        }
        return rows;
    }

    private static double distance(double x, double y, double[] a, double[] b) {
        double dx = b[0] - a[0];
        double dy = b[1] - a[1];
        double t = Math.max(0, Math.min(1, ((x - a[0]) * dx + (y - a[1]) * dy) / (dx * dx + dy * dy)));
        double px = a[0] + t * dx - x;
        double py = a[1] + t * dy - y;
        return Math.sqrt(px * px + py * py);
    }

    /** The face of a creeper (8 × 8 pixels, scaled to the block): holes for the eyes and the mouth. */
    private static String[] creeper() {
        String[] face = {
            "########", "########", "#..##..#", "#..##..#", "###..###", "##....##", "##....##", "##.##.##",
        };
        // The bottom row is filled: a line of one pixel that joins the face to the rod (task 31.2)
        String[] rows = new String[16];
        for (int row = 0; row < 16; row++) {
            StringBuilder line = new StringBuilder();
            for (char c : face[row / 2].toCharArray()) {
                line.append(c).append(c);
            }
            rows[row] = row == 15 ? "#".repeat(16) : line.toString();
        }
        return rows;
    }

    /**
     * The height where the rod of a vane ends (task 30.1): coming up from the bottom of the block, at the top of the
     * first part of the figure it reaches, so that it doesn't stick out of the crescent or an animal. The cross is
     * the rod crossed by a beam: its rod goes through the block.
     */
    public static double rodTop(Figure figure) {
        if (figure == Figure.CROSS) {
            return 1;
        }
        int x0 = (16 - figure.width()) / 2;
        int topPixel = 16 - (16 - figure.height()) / 2;
        boolean inside = false;
        for (int row = figure.height() - 1; row >= 0; row--) {
            boolean filled = false;
            for (int pixel = (int) Math.round(POLE_FROM * 16); pixel < Math.round(POLE_TO * 16); pixel++) {
                filled |= figure.filled(pixel - x0, row);
            }
            if (filled) {
                inside = true;
            } else if (inside) {
                return (topPixel - row - 1) * PIXEL;
            }
        }
        return inside ? topPixel * PIXEL : 1;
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
        Box pole = new Box(POLE_FROM, 0, POLE_FROM, POLE_TO, rodTop(figure), POLE_TO);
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
     * The boxes that can be clicked (task 31.3): the rod and every row of pixels of the figure, facing
     * {@code facing}. Only the rod has collision ({@link #shape}).
     */
    public static List<Box> clickBoxes(Figure figure, Side facing) {
        List<Box> boxes = new ArrayList<>();
        boxes.add(new Box(POLE_FROM, 0, POLE_FROM, POLE_TO, rodTop(figure), POLE_TO));
        double z0 = 0.5 - PIXEL / 2;
        double z1 = 0.5 + PIXEL / 2;
        if (figure == Figure.CROSS) {
            boxes.add(new Box(3 * PIXEL, 10 * PIXEL, POLE_FROM, 13 * PIXEL, 12 * PIXEL, POLE_TO));
        } else {
            double x0 = (16 - figure.width()) / 2 * PIXEL;
            double top = 1 - (16 - figure.height()) / 2 * PIXEL;
            for (int row = 0; row < figure.height(); row++) {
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
                    double y1 = top - row * PIXEL;
                    boxes.add(new Box(x0 + start * PIXEL, y1 - PIXEL, z0, x0 + column * PIXEL, y1, z1));
                }
            }
        }
        int turns = Math.floorMod(facing.quarterTurnsFromNorth() - Side.EAST.quarterTurnsFromNorth(), 4);
        List<Box> turned = new ArrayList<>();
        for (Box box : boxes) {
            for (int i = 0; i < turns; i++) {
                box = box.rotateY();
            }
            turned.add(box);
        }
        return turned;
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
