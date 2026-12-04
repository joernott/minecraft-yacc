package de.joernott.yacc.gametest;

import de.joernott.yacc.block.AnchorSlabBlock;
import de.joernott.yacc.block.WeatherVaneBlock;
import de.joernott.yacc.content.YaccBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Half;

/** GameTests of the anchor slab (sprint 27). */
public final class SlabTests {
    private static final BlockPos SLAB = new BlockPos(1, 2, 1);

    private SlabTests() {}

    /** A2: rods and vanes stand on the bottom slab, lanterns hang from the top slab. */
    public static void anchorSlabsCarryRodsAndLanterns(GameTestHelper helper) {
        BlockState slab = YaccBlocks.ANCHOR_SLAB.get().defaultBlockState();
        helper.setBlock(SLAB, slab.setValue(AnchorSlabBlock.HALF, Half.BOTTOM));
        var level = helper.getLevel();
        helper.assertTrue(
                WeatherVaneBlock.standsAt(level, helper.absolutePos(SLAB.above())), "A vane can't stand on the slab");
        var shape = helper.getBlockState(SLAB).getCollisionShape(level, helper.absolutePos(SLAB));
        helper.assertTrue(shape.max(Direction.Axis.Y) == 1.0, "The anchor doesn't reach the top of the block");
        helper.assertTrue(shape.min(Direction.Axis.Y) == 0.0, "The bottom slab doesn't start at the bottom");

        helper.setBlock(SLAB, slab.setValue(AnchorSlabBlock.HALF, Half.TOP));
        BlockState lantern = Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true);
        helper.assertTrue(
                lantern.canSurvive(level, helper.absolutePos(SLAB.below())), "A lantern can't hang from the slab");
        shape = helper.getBlockState(SLAB).getCollisionShape(level, helper.absolutePos(SLAB));
        helper.assertTrue(shape.min(Direction.Axis.Y) == 0.0, "The anchor doesn't reach the bottom of the block");
        helper.succeed();
    }
}
