package de.joernott.yacc.core.roof;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import de.joernott.yacc.core.geometry.Box;
import de.joernott.yacc.core.geometry.Heightfield;
import de.joernott.yacc.core.geometry.Shape;
import de.joernott.yacc.core.geometry.Side;
import de.joernott.yacc.core.geometry.Vec3;
import de.joernott.yacc.core.geometry.Voxelizer;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;

/** Sprint 36: hit boxes of half blocks, the occlusion in steps of 1/8, and shapes without faces. */
class HitBoxTest {
    private static final double E = 1e-9;

    private static List<Box> boxes(RoofProfile profile) {
        return RoofShapes.corner(profile, profile, RoofCorner.STRAIGHT).solid().boxes();
    }

    private static double volume(List<Box> boxes) {
        return boxes.stream().mapToDouble(Box::volume).sum();
    }

    private static boolean solidAt(List<Box> boxes, double x, double y, double z) {
        return boxes.stream().anyMatch(box -> box.contains(new Vec3(x, y, z)));
    }

    @Test
    void theRoofIsAStair() {
        List<Box> boxes = boxes(RoofProfile.ROOF);
        assertEquals(0.75, volume(boxes), E);
        // High side in the north: the upper step is the northern half
        assertTrue(solidAt(boxes, 0.5, 0.75, 0.25));
        assertTrue(!solidAt(boxes, 0.5, 0.75, 0.75));
        assertTrue(solidAt(boxes, 0.5, 0.25, 0.75));
        assertEquals(2, boxes.size());
    }

    @Test
    void theWideRoofIsASlabAndAFullBlock() {
        assertEquals(List.of(new Box(0, 0, 0, 1, 0.5, 1)), boxes(RoofProfile.WIDE_LOWER));
        assertEquals(List.of(Box.FULL), boxes(RoofProfile.WIDE_UPPER));
    }

    @Test
    void theSteepRoofIsAFullBlockAndAVerticalSlab() {
        assertEquals(List.of(Box.FULL), boxes(RoofProfile.STEEP_LOWER));
        assertEquals(List.of(new Box(0, 0, 0, 1, 1, 0.5)), boxes(RoofProfile.STEEP_UPPER));
    }

    @Test
    void capsAreSlabsOrFullBlocks() {
        Set<Side> ridge = EnumSet.of(Side.NORTH, Side.SOUTH);
        Set<Side> pyramid = EnumSet.of(Side.NORTH, Side.EAST, Side.SOUTH, Side.WEST);
        List<Box> slab = List.of(new Box(0, 0, 0, 1, 0.5, 1));
        assertEquals(slab, TopRoofShapes.cap(ridge, 1, 0).solid().boxes());
        assertEquals(slab, TopRoofShapes.cap(pyramid, 1, 0).solid().boxes());
        assertEquals(List.of(Box.FULL), TopRoofShapes.cap(ridge, 2, 0).solid().boxes());
        // The raised cap of the wide roof starts at half height
        assertEquals(
                List.of(Box.FULL), TopRoofShapes.cap(ridge, 0.5, 0.5).solid().boxes());
    }

    @Test
    void allRoofsHaveFewBoxesOnTheGridOfHalfBlocks() {
        for (RoofProfile self : RoofProfile.values()) {
            for (RoofProfile partner : RoofProfile.values()) {
                if (!self.joins(partner)) {
                    continue;
                }
                for (RoofCorner corner : RoofCorner.values()) {
                    for (boolean shingled : new boolean[] {false, true}) {
                        String name = self + " " + partner + " " + corner + " " + shingled;
                        Heightfield field = RoofShapes.corner(self, partner, corner, shingled);
                        Shape solid = field.solid();
                        assertTrue(solid.faces().isEmpty(), name);
                        assertTrue(!solid.boxes().isEmpty() && solid.boxes().size() <= 4, name + " " + solid.boxes());
                        for (Box box : solid.boxes()) {
                            for (double v :
                                    new double[] {box.minX(), box.minY(), box.minZ(), box.maxX(), box.maxY(), box.maxZ()
                                    }) {
                                assertEquals(Math.rint(v * 2), v * 2, E, name);
                            }
                        }
                        // The complete shape has the same boxes and occlusion
                        Shape shape = field.shape(RoofShapes.BOTTOM, RoofShapes.SIDE);
                        assertEquals(solid.boxes(), shape.boxes(), name);
                        assertEquals(solid.occlusion(), shape.occlusion(), name);
                    }
                }
            }
        }
    }

    @Test
    void theOcclusionCoversTheRoofInTheMiddleOfEveryColumn() {
        for (RoofProfile profile : RoofProfile.values()) {
            Heightfield field = RoofShapes.corner(profile, profile, RoofCorner.STRAIGHT);
            List<Box> occlusion = field.solid().occlusion();
            for (int x = 0; x < Voxelizer.STEPS; x++) {
                for (int z = 0; z < Voxelizer.STEPS; z++) {
                    double cx = (x + 0.5) / Voxelizer.STEPS;
                    double cz = (z + 0.5) / Voxelizer.STEPS;
                    double height = field.height(cx, cz);
                    if (height > 1e-6) {
                        assertTrue(solidAt(occlusion, cx, height - 1e-6, cz), profile + " " + cx + " " + cz);
                    }
                    if (height < 1 - 1.0 / Voxelizer.STEPS) {
                        assertTrue(
                                !solidAt(occlusion, cx, height + 1.0 / Voxelizer.STEPS + 1e-6, cz),
                                profile + " " + cx + " " + cz);
                    }
                }
            }
        }
    }

    @Test
    void theSolidOfABlockMatchesItsShape() {
        for (Side facing : List.of(Side.NORTH, Side.EAST, Side.SOUTH, Side.WEST)) {
            for (boolean top : new boolean[] {false, true}) {
                for (boolean anchor : new boolean[] {false, true}) {
                    for (boolean shingled : new boolean[] {false, true}) {
                        RoofProfile self = RoofProfile.WIDE_LOWER;
                        RoofProfile partner = RoofProfile.ROOF;
                        RoofCorner corner = RoofCorner.OUTER_LEFT;
                        Heightfield surface = RoofShapes.corner(self, partner, corner);
                        Shape local = shingled
                                ? RoofShapes.shingledShape(self, partner, corner)
                                : surface.shape(RoofShapes.BOTTOM, RoofShapes.SIDE);
                        Shape shape = RoofShapes.shape(local, surface, facing, top, anchor);
                        Shape solid = RoofShapes.solid(self, partner, corner, shingled, facing, top, anchor);
                        assertEquals(shape.boxes(), solid.boxes());
                        assertEquals(shape.occlusion(), solid.occlusion());
                    }
                }
            }
        }
        Set<Side> slopes = EnumSet.of(Side.NORTH, Side.EAST);
        Set<TopRoofShapes.Corner> low = EnumSet.of(TopRoofShapes.Corner.SOUTH_WEST);
        for (boolean shingled : new boolean[] {false, true}) {
            for (boolean anchor : new boolean[] {false, true}) {
                Shape shape = TopRoofShapes.shape(slopes, low, 1, 0, shingled, anchor);
                Shape solid = TopRoofShapes.solid(slopes, low, 1, 0, shingled, anchor);
                assertEquals(shape.boxes(), solid.boxes());
                assertEquals(shape.occlusion(), solid.occlusion());
            }
        }
    }
}
