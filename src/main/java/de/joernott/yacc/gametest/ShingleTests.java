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
