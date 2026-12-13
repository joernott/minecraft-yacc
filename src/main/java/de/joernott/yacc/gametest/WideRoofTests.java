package de.joernott.yacc.gametest;

import de.joernott.yacc.block.RoofBlock;
import de.joernott.yacc.block.RoofCornerState;
import de.joernott.yacc.block.TopRoofBlock;
import de.joernott.yacc.content.YaccBlocks;
import de.joernott.yacc.content.YaccItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;

/** GameTests of the wide roofs (sprint 7). */
public final class WideRoofTests {
    private static final BlockPos CENTER = new BlockPos(3, 1, 3);

    private WideRoofTests() {}

    public static void theUpperHalfTakesTheFacingOfTheLowerHalfNextToIt(GameTestHelper helper) {
        // The lower half faces west: its high side, where the upper half goes, is in the west
        place(helper, YaccBlocks.WIDE_ROOF_LOWER.get(), CENTER, Direction.WEST);
        Player player = helper.makeMockPlayer(GameType.CREATIVE);
        ItemStack stack = new ItemStack(YaccItems.WIDE_ROOF_UPPER.get());
        player.setItemInHand(InteractionHand.MAIN_HAND, stack);
        BlockPos lower = helper.absolutePos(CENTER);
        BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(lower).add(-0.5, 0, 0), Direction.WEST, lower, false);
        BlockState placed = YaccBlocks.WIDE_ROOF_UPPER.get()
                .getStateForPlacement(new BlockPlaceContext(player, InteractionHand.MAIN_HAND, stack, hit));
        helper.assertTrue(
                placed != null && placed.getValue(RoofBlock.FACING) == Direction.WEST,
                "The upper half faces " + (placed == null ? null : placed.getValue(RoofBlock.FACING)));
        helper.succeed();
    }

    public static void outerCornersOfBothRings(GameTestHelper helper) {
        // A hip in the north-west: the lower ring outside, the upper ring inside
        BlockPos corner = new BlockPos(1, 1, 1);
        place(helper, YaccBlocks.WIDE_ROOF_LOWER.get(), corner, Direction.SOUTH);
        place(helper, YaccBlocks.WIDE_ROOF_LOWER.get(), corner.east(), Direction.SOUTH);
        place(helper, YaccBlocks.WIDE_ROOF_LOWER.get(), corner.south(), Direction.EAST);
        place(helper, YaccBlocks.WIDE_ROOF_UPPER.get(), corner.south().east(), Direction.SOUTH);
        place(helper, YaccBlocks.WIDE_ROOF_UPPER.get(), corner.south().east().east(), Direction.SOUTH);
        place(helper, YaccBlocks.WIDE_ROOF_UPPER.get(), corner.south().south().east(), Direction.EAST);
        // The corner of each ring is an outer corner, the lower halves next to the upper ring stay straight
        assertCorner(helper, corner, RoofCornerState.OUTER_LEFT);
        assertCorner(helper, corner.south().east(), RoofCornerState.OUTER_LEFT);
        assertCorner(helper, corner.east(), RoofCornerState.STRAIGHT);
        helper.succeed();
    }

    public static void wideCapBetweenLowerHalvesIsRaised(GameTestHelper helper) {
        place(helper, YaccBlocks.WIDE_ROOF_LOWER.get(), CENTER.north(), Direction.SOUTH);
        place(helper, YaccBlocks.WIDE_ROOF_LOWER.get(), CENTER.south(), Direction.NORTH);
        helper.setBlock(CENTER, YaccBlocks.WIDE_TOP_ROOF.get().defaultBlockState());
        BlockState cap = helper.getBlockState(CENTER);
        helper.assertTrue(cap.getValue(TopRoofBlock.RAISED), "The cap is not raised: " + cap);
        helper.assertTrue(
                TopRoofBlock.slopes(cap, Direction.NORTH)
                        && TopRoofBlock.slopes(cap, Direction.SOUTH),
                "The cap doesn't slope to the lower halves: " + cap);
        // The hit box is a full block (sprint 36); the cap itself rises from 0.5 to 0.75
        var bounds = cap.getShape(helper.getLevel(), helper.absolutePos(CENTER), CollisionContext.empty())
                .bounds();
        helper.assertTrue(bounds.maxY == 1, "Raised cap hit box " + bounds.maxY);
        double peak = ((de.joernott.yacc.block.CopycatBlock) cap.getBlock())
                .shape(cap).faces().stream()
                        .flatMap(face -> face.vertices().stream())
                        .mapToDouble(vertex -> vertex.position().y())
                        .max()
                        .orElse(0);
        helper.assertTrue(peak > 0.6 && peak < 0.8, "Raised cap height " + peak);
        helper.succeed();
    }

    public static void wideCapAboveUpperHalves(GameTestHelper helper) {
        helper.setBlock(CENTER, Blocks.STONE);
        place(helper, YaccBlocks.WIDE_ROOF_UPPER.get(), CENTER.west(), Direction.EAST);
        place(helper, YaccBlocks.WIDE_ROOF_UPPER.get(), CENTER.east(), Direction.WEST);
        helper.setBlock(CENTER.above(), YaccBlocks.WIDE_TOP_ROOF.get().defaultBlockState());
        BlockState cap = helper.getBlockState(CENTER.above());
        helper.assertFalse(cap.getValue(TopRoofBlock.RAISED), "The cap above is raised: " + cap);
        helper.assertTrue(
                TopRoofBlock.slopes(cap, Direction.EAST)
                        && TopRoofBlock.slopes(cap, Direction.WEST),
                "The cap doesn't slope to the upper halves below: " + cap);
        helper.succeed();
    }

    private static void place(GameTestHelper helper, Block block, BlockPos pos, Direction facing) {
        helper.setBlock(pos, block.defaultBlockState().setValue(RoofBlock.FACING, facing).setValue(RoofBlock.HALF, Half.BOTTOM));
    }

    private static void assertCorner(GameTestHelper helper, BlockPos pos, RoofCornerState expected) {
        RoofCornerState actual = helper.getBlockState(pos).getValue(RoofBlock.SHAPE);
        helper.assertTrue(actual == expected, "Expected " + expected + " at " + pos + ", was " + actual);
    }
}
