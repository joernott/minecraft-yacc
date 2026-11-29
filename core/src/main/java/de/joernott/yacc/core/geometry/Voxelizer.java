package de.joernott.yacc.core.geometry;

import java.util.ArrayList;
import java.util.List;

/**
 * Approximates a solid with boxes on a grid, e.g. a slope with steps of 1/8 block. Minecraft's collision
 * shapes consist of boxes, so slopes can only be approximated.
 */
public final class Voxelizer {
    /** The default resolution: steps of 1/8 block. */
    public static final int STEPS = 8;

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
