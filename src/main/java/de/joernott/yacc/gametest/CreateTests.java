package de.joernott.yacc.gametest;

import de.joernott.yacc.blockentity.CopycatBlockEntity;
import de.joernott.yacc.content.YaccBlocks;
import de.joernott.yacc.content.YaccItems;
import de.joernott.yacc.skin.CreateCopycats;
import de.joernott.yacc.skin.Paintbrush;
import de.joernott.yacc.skin.Skin;
import de.joernott.yacc.skin.YaccInteractions;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/**
 * GameTests of the paintbrush with Create's copycats (sprint 25). They run only where Create is loaded (NeoForge
 * 1.21.1 with {@code -Pcreate}); elsewhere they pass without doing anything.
 */
public final class CreateTests {
    private static final BlockPos STEP = new BlockPos(0, 1, 0);
    private static final BlockPos ROOF = new BlockPos(2, 1, 0);

    private CreateTests() {}

    /** C2: the brush paints a Create copycat, picks its material up and cleans it again. */
    public static void theBrushPaintsCreateCopycats(GameTestHelper helper) {
        Block step = createBlock(helper, "copycat_step");
        if (step == null) {
            helper.succeed();
            return;
        }
        helper.setBlock(STEP, step.defaultBlockState());
        helper.setBlock(ROOF, YaccBlocks.ROOF.get().defaultBlockState());
        CopycatBlockEntity roof = (CopycatBlockEntity) TestCompat.blockEntity(helper, ROOF);
        roof.setSkin("slope", Skin.EMPTY.withItem(new ItemStack(Items.BRICKS)));
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(YaccItems.PAINTBRUSH.get()));
        player.getInventory().setItem(10, new ItemStack(Items.BRICKS, 1));
        var level = helper.getLevel();
        BlockPos step1 = helper.absolutePos(STEP);

        rightClick(helper, player, ROOF);
        helper.assertTrue(CreateCopycats.is(level, step1), "The Create copycat is not recognised");
        helper.assertTrue(YaccInteractions.handlesLeftClick(player, level, step1), "The left-click is not handled");
        Paintbrush.leftClick(level, step1, player, player.getMainHandItem());
        var picked = CreateCopycats.pickUp(level, step1);
        helper.assertTrue(
                picked.first().map(skin -> skin.item().is(Items.BRICKS)).orElse(false),
                "The copycat has no brick material");
        helper.assertTrue(player.getInventory().getItem(10).isEmpty(), "The bricks were not used");

        // Picking up from the copycat gives the bricks back to the brush
        Paintbrush.reset(level, player, player.getMainHandItem());
        rightClick(helper, player, STEP);
        helper.assertTrue(
                Paintbrush.read(player.getMainHandItem(), level.registryAccess())
                        .first()
                        .map(skin -> skin.item().is(Items.BRICKS))
                        .orElse(false),
                "The brush didn't pick up the bricks");

        // The clean brush removes the material and gives the bricks back
        Paintbrush.reset(level, player, player.getMainHandItem());
        Paintbrush.leftClick(level, step1, player, player.getMainHandItem());
        helper.assertTrue(CreateCopycats.pickUp(level, step1).isNeutral(), "The copycat kept its material");
        helper.assertTrue(player.getInventory().contains(new ItemStack(Items.BRICKS)), "The bricks were not given back");
        helper.succeed();
    }

    private static Block createBlock(GameTestHelper helper, String name) {
        var id = net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("create", name);
        return helper.getLevel()
                .registryAccess()
                .lookupOrThrow(Registries.BLOCK)
                .get(ResourceKey.create(Registries.BLOCK, id))
                .map(holder -> holder.value())
                .orElse(null);
    }

    private static void rightClick(GameTestHelper helper, Player player, BlockPos relative) {
        BlockPos pos = helper.absolutePos(relative);
        helper.assertTrue(
                YaccInteractions.rightClick(
                        player,
                        helper.getLevel(),
                        pos,
                        InteractionHand.MAIN_HAND,
                        new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false)),
                "The right-click was not handled at " + relative);
    }
}
