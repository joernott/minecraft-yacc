package de.joernott.yacc.gametest;

import de.joernott.yacc.block.RoofBlock;
import de.joernott.yacc.block.TopRoofBlock;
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
        // Roofs placed after the cap update it
        roof(helper, CENTER.north(), Direction.SOUTH, Half.BOTTOM);
        roof(helper, CENTER.south(), Direction.NORTH, Half.BOTTOM);
        roof(helper, CENTER.west(), Direction.EAST, Half.BOTTOM);
        roof(helper, CENTER.east(), Direction.WEST, Half.BOTTOM);
        assertSlopes(helper, CAP, Set.of(Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST));
        helper.setBlock(CENTER.east(), Blocks.AIR);
        assertSlopes(helper, CAP, Set.of(Direction.NORTH, Direction.SOUTH, Direction.WEST));
        helper.succeed();
    }

    public static void roofsFacingAwayDontLeadUp(GameTestHelper helper) {
        helper.setBlock(CENTER, Blocks.STONE);
        roof(helper, CENTER.north(), Direction.NORTH, Half.BOTTOM);
        roof(helper, CENTER.south(), Direction.NORTH, Half.TOP);
        cap(helper, CAP, Half.BOTTOM);
        assertSlopes(helper, CAP, Set.of());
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
