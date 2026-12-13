package de.joernott.yacc.core.geometry;

import java.util.ArrayList;
import java.util.List;

/**
 * Approximates a solid with boxes on a grid, e.g. a slope with steps of 1/8 block. Minecraft's collision
 * shapes consist of boxes, so slopes can only be approximated.
 */
public final class Voxelizer {
    /** The resolution of the occlusion (light and hidden faces): steps of 1/8 block. */
    public static final int STEPS = 8;

    /**
     * The resolution of the hit boxes (collision and outline, sprint 36): cells of half a block, as stairs and slabs
     * have them. Minecraft computes the shape of every side and the sturdiness of every block state from them, so
     * few boxes make the many states of the roofs cheap.
     */
    public static final int HIT_STEPS = 2;

    /** A cell of a hit box is solid if the solid fills at least this part of it. */
    public static final double MIN_FILL = 0.2;

    /** The height of a solid that stands on the floor of the block, at a point of the floor. */
    @FunctionalInterface
    public interface Height {
        double at(double x, double z);
    }

    /**
     * The hit boxes of a solid that fills the block from the floor up to {@code height}: the cells of half a block
     * that it fills to at least {@link #MIN_FILL}. This gives the stair for the 45° roof, a slab and a full block for
     * the halves of the wide roof, and a full block and a vertical slab for the halves of the steep roof.
     */
    public static List<Box> hitBoxes(Height height) {
        int steps = HIT_STEPS;
        // Sample points per cell and axis
        int samples = 8;
        double[][] heights = new double[steps * samples][steps * samples];
        for (int x = 0; x < steps * samples; x++) {
            for (int z = 0; z < steps * samples; z++) {
                heights[x][z] = height.at((x + 0.5) / (steps * samples), (z + 0.5) / (steps * samples));
            }
        }
        boolean[][][] cells = new boolean[steps][steps][steps];
        for (int x = 0; x < steps; x++) {
            for (int y = 0; y < steps; y++) {
                for (int z = 0; z < steps; z++) {
                    double filled = 0;
                    for (int i = 0; i < samples; i++) {
                        for (int j = 0; j < samples; j++) {
                            double h = heights[x * samples + i][z * samples + j];
                            filled += Math.max(0, Math.min(1, h * steps - y));
                        }
                    }
                    cells[x][y][z] = filled / (samples * samples) >= MIN_FILL - 1e-9;
                }
            }
        }
        return boxes(cells);
    }

    /**
     * The occlusion of a solid that fills the block from the floor up to {@code height}, in steps of 1/8 block: a
     * cell counts as soon as the solid reaches into it in the middle of its column, so the shape is never smaller
     * than the solid there and closed for light where the roof is.
     */
    public static List<Box> occlusion(Height height) {
        int steps = STEPS;
        boolean[][][] cells = new boolean[steps][steps][steps];
        for (int x = 0; x < steps; x++) {
            for (int z = 0; z < steps; z++) {
                double h = height.at((x + 0.5) / steps, (z + 0.5) / steps);
                for (int y = 0; y < steps; y++) {
                    cells[x][y][z] = h > (double) y / steps + 1e-9;
                }
            }
        }
        return boxes(cells);
    }

    private Voxelizer() {}

    /** A solid: decides whether a point of the block belongs to it. */
    @FunctionalInterface
    public interface Solid {
        boolean contains(double x, double y, double z);
    }

    /**
     * The boxes of a solid on a grid with {@code steps} cells per axis. A cell belongs to the solid if its center
     * does. The cells are merged into few boxes: first along x, then along z, then along y.
     */
    public static List<Box> boxes(Solid solid, int steps) {
        boolean[][][] cells = new boolean[steps][steps][steps];
        for (int x = 0; x < steps; x++) {
            for (int y = 0; y < steps; y++) {
                for (int z = 0; z < steps; z++) {
                    cells[x][y][z] = solid.contains((x + 0.5) / steps, (y + 0.5) / steps, (z + 0.5) / steps);
                }
            }
        }
        return boxes(cells);
    }

    /** The cells of a cubic grid (indexed x, y, z) merged into few boxes; the grid is emptied. */
    public static List<Box> boxes(boolean[][][] cells) {
        int steps = cells.length;
        List<Box> boxes = new ArrayList<>();
        for (int y = 0; y < steps; y++) {
            for (int z = 0; z < steps; z++) {
                for (int x = 0; x < steps; x++) {
                    if (!cells[x][y][z]) {
                        continue;
                    }
                    int x2 = x;
                    while (x2 + 1 < steps && cells[x2 + 1][y][z]) {
                        x2++;
                    }
                    int z2 = z;
                    while (z2 + 1 < steps && row(cells, x, x2, y, z2 + 1)) {
                        z2++;
                    }
                    int y2 = y;
                    while (y2 + 1 < steps && layer(cells, x, x2, y2 + 1, z, z2)) {
                        y2++;
                    }
                    for (int cy = y; cy <= y2; cy++) {
                        for (int cz = z; cz <= z2; cz++) {
                            for (int cx = x; cx <= x2; cx++) {
                                cells[cx][cy][cz] = false;
                            }
                        }
                    }
                    boxes.add(new Box(
                            (double) x / steps,
                            (double) y / steps,
                            (double) z / steps,
                            (double) (x2 + 1) / steps,
                            (double) (y2 + 1) / steps,
                            (double) (z2 + 1) / steps));
                }
            }
        }
        return List.copyOf(boxes);
    }

    private static boolean row(boolean[][][] cells, int x1, int x2, int y, int z) {
        for (int x = x1; x <= x2; x++) {
            if (!cells[x][y][z]) {
                return false;
            }
        }
        return true;
    }

    private static boolean layer(boolean[][][] cells, int x1, int x2, int y, int z1, int z2) {
        for (int z = z1; z <= z2; z++) {
            if (!row(cells, x1, x2, y, z)) {
                return false;
            }
        }
        return true;
    }
}
