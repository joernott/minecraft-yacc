package de.joernott.yacc.gametest;

import de.joernott.yacc.block.RoofBlock;
import de.joernott.yacc.block.RoofCornerState;
import de.joernott.yacc.block.TopRoofBlock;
import de.joernott.yacc.core.roof.TopRoofShapes.Corner;
import de.joernott.yacc.content.YaccBlocks;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.phys.shapes.CollisionContext;

/** GameTests of the top roof (sprint 5). */
public final class TopRoofTests {
    private static final BlockPos CENTER = new BlockPos(3, 1, 3);
    private static final BlockPos CAP = CENTER.above();

    private TopRoofTests() {}

    public static void ridgeFollowsTheRoofsBelow(GameTestHelper helper) {
        helper.setBlock(CENTER, Blocks.STONE);
        roof(helper, CENTER.north(), Direction.SOUTH, Half.BOTTOM);
        roof(helper, CENTER.south(), Direction.NORTH, Half.BOTTOM);
        cap(helper, CAP, Half.BOTTOM);
        assertSlopes(helper, CAP, Set.of(Direction.NORTH, Direction.SOUTH));
        double top = helper.getBlockState(CAP)
                .getShape(helper.getLevel(), helper.absolutePos(CAP), CollisionContext.empty())
                .bounds()
                .maxY;
        helper.assertTrue(top > 0.45 && top < 0.65, "The ridge is not half a block high: " + top);
        helper.succeed();
    }

    public static void pyramidOnFourRoofs(GameTestHelper helper) {
        helper.setBlock(CENTER, Blocks.STONE);
        cap(helper, CAP, Half.BOTTOM);
        // Task 9.17: a lone cap is a pyramid
        assertSlopes(helper, CAP, Set.of(Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST));
        // Roofs placed after the cap update it
        roof(helper, CENTER.north(), Direction.SOUTH, Half.BOTTOM);
        roof(helper, CENTER.south(), Direction.NORTH, Half.BOTTOM);
        roof(helper, CENTER.west(), Direction.EAST, Half.BOTTOM);
        roof(helper, CENTER.east(), Direction.WEST, Half.BOTTOM);
        assertSlopes(helper, CAP, Set.of(Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST));
        // A hip end: the ridge continues to the cap in the east
        helper.setBlock(CENTER.east(), Blocks.AIR);
        cap(helper, CAP.east(), Half.BOTTOM);
        assertSlopes(helper, CAP, Set.of(Direction.NORTH, Direction.SOUTH, Direction.WEST));
        helper.succeed();
    }

    public static void roofsFacingAwayDontLeadUp(GameTestHelper helper) {
        helper.setBlock(CENTER, Blocks.STONE);
        roof(helper, CENTER.north(), Direction.NORTH, Half.BOTTOM);
        roof(helper, CENTER.south(), Direction.NORTH, Half.TOP);
        roof(helper, CENTER.east(), Direction.WEST, Half.BOTTOM);
        cap(helper, CAP, Half.BOTTOM);
        // Only the roof in the east leads up; the ridge runs from north to south
        assertSlopes(helper, CAP, Set.of(Direction.EAST, Direction.WEST));
        helper.succeed();
    }

    public static void upsideDownCapFollowsTheRoofsAbove(GameTestHelper helper) {
        BlockPos cap = new BlockPos(3, 1, 3);
        BlockPos layer = cap.above();
        helper.setBlock(layer, Blocks.STONE);
        roof(helper, layer.west(), Direction.EAST, Half.TOP);
        roof(helper, layer.east(), Direction.WEST, Half.TOP);
        cap(helper, cap, Half.TOP);
        assertSlopes(helper, cap, Set.of(Direction.EAST, Direction.WEST));
        double bottom = helper.getBlockState(cap)
                .getShape(helper.getLevel(), helper.absolutePos(cap), CollisionContext.empty())
                .bounds()
                .minY;
        helper.assertTrue(bottom > 0.35, "The upside-down cap is not at the top: " + bottom);
        helper.succeed();
    }

    /** Task 9.16: an inner corner rises along both of its high sides. */
    public static void innerCornersLeadUpOnBothSides(GameTestHelper helper) {
        helper.setBlock(CENTER, Blocks.STONE);
        cap(helper, CAP, Half.BOTTOM);
        roof(helper, CENTER.north(), Direction.SOUTH, Half.BOTTOM);
        // High in the east and north: it leads up to the cap in the north of it
        corner(helper, CENTER.south(), Direction.EAST, RoofCornerState.INNER_LEFT);
        assertSlopes(helper, CAP, Set.of(Direction.NORTH, Direction.SOUTH));
        helper.succeed();
    }

    /** Task 9.16: an inner corner diagonally below makes a low corner, as in an L-shaped roof. */
    public static void diagonalInnerCornerMakesALowCorner(GameTestHelper helper) {
        helper.setBlock(CENTER, Blocks.STONE);
        cap(helper, CAP, Half.BOTTOM);
        // The caps of the two wings of the L
        cap(helper, CAP.south(), Half.BOTTOM);
        cap(helper, CAP.east(), Half.BOTTOM);
        roof(helper, CENTER.north(), Direction.SOUTH, Half.BOTTOM);
        roof(helper, CENTER.west(), Direction.EAST, Half.BOTTOM);
        BlockPos diagonal = CENTER.south().east();
        // High in the north and west, towards the cap
        corner(helper, diagonal, Direction.NORTH, RoofCornerState.INNER_LEFT);
        assertSlopes(helper, CAP, Set.of(Direction.NORTH, Direction.WEST));
        helper.assertTrue(
                helper.getBlockState(CAP).getValue(TopRoofBlock.LOW_CORNERS.get(Corner.SOUTH_EAST)),
                "No low corner in the south-east: " + helper.getBlockState(CAP));
        // Without the cap in the south the ridge runs east to west, and the south side slopes
        helper.setBlock(diagonal, Blocks.AIR);
        helper.setBlock(CAP.south(), Blocks.AIR);
        assertSlopes(helper, CAP, Set.of(Direction.NORTH, Direction.SOUTH, Direction.WEST));
        helper.assertFalse(
                helper.getBlockState(CAP).getValue(TopRoofBlock.LOW_CORNERS.get(Corner.SOUTH_EAST)),
                "The low corner stays without the roof: " + helper.getBlockState(CAP));
        helper.succeed();
    }

    /**
     * Task 9.18: the corner of an L of caps with roof tiles only on the inner sides slopes to the outer sides, and
     * the corner between the caps is low.
     */
    public static void capCornerWithoutOuterRoofs(GameTestHelper helper) {
        helper.setBlock(CENTER, Blocks.STONE);
        cap(helper, CAP, Half.BOTTOM);
        cap(helper, CAP.east(), Half.BOTTOM);
        cap(helper, CAP.south(), Half.BOTTOM);
        assertSlopes(helper, CAP, Set.of(Direction.NORTH, Direction.WEST));
        helper.assertTrue(
                helper.getBlockState(CAP).getValue(TopRoofBlock.LOW_CORNERS.get(Corner.SOUTH_EAST)),
                "No low corner between the caps: " + helper.getBlockState(CAP));
        helper.succeed();
    }

    /** Task 9.17: a cap on a roof with tiles on one side only still has its ridge. */
    public static void capOnOneSidedRoofHasARidge(GameTestHelper helper) {
        helper.setBlock(CENTER, Blocks.STONE);
        cap(helper, CAP, Half.BOTTOM);
        cap(helper, CAP.east(), Half.BOTTOM);
        roof(helper, CENTER.south(), Direction.NORTH, Half.BOTTOM);
        assertSlopes(helper, CAP, Set.of(Direction.NORTH, Direction.SOUTH));
        helper.succeed();
    }

    private static void corner(GameTestHelper helper, BlockPos pos, Direction facing, RoofCornerState shape) {
        helper.setBlock(pos, YaccBlocks.ROOF.get().defaultBlockState()
                .setValue(RoofBlock.FACING, facing)
                .setValue(RoofBlock.SHAPE, shape));
    }

    private static void roof(GameTestHelper helper, BlockPos pos, Direction facing, Half half) {
        helper.setBlock(pos, YaccBlocks.ROOF.get().defaultBlockState()
                .setValue(RoofBlock.FACING, facing)
                .setValue(RoofBlock.HALF, half));
    }

    private static void cap(GameTestHelper helper, BlockPos pos, Half half) {
        helper.setBlock(pos, YaccBlocks.TOP_ROOF.get().defaultBlockState().setValue(TopRoofBlock.HALF, half));
    }

    private static void assertSlopes(GameTestHelper helper, BlockPos pos, Set<Direction> expected) {
        BlockState state = helper.getBlockState(pos);
        for (var entry : TopRoofBlock.SLOPES.entrySet()) {
            boolean actual = state.getValue(entry.getValue());
            helper.assertTrue(
                    actual == expected.contains(entry.getKey()),
                    "Slope " + entry.getKey() + " of " + state + ", expected " + expected);
        }
    }
}
