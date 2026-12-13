package de.joernott.yacc.gametest;

import de.joernott.yacc.block.RoofBlock;
import de.joernott.yacc.block.RoofCornerState;
import de.joernott.yacc.block.RoofProfileState;
import de.joernott.yacc.content.YaccBlocks;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Half;

/** GameTests of the mixed corners (sprint 8). */
public final class MixedCornerTests {
    private static final BlockPos CENTER = new BlockPos(3, 1, 3);

    private MixedCornerTests() {}

    /** The parts at the eaves of all roof types form outer and inner corners with each other. */
    public static void eavesPartsFormMixedCorners(GameTestHelper helper) {
        List<Block> eaves = List.of(
                YaccBlocks.ROOF.get(), YaccBlocks.STEEP_ROOF_LOWER.get(), YaccBlocks.WIDE_ROOF_LOWER.get());
        for (Block self : eaves) {
            for (Block partner : eaves) {
                clear(helper);
                place(helper, self, CENTER, Direction.NORTH);
                place(helper, partner, CENTER.north(), Direction.WEST);
                assertCorner(helper, self, partner, RoofCornerState.OUTER_LEFT);
                clear(helper);
                place(helper, self, CENTER, Direction.NORTH);
                place(helper, partner, CENTER.south(), Direction.EAST);
                assertCorner(helper, self, partner, RoofCornerState.INNER_RIGHT);
            }
        }
        helper.succeed();
    }

    public static void upperHalvesFormNoMixedCorners(GameTestHelper helper) {
        Block upper = YaccBlocks.STEEP_ROOF_UPPER.get();
        place(helper, upper, CENTER, Direction.NORTH);
        place(helper, YaccBlocks.ROOF.get(), CENTER.north(), Direction.WEST);
        assertCorner(helper, upper, upper, RoofCornerState.STRAIGHT);
        place(helper, YaccBlocks.WIDE_ROOF_UPPER.get(), CENTER.north(), Direction.WEST);
        assertCorner(helper, upper, upper, RoofCornerState.STRAIGHT);
        helper.succeed();
    }

    public static void aWindowRoofLeadsToAMixedCorner(GameTestHelper helper) {
        place(helper, YaccBlocks.STEEP_ROOF_LOWER.get(), CENTER, Direction.NORTH);
        place(helper, YaccBlocks.WINDOW_ROOF.get(), CENTER.north(), Direction.WEST);
        assertCorner(helper, YaccBlocks.STEEP_ROOF_LOWER.get(), YaccBlocks.ROOF.get(), RoofCornerState.OUTER_LEFT);
        helper.succeed();
    }

    private static void clear(GameTestHelper helper) {
        for (Direction side : Direction.Plane.HORIZONTAL) {
            helper.setBlock(CENTER.relative(side), Blocks.AIR);
        }
        helper.setBlock(CENTER, Blocks.AIR);
    }

    private static void place(GameTestHelper helper, Block block, BlockPos pos, Direction facing) {
        helper.setBlock(pos, block.defaultBlockState().setValue(RoofBlock.FACING, facing).setValue(RoofBlock.HALF, Half.BOTTOM));
    }

    private static void assertCorner(GameTestHelper helper, Block self, Block partner, RoofCornerState expected) {
        BlockState state = helper.getBlockState(CENTER);
        RoofProfileState expectedPartner = RoofProfileState.of(((RoofBlock) partner).profile());
        helper.assertTrue(
                RoofBlock.corner(state) == expected.corner() && RoofBlock.partner(state) == expectedPartner.profile(),
                self + " with " + partner + ": expected " + expected + "/" + expectedPartner + ", was " + state);
    }
}
