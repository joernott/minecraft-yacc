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

/** GameTests of the steep roofs (sprint 6). */
public final class SteepRoofTests {
    private static final BlockPos CENTER = new BlockPos(3, 1, 3);

    private SteepRoofTests() {}

    public static void steepHalvesFormCornersWithTheirOwnHalf(GameTestHelper helper) {
        place(helper, YaccBlocks.STEEP_ROOF_LOWER.get(), CENTER, Direction.NORTH);
        place(helper, YaccBlocks.STEEP_ROOF_LOWER.get(), CENTER.north(), Direction.WEST);
        assertCorner(helper, CENTER, RoofCornerState.OUTER_LEFT);
        // An upper half behind doesn't make a corner of a lower half
        place(helper, YaccBlocks.STEEP_ROOF_UPPER.get(), CENTER.north(), Direction.WEST);
        assertCorner(helper, CENTER, RoofCornerState.STRAIGHT);
        // A 45° roof behind forms a mixed corner (sprint 8)
        place(helper, YaccBlocks.ROOF.get(), CENTER.north(), Direction.WEST);
        assertCorner(helper, CENTER, RoofCornerState.OUTER_LEFT);
        helper.assertTrue(
                helper.getBlockState(CENTER).getValue(RoofBlock.PARTNER) == de.joernott.yacc.block.RoofProfileState.ROOF,
                "The mixed corner doesn't know the 45° roof");
        helper.succeed();
    }

    public static void theUpperHalfTakesTheFacingOfTheLowerHalf(GameTestHelper helper) {
        place(helper, YaccBlocks.STEEP_ROOF_LOWER.get(), CENTER, Direction.EAST);
        Player player = helper.makeMockPlayer(GameType.CREATIVE);
        ItemStack stack = new ItemStack(YaccItems.STEEP_ROOF_UPPER.get());
        player.setItemInHand(InteractionHand.MAIN_HAND, stack);
        BlockPos lower = helper.absolutePos(CENTER);
        BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(lower).add(0, 0.5, 0), Direction.UP, lower, false);
        BlockPlaceContext context = new BlockPlaceContext(player, InteractionHand.MAIN_HAND, stack, hit);
        BlockState placed = YaccBlocks.STEEP_ROOF_UPPER.get().getStateForPlacement(context);
        helper.assertTrue(
                placed != null && placed.getValue(RoofBlock.FACING) == Direction.EAST,
                "The upper half faces " + (placed == null ? null : placed.getValue(RoofBlock.FACING)));
        helper.succeed();
    }

    public static void steepCapIsAFullBlockHigh(GameTestHelper helper) {
        BlockPos layer = CENTER;
        helper.setBlock(layer, Blocks.STONE);
        place(helper, YaccBlocks.STEEP_ROOF_UPPER.get(), layer.north(), Direction.SOUTH);
        place(helper, YaccBlocks.STEEP_ROOF_UPPER.get(), layer.south(), Direction.NORTH);
        BlockPos cap = layer.above();
        helper.setBlock(cap, YaccBlocks.STEEP_TOP_ROOF.get().defaultBlockState());
        BlockState state = helper.getBlockState(cap);
        helper.assertTrue(
                state.getValue(TopRoofBlock.SLOPES.get(Direction.NORTH))
                        && state.getValue(TopRoofBlock.SLOPES.get(Direction.SOUTH)),
                "The steep cap doesn't slope to the steep roofs: " + state);
        double top = state.getShape(helper.getLevel(), helper.absolutePos(cap), CollisionContext.empty())
                .bounds()
                .maxY;
        // The collision steps are 1/8 block high, the sharp ridge itself is not part of them
        helper.assertTrue(top > 0.85, "The steep cap is not a full block high: " + top);
        // A 45° cap ignores steep roofs: nothing leads up to it, so it is a pyramid (task 9.17) instead of a ridge
        helper.setBlock(cap, YaccBlocks.TOP_ROOF.get().defaultBlockState());
        helper.assertTrue(
                helper.getBlockState(cap).getValue(TopRoofBlock.SLOPES.get(Direction.EAST)),
                "A 45° cap follows a steep roof");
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
