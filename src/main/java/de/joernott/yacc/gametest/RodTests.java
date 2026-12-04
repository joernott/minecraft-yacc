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

    /** Sprint 22: weather vanes stand on blocks that carry their middle: full blocks, anchors and rods. */
    public static void weatherVanesStandOnTheirSupport(GameTestHelper helper) {
        BlockState vane = YaccBlocks.WEATHER_VANES.get(0).get().defaultBlockState();
        BlockPos above = helper.absolutePos(ROD.above());
        helper.assertFalse(vane.canSurvive(helper.getLevel(), above), "A vane stands in the air");
        helper.setBlock(ROD, net.minecraft.world.level.block.Blocks.STONE);
        helper.assertTrue(vane.canSurvive(helper.getLevel(), above), "A vane doesn't stand on stone");
        helper.setBlock(ROD, YaccBlocks.ROOF.get().defaultBlockState().setValue(de.joernott.yacc.block.RoofBlock.ANCHOR, true));
        helper.assertTrue(vane.canSurvive(helper.getLevel(), above), "A vane doesn't stand on an anchor");
        helper.setBlock(ROD, YaccBlocks.ROOF.get().defaultBlockState());
        helper.assertFalse(vane.canSurvive(helper.getLevel(), above), "A vane stands on a roof without anchor");
        helper.setBlock(ROD, YaccBlocks.LIGHTNING_ROD.get().defaultBlockState());
        helper.assertTrue(vane.canSurvive(helper.getLevel(), above), "A vane doesn't stand on a lightning rod");
        // Task 23.3: on poles several blocks high
        helper.setBlock(ROD, net.minecraft.world.level.block.Blocks.STONE);
        helper.setBlock(ROD.above(), YaccBlocks.WEATHER_VANE_POLE.get().defaultBlockState());
        helper.setBlock(ROD.above(2), YaccBlocks.WEATHER_VANE_POLE.get().defaultBlockState());
        helper.assertTrue(vane.canSurvive(helper.getLevel(), helper.absolutePos(ROD.above(3))), "A vane doesn't stand on a pole");
        helper.setBlock(ROD.above(3), vane);
        helper.setBlock(ROD, net.minecraft.world.level.block.Blocks.AIR);
        helper.assertTrue(helper.getBlockState(ROD.above(3)).isAir(), "The vane stays on poles without support");
        helper.setBlock(ROD, net.minecraft.world.level.block.Blocks.STONE);
        // Without its support, the vane breaks
        helper.setBlock(ROD.above(), vane);
        helper.setBlock(ROD, net.minecraft.world.level.block.Blocks.AIR);
        helper.assertTrue(helper.getBlockState(ROD.above()).isAir(), "The vane stays without support");
        helper.succeed();
    }

    /** Sprint 22: the dialog switches to the next figure, with the direction and the skins, without drops. */
    public static void weatherVanesSwitchTheirFigure(GameTestHelper helper) {
        helper.setBlock(ROD, net.minecraft.world.level.block.Blocks.STONE);
        var first = YaccBlocks.WEATHER_VANES.get(0).get();
        helper.setBlock(ROD.above(), first.defaultBlockState().setValue(de.joernott.yacc.block.WeatherVaneBlock.FACING, Direction.SOUTH));
        var entity = (de.joernott.yacc.blockentity.CopycatBlockEntity) TestCompat.blockEntity(helper, ROD.above());
        entity.setSkin(de.joernott.yacc.core.vane.VaneShapes.ROD,
                de.joernott.yacc.skin.Skin.EMPTY.withItem(new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.GOLD_BLOCK)));
        de.joernott.yacc.block.WeatherVaneBlock.nextFigure(
                helper.getLevel(), helper.absolutePos(ROD.above()), YaccBlocks.weatherVanes());
        BlockState state = helper.getBlockState(ROD.above());
        helper.assertTrue(state.getBlock() == YaccBlocks.WEATHER_VANES.get(1).get(), "The figure didn't change");
        helper.assertTrue(state.getValue(de.joernott.yacc.block.WeatherVaneBlock.FACING) == Direction.SOUTH, "The direction changed");
        var moved = (de.joernott.yacc.blockentity.CopycatBlockEntity) TestCompat.blockEntity(helper, ROD.above());
        helper.assertTrue(
                moved.skin(de.joernott.yacc.core.vane.VaneShapes.ROD).item().is(net.minecraft.world.item.Items.GOLD_BLOCK),
                "The skin was lost");
        helper.assertTrue(
                helper.getLevel().getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class,
                        new net.minecraft.world.phys.AABB(helper.absolutePos(ROD)).inflate(3)).isEmpty(),
                "Something dropped");
        helper.succeed();
    }

    /** Task 31.3: the figure of a vane can be clicked and takes its skin there; only the rod has collision. */
    public static void weatherVaneFiguresCanBeClicked(GameTestHelper helper) {
        helper.setBlock(ROD, net.minecraft.world.level.block.Blocks.STONE);
        BlockState rooster = YaccBlocks.WEATHER_VANES
                .get(de.joernott.yacc.core.vane.VaneShapes.Figure.ROOSTER.ordinal())
                .get()
                .defaultBlockState()
                .setValue(de.joernott.yacc.block.WeatherVaneBlock.FACING, Direction.EAST);
        helper.setBlock(ROD.above(), rooster);
        var level = helper.getLevel();
        BlockPos pos = helper.absolutePos(ROD.above());
        var outline = level.getBlockState(pos).getShape(level, pos).bounds();
        var collision = level.getBlockState(pos).getCollisionShape(level, pos).bounds();
        helper.assertTrue(outline.getXsize() > 0.75, "The figure can't be clicked: " + outline);
        helper.assertTrue(collision.getXsize() < 0.2, "The figure has collision: " + collision);
        // The body of the rooster, on its north side (row 6, column 2 of its map: pixels 3 to 4, 9 to 10)
        net.minecraft.world.phys.Vec3 body =
                net.minecraft.world.phys.Vec3.atLowerCornerOf(pos).add(3.5 / 16, 9.5 / 16, 7.5 / 16);
        var slot = de.joernott.yacc.skin.SkinActions.slotAt(
                level, pos, new net.minecraft.world.phys.BlockHitResult(body, Direction.NORTH, pos, false));
        helper.assertTrue(
                slot.isPresent() && slot.get().id().equals(de.joernott.yacc.core.vane.VaneShapes.FIGURE),
                "Clicking the body doesn't hit the figure slot: " + slot);
        helper.succeed();
    }
}
