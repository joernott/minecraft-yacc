package de.joernott.yacc.client;

//? if <1.21.11 {
import com.mojang.blaze3d.vertex.PoseStack;
import de.joernott.yacc.Yacc;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelLayers;
import org.joml.Vector3f;

/**
 * A development tool (task 23.3): the side views of Minecraft's animals as pixel maps for the weather vanes. The boxes
 * of the models in their rest pose are projected onto the side (head to the right) and scaled to the width of a block;
 * a pixel is filled if most of it is covered. The render check line {@code silhouettes} writes them to
 * {@code silhouettes.txt} in the game directory; they are copied into {@code VaneShapes}.
 */
public final class Silhouettes {
    /** Parts that are not part of the bare animal: saddles, bridles and the legs of foals. */
    private static final List<String> SKIPPED = List.of("saddle", "bridle", "rein", "headpiece", "noseband", "mouth", "baby");

    private Silhouettes() {}

    public static void write(Minecraft minecraft) {
        Map<String, List<ModelLayerLocation>> animals = new LinkedHashMap<>();
        animals.put("ROOSTER", List.of(ModelLayers.CHICKEN));
        animals.put("COW", List.of(ModelLayers.COW));
        animals.put("PIG", List.of(ModelLayers.PIG));
        animals.put("SHEEP", List.of(ModelLayers.SHEEP, ModelLayers.SHEEP_FUR));
        animals.put("HORSE", List.of(ModelLayers.HORSE));
        animals.put("WOLF", List.of(ModelLayers.WOLF));
        animals.put("CAT", List.of(ModelLayers.CAT));
        animals.put("FOX", List.of(ModelLayers.FOX));
        animals.put("RABBIT", List.of(ModelLayers.RABBIT));
        animals.put("FISH", List.of(ModelLayers.COD));
        StringBuilder out = new StringBuilder();
        animals.forEach((name, layers) -> {
            List<double[][]> polygons = new ArrayList<>();
            for (ModelLayerLocation layer : layers) {
                minecraft.getEntityModels().bakeLayer(layer).visit(new PoseStack(), (pose, path, index, cube) -> {
                    if (SKIPPED.stream().anyMatch(path::contains)) {
                        return;
                    }
                    polygons.add(hull(project(pose, cube)));
                });
            }
            out.append(name).append('\n');
            for (String row : rasterize(polygons)) {
                out.append("            \"").append(row).append("\",\n");
            }
        });
        Path file = minecraft.gameDirectory.toPath().resolve("silhouettes.txt");
        try {
            Files.writeString(file, out.toString());
            Yacc.LOGGER.info("Silhouettes written to {}", file);
        } catch (IOException e) {
            Yacc.LOGGER.warn("Can't write the silhouettes", e);
        }
    }

    /** The corners of a box seen from the side: u = -z (forward, the head is in -z), v = -y (models have y down). */
    private static double[][] project(PoseStack.Pose pose, net.minecraft.client.model.geom.ModelPart.Cube cube) {
        double[][] points = new double[8][];
        int i = 0;
        for (float x : new float[] {cube.minX, cube.maxX}) {
            for (float y : new float[] {cube.minY, cube.maxY}) {
                for (float z : new float[] {cube.minZ, cube.maxZ}) {
                    Vector3f p = pose.pose().transformPosition(x / 16f, y / 16f, z / 16f, new Vector3f());
                    points[i++] = new double[] {-p.z(), -p.y()};
                }
            }
        }
        return points;
    }

    /** The convex hull of points (monotone chain), counter-clockwise. */
    private static double[][] hull(double[][] points) {
        double[][] sorted = points.clone();
        java.util.Arrays.sort(sorted, (a, b) -> a[0] != b[0] ? Double.compare(a[0], b[0]) : Double.compare(a[1], b[1]));
        List<double[]> hull = new ArrayList<>();
        for (int pass = 0; pass < 2; pass++) {
            int start = hull.size();
            for (int k = 0; k < sorted.length; k++) {
                double[] p = pass == 0 ? sorted[k] : sorted[sorted.length - 1 - k];
                while (hull.size() >= start + 2 && cross(hull.get(hull.size() - 2), hull.get(hull.size() - 1), p) <= 0) {
                    hull.remove(hull.size() - 1);
                }
                hull.add(p);
            }
            hull.remove(hull.size() - 1);
        }
        return hull.toArray(double[][]::new);
    }

    private static double cross(double[] o, double[] a, double[] b) {
        return (a[0] - o[0]) * (b[1] - o[1]) - (a[1] - o[1]) * (b[0] - o[0]);
    }

    private static boolean inside(double[][] polygon, double u, double v) {
        if (polygon.length < 3) {
            return false;
        }
        for (int i = 0; i < polygon.length; i++) {
            if (cross(polygon[i], polygon[(i + 1) % polygon.length], new double[] {u, v}) < 0) {
                return false;
            }
        }
        return true;
    }

    /** The silhouette scaled so that its larger dimension is 16 pixels, top row first. */
    private static List<String> rasterize(List<double[][]> polygons) {
        double minU = Double.MAX_VALUE, maxU = -Double.MAX_VALUE, minV = Double.MAX_VALUE, maxV = -Double.MAX_VALUE;
        for (double[][] polygon : polygons) {
            for (double[] p : polygon) {
                minU = Math.min(minU, p[0]);
                maxU = Math.max(maxU, p[0]);
                minV = Math.min(minV, p[1]);
                maxV = Math.max(maxV, p[1]);
            }
        }
        double size = Math.max(maxU - minU, maxV - minV) / 16;
        int width = (int) Math.round((maxU - minU) / size);
        int height = (int) Math.round((maxV - minV) / size);
        List<String> rows = new ArrayList<>();
        int samples = 4;
        for (int row = 0; row < height; row++) {
            StringBuilder line = new StringBuilder();
            for (int column = 0; column < width; column++) {
                int hits = 0;
                for (int su = 0; su < samples; su++) {
                    for (int sv = 0; sv < samples; sv++) {
                        double u = minU + (column + (su + 0.5) / samples) * size;
                        double v = maxV - (row + (sv + 0.5) / samples) * size;
                        for (double[][] polygon : polygons) {
                            if (inside(polygon, u, v)) {
                                hits++;
                                break;
                            }
                        }
                    }
                }
                line.append(hits * 2 > samples * samples ? '#' : '.');
            }
            rows.add(line.toString());
        }
        return rows;
    }
}
//?}
