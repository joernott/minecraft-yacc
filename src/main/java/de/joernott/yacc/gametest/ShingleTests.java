package de.joernott.yacc.gametest;

import de.joernott.yacc.block.RoofBlock;
import de.joernott.yacc.block.RoofCornerState;
import de.joernott.yacc.block.TopRoofBlock;
import de.joernott.yacc.content.YaccBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.phys.shapes.CollisionContext;

/** GameTests of the shingled roofs (task 9.6). */
public final class ShingleTests {
    private static final BlockPos CENTER = new BlockPos(3, 1, 3);

    private ShingleTests() {}

    public static void shingledAndPlainRoofsFormCorners(GameTestHelper helper) {
        place(helper, YaccBlocks.SHINGLED_ROOF.get(), CENTER, Direction.NORTH);
        place(helper, YaccBlocks.ROOF.get(), CENTER.north(), Direction.WEST);
        helper.assertTrue(
                helper.getBlockState(CENTER).getValue(RoofBlock.SHAPE) == RoofCornerState.OUTER_LEFT,
                "No corner: " + helper.getBlockState(CENTER));
        place(helper, YaccBlocks.SHINGLED_STEEP_ROOF_LOWER.get(), CENTER.north(), Direction.WEST);
        helper.assertTrue(
                helper.getBlockState(CENTER).getValue(RoofBlock.SHAPE) == RoofCornerState.OUTER_LEFT,
                "No mixed corner: " + helper.getBlockState(CENTER));
        helper.succeed();
    }

    public static void shingledCapFollowsTheRoofsBelow(GameTestHelper helper) {
        helper.setBlock(CENTER, Blocks.STONE);
        place(helper, YaccBlocks.SHINGLED_ROOF.get(), CENTER.north(), Direction.SOUTH);
        place(helper, YaccBlocks.ROOF.get(), CENTER.south(), Direction.NORTH);
        helper.setBlock(CENTER.above(), YaccBlocks.SHINGLED_TOP_ROOF.get().defaultBlockState());
        var cap = helper.getBlockState(CENTER.above());
        helper.assertTrue(
                cap.getValue(TopRoofBlock.SLOPES.get(Direction.NORTH))
                        && cap.getValue(TopRoofBlock.SLOPES.get(Direction.SOUTH)),
                "The shingled cap doesn't slope to the roofs: " + cap);
        helper.succeed();
    }

    public static void shinglesStandOutOfTheSlope(GameTestHelper helper) {
        place(helper, YaccBlocks.ROOF.get(), CENTER, Direction.NORTH);
        place(helper, YaccBlocks.SHINGLED_ROOF.get(), CENTER.east(), Direction.NORTH);
        double plain = volume(helper, CENTER);
        double shingled = volume(helper, CENTER.east());
        helper.assertTrue(shingled >= plain, "Shingled " + shingled + " < plain " + plain);
        helper.succeed();
    }

    /** Task 34.2: two shingled roofs back to back carry a ridge, each one half; other pairs don't. */
    public static void shingledRoofsBackToBackCarryARidge(GameTestHelper helper) {
        place(helper, YaccBlocks.SHINGLED_ROOF.get(), CENTER, Direction.NORTH);
        helper.assertTrue(context(helper, CENTER) == 0, "A ridge without a roof behind");
        place(helper, YaccBlocks.SHINGLED_ROOF.get(), CENTER.north(), Direction.SOUTH);
        helper.assertTrue(context(helper, CENTER) == RoofBlock.RIDGE_MAIN, "No ridge: " + context(helper, CENTER));
        helper.assertTrue(context(helper, CENTER.north()) == RoofBlock.RIDGE_MAIN, "No ridge on the other half");
        RoofBlock roof = YaccBlocks.SHINGLED_ROOF.get();
        var state = helper.getBlockState(CENTER);
        helper.assertTrue(
                roof.shape(state, RoofBlock.RIDGE_MAIN).faces().size() > roof.shape(state).faces().size(),
                "The ridge adds no faces");
        // Only the same shingled roof: no ridge with a plain roof, a roof facing the same way or upside down
        place(helper, YaccBlocks.ROOF.get(), CENTER.north(), Direction.SOUTH);
        helper.assertTrue(context(helper, CENTER) == 0, "A ridge with a plain roof");
        place(helper, YaccBlocks.SHINGLED_ROOF.get(), CENTER.north(), Direction.NORTH);
        helper.assertTrue(context(helper, CENTER) == 0, "A ridge with a roof facing the same way");
        helper.setBlock(
                CENTER.north(),
                YaccBlocks.SHINGLED_ROOF.get().defaultBlockState()
                        .setValue(RoofBlock.FACING, Direction.SOUTH)
                        .setValue(RoofBlock.HALF, Half.TOP));
        helper.assertTrue(context(helper, CENTER) == 0, "A ridge with an upside-down roof");
        // The lower half of the steep roof is flat at the top: no ridge
        place(helper, YaccBlocks.SHINGLED_STEEP_ROOF_LOWER.get(), CENTER, Direction.NORTH);
        place(helper, YaccBlocks.SHINGLED_STEEP_ROOF_LOWER.get(), CENTER.north(), Direction.SOUTH);
        helper.assertTrue(context(helper, CENTER) == 0, "A ridge on a plateau");
        helper.succeed();
    }

    /** Task 34.2: where two ridges of an even roof meet in an L, the inner corner carries both. */
    public static void anInnerCornerCarriesTwoRidges(GameTestHelper helper) {
        // The ridges run along the north and the east side of CENTER
        place(helper, YaccBlocks.SHINGLED_ROOF.get(), CENTER, Direction.NORTH);
        place(helper, YaccBlocks.SHINGLED_ROOF.get(), CENTER.west(), Direction.NORTH);
        place(helper, YaccBlocks.SHINGLED_ROOF.get(), CENTER.south(), Direction.EAST);
        var corner = helper.getBlockState(CENTER);
        helper.assertTrue(
                corner.getValue(RoofBlock.SHAPE) == RoofCornerState.INNER_RIGHT, "No inner corner: " + corner);
        place(helper, YaccBlocks.SHINGLED_ROOF.get(), CENTER.north(), Direction.SOUTH);
        place(helper, YaccBlocks.SHINGLED_ROOF.get(), CENTER.east(), Direction.WEST);
        helper.assertTrue(
                context(helper, CENTER) == (RoofBlock.RIDGE_MAIN | RoofBlock.RIDGE_SECOND),
                "Not both ridges: " + context(helper, CENTER));
        helper.succeed();
    }

    private static int context(GameTestHelper helper, BlockPos pos) {
        var state = helper.getBlockState(pos);
        return ((RoofBlock) state.getBlock()).context(helper.getLevel(), helper.absolutePos(pos), state);
    }

    private static double volume(GameTestHelper helper, BlockPos pos) {
        return helper.getBlockState(pos)
                .getShape(helper.getLevel(), helper.absolutePos(pos), CollisionContext.empty())
                .toAabbs()
                .stream()
                .mapToDouble(b -> b.getXsize() * b.getYsize() * b.getZsize())
                .sum();
    }

    private static void place(GameTestHelper helper, Block block, BlockPos pos, Direction facing) {
        helper.setBlock(pos, block.defaultBlockState().setValue(RoofBlock.FACING, facing).setValue(RoofBlock.HALF, Half.BOTTOM));
    }
}
