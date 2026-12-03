package de.joernott.yacc.gametest;

import de.joernott.yacc.block.LightningRodBlock;
import de.joernott.yacc.content.YaccBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.village.poi.PoiTypes;
import net.minecraft.world.level.block.state.BlockState;

/** GameTests of the lightning rod (sprint 20). */
public final class RodTests {
    private static final BlockPos ROD = new BlockPos(2, 1, 2);

    private RodTests() {}

    /** Lightning finds the yacc rods like Minecraft's: all their states are points of interest of that type. */
    public static void rodsAreLightningRodsForLightning(GameTestHelper helper) {
        for (BlockState state : YaccBlocks.LIGHTNING_ROD.get().getStateDefinition().getPossibleStates()) {
            helper.assertTrue(
                    PoiTypes.forState(state).filter(type -> type.is(PoiTypes.LIGHTNING_ROD)).isPresent(),
                    "Not a lightning rod for lightning: " + state);
        }
        helper.succeed();
    }

    /** A bolt of lightning on the rod gives a redstone signal for 8 ticks, like Minecraft's rods. */
    public static void lightningPowersTheRod(GameTestHelper helper) {
        helper.setBlock(ROD, YaccBlocks.LIGHTNING_ROD.get().defaultBlockState().setValue(LightningRodBlock.FACING, Direction.UP));
        helper.spawn(EntityType.LIGHTNING_BOLT, ROD.above());
        helper.assertTrue(helper.getBlockState(ROD).getValue(LightningRodBlock.POWERED), "The rod was not powered");
        helper.assertTrue(
                helper.getBlockState(ROD).getDirectSignal(helper.getLevel(), helper.absolutePos(ROD), Direction.UP) == 15,
                "The rod gives no signal");
        helper.runAfterDelay(12, () -> {
            helper.assertFalse(helper.getBlockState(ROD).getValue(LightningRodBlock.POWERED), "The rod stays powered");
            helper.succeed();
        });
    }
}
