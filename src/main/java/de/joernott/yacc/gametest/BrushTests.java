package de.joernott.yacc.gametest;

import de.joernott.yacc.blockentity.CopycatBlockEntity;
import de.joernott.yacc.content.YaccBlocks;
import de.joernott.yacc.content.YaccItems;
import de.joernott.yacc.skin.Paintbrush;
import de.joernott.yacc.skin.Skin;
import de.joernott.yacc.skin.YaccInteractions;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/** GameTests of the paintbrush (sprint 24, concept review 0.7). */
public final class BrushTests {
    private static final BlockPos A = new BlockPos(0, 1, 0);
    private static final BlockPos B = new BlockPos(2, 1, 0);

    private BrushTests() {}

    /** B1, B2, P2: an unlinked roof is picked up and painted onto another, with items from the inventory. */
    public static void theBrushCopiesTheCamouflage(GameTestHelper helper) {
        CopycatBlockEntity source = place(helper, A, YaccBlocks.ROOF.get());
        source.setLinked(false, null);
        source.setSkin("slope", skin(Items.STONE).rotated());
        source.setSkin("back", skin(Items.BRICKS));
        CopycatBlockEntity target = place(helper, B, YaccBlocks.ROOF.get());
        target.setSkin("slope", skin(Items.DIRT));
        Player player = player(helper, GameType.SURVIVAL);
        player.getInventory().setItem(10, new ItemStack(Items.STONE, 2));
        player.getInventory().setItem(11, new ItemStack(Items.BRICKS, 2));

        rightClick(helper, player, A);
        ItemStack brush = player.getMainHandItem();
        helper.assertTrue(
                !Paintbrush.read(brush, helper.getLevel().registryAccess()).isNeutral(), "The brush picked up nothing");
        leftClick(helper, player, B);
        helper.assertFalse(target.linked(), "The painted roof is linked");
        helper.assertTrue(target.skin("slope").item().is(Items.STONE), "The slope is not stone");
        helper.assertTrue(target.skin("slope").rotation() == 1, "The rotation was not copied");
        helper.assertTrue(target.skin("back").item().is(Items.BRICKS), "The back is not bricks");
        helper.assertTrue(count(player, Items.STONE) == 1 && count(player, Items.BRICKS) == 1, "Not one of each used");
        helper.assertTrue(count(player, Items.DIRT) == 1, "The dirt was not given back");
        helper.assertTrue(source.skin("slope").item().is(Items.STONE), "The source lost its skin");
        helper.succeed();
    }

    /** P3: without the items, the slots keep their skins. */
    public static void missingItemsLeaveTheSkins(GameTestHelper helper) {
        place(helper, A, YaccBlocks.ROOF.get()).setSkin("slope", skin(Items.STONE));
        CopycatBlockEntity target = place(helper, B, YaccBlocks.ROOF.get());
        target.setSkin("slope", skin(Items.DIRT));
        Player player = player(helper, GameType.SURVIVAL);
        rightClick(helper, player, A);
        leftClick(helper, player, B);
        helper.assertTrue(target.skin("slope").item().is(Items.DIRT), "The slope lost its skin without stone");
        helper.assertTrue(count(player, Items.DIRT) == 0, "The dirt was given back");
        helper.succeed();
    }

    /** P4, I2: the neutral brush paints the camouflage away; shift-right-click makes the brush neutral. */
    public static void theNeutralBrushRemovesTheCamouflage(GameTestHelper helper) {
        place(helper, A, YaccBlocks.ROOF.get()).setSkin("slope", skin(Items.STONE));
        CopycatBlockEntity target = place(helper, B, YaccBlocks.ROOF.get());
        target.setLinked(false, null);
        target.setSkin("slope", skin(Items.DIRT));
        target.setSkin("back", skin(Items.BRICKS).rotated());
        Player player = player(helper, GameType.SURVIVAL);
        rightClick(helper, player, A);
        player.setShiftKeyDown(true);
        rightClick(helper, player, A);
        player.setShiftKeyDown(false);
        helper.assertTrue(
                Paintbrush.read(player.getMainHandItem(), helper.getLevel().registryAccess()).isNeutral(),
                "Shift-right-click didn't clean the brush");
        leftClick(helper, player, B);
        helper.assertTrue(target.skinState().skins().isEmpty(), "Skins are left: " + target.skinState().skins());
        helper.assertTrue(target.linked(), "The cleaned roof is not linked");
        helper.assertTrue(count(player, Items.DIRT) == 1 && count(player, Items.BRICKS) == 1, "Skins not given back");
        helper.succeed();
    }

    /** B5: right-clicking an ordinary block loads it for all faces; the linked brush paints other kinds. */
    public static void theEyedropperTakesOrdinaryBlocks(GameTestHelper helper) {
        helper.setBlock(A, Blocks.STONE_BRICKS);
        CopycatBlockEntity target = place(helper, B, YaccBlocks.LIGHTNING_ROD.get());
        Player player = player(helper, GameType.CREATIVE);
        rightClick(helper, player, A);
        leftClick(helper, player, B);
        String first = target.slots().get(0).id();
        helper.assertTrue(target.skin(first).item().is(Items.STONE_BRICKS), "The rod is not stone bricks");
        helper.assertTrue(target.linked(), "The rod is not linked");
        helper.assertTrue(count(player, Items.STONE_BRICKS) == 0, "Creative mode gave items");
        helper.setBlock(A, Blocks.CHEST);
        helper.assertFalse(
                YaccInteractions.rightClick(player, helper.getLevel(), helper.absolutePos(A), InteractionHand.MAIN_HAND,
                        hit(helper, A)),
                "A chest was picked up");
        helper.succeed();
    }

    /** P6: sneaking fills the connected blocks of the same kind, not others. */
    public static void sneakingFillsTheConnectedBlocksOfTheKind(GameTestHelper helper) {
        helper.setBlock(new BlockPos(0, 1, 2), Blocks.BRICKS);
        place(helper, A, YaccBlocks.ROOF.get());
        place(helper, new BlockPos(1, 1, 0), YaccBlocks.SHINGLED_ROOF.get());
        place(helper, B, YaccBlocks.TOP_ROOF.get());
        CopycatBlockEntity filter = place(helper, new BlockPos(0, 1, 1), YaccBlocks.FILTER_BLOCK.get());
        Player player = player(helper, GameType.CREATIVE);
        rightClick(helper, player, new BlockPos(0, 1, 2));
        player.setShiftKeyDown(true);
        leftClick(helper, player, A);
        player.setShiftKeyDown(false);
        for (BlockPos pos : new BlockPos[] {A, new BlockPos(1, 1, 0), B}) {
            CopycatBlockEntity roof = (CopycatBlockEntity) TestCompat.blockEntity(helper, pos);
            helper.assertTrue(roof.skin(roof.slots().get(0).id()).item().is(Items.BRICKS), "Not painted: " + pos);
        }
        helper.assertTrue(filter.skinState().skins().isEmpty(), "The filter block was painted");
        helper.succeed();
    }

    /**
     * Sprint 35: the fill paints only blocks without a skin and passes the skinned ones; a plain left-click still
     * repaints a skinned block, and the clean brush cleans all of them.
     */
    public static void theFillLeavesSkinnedBlocksAlone(GameTestHelper helper) {
        BlockPos middle = new BlockPos(1, 1, 0);
        helper.setBlock(new BlockPos(0, 1, 2), Blocks.BRICKS);
        CopycatBlockEntity first = place(helper, A, YaccBlocks.ROOF.get());
        CopycatBlockEntity skinned = place(helper, middle, YaccBlocks.ROOF.get());
        CopycatBlockEntity last = place(helper, B, YaccBlocks.ROOF.get());
        first.setSkin("slope", skin(Items.STONE));
        skinned.setSkin("slope", skin(Items.STONE));
        Player player = player(helper, GameType.CREATIVE);
        rightClick(helper, player, new BlockPos(0, 1, 2));
        // The clicked block and the one behind it are skinned: only the bare one at the end is painted
        player.setShiftKeyDown(true);
        leftClick(helper, player, A);
        player.setShiftKeyDown(false);
        helper.assertTrue(first.skin("slope").item().is(Items.STONE), "The fill reskinned the clicked block");
        helper.assertTrue(skinned.skin("slope").item().is(Items.STONE), "The fill reskinned a skinned block");
        helper.assertTrue(last.skin("slope").item().is(Items.BRICKS), "The fill did not pass the skinned blocks");
        // A plain left-click still repaints
        leftClick(helper, player, A);
        helper.assertTrue(first.skin("slope").item().is(Items.BRICKS), "The brush did not repaint a skinned block");
        // The clean brush cleans all of them
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(YaccItems.PAINTBRUSH.get()));
        player.setShiftKeyDown(true);
        leftClick(helper, player, A);
        player.setShiftKeyDown(false);
        helper.assertTrue(first.isEmpty() && skinned.isEmpty() && last.isEmpty(), "The clean brush left a skin");
        helper.succeed();
    }

    /** P5: a brush in the off hand paints a placed block; a neutral one leaves it to the normal rules. */
    public static void theBrushInTheOffHandPaintsPlacedBlocks(GameTestHelper helper) {
        place(helper, A, YaccBlocks.ROOF.get()).setSkin("slope", skin(Items.BRICKS));
        Player player = player(helper, GameType.SURVIVAL);
        player.getInventory().setItem(10, new ItemStack(Items.BRICKS, 1));
        rightClick(helper, player, A);
        player.setItemInHand(InteractionHand.OFF_HAND, player.getMainHandItem());
        player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        Block roof = YaccBlocks.ROOF.get();
        helper.setBlock(B, roof.defaultBlockState());
        BlockPos pos = helper.absolutePos(B);
        roof.setPlacedBy(helper.getLevel(), pos, helper.getLevel().getBlockState(pos), player, new ItemStack(roof));
        CopycatBlockEntity placed = (CopycatBlockEntity) TestCompat.blockEntity(helper, B);
        helper.assertTrue(placed.skin("slope").item().is(Items.BRICKS), "The placed roof was not painted");
        helper.assertTrue(count(player, Items.BRICKS) == 0, "The bricks were not used");
        helper.succeed();
    }

    // --- helpers

    private static Skin skin(Item item) {
        return Skin.EMPTY.withItem(new ItemStack(item));
    }

    private static CopycatBlockEntity place(GameTestHelper helper, BlockPos pos, Block block) {
        helper.setBlock(pos, Blocks.AIR);
        helper.setBlock(pos, block.defaultBlockState());
        return (CopycatBlockEntity) TestCompat.blockEntity(helper, pos);
    }

    private static Player player(GameTestHelper helper, GameType type) {
        Player player = helper.makeMockPlayer(type);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(YaccItems.PAINTBRUSH.get()));
        return player;
    }

    private static BlockHitResult hit(GameTestHelper helper, BlockPos relative) {
        BlockPos pos = helper.absolutePos(relative);
        return new BlockHitResult(Vec3.atCenterOf(pos).add(0, 0.5, 0), Direction.UP, pos, false);
    }

    private static void rightClick(GameTestHelper helper, Player player, BlockPos relative) {
        helper.assertTrue(
                YaccInteractions.rightClick(
                        player, helper.getLevel(), helper.absolutePos(relative), InteractionHand.MAIN_HAND,
                        hit(helper, relative)),
                "The right-click was not handled at " + relative);
    }

    private static void leftClick(GameTestHelper helper, Player player, BlockPos relative) {
        BlockPos pos = helper.absolutePos(relative);
        helper.assertTrue(
                YaccInteractions.handlesLeftClick(player, helper.getLevel(), pos), "The left-click is not handled");
        Paintbrush.leftClick(helper.getLevel(), pos, player, player.getMainHandItem());
    }

    /** The number of items in the inventory and the off hand, without the brush. */
    private static int count(Player player, Item item) {
        int count = 0;
        for (int i = 0; i < 36; i++) {
            ItemStack stack = player.getInventory().getItem(i);
            if (stack.is(item)) {
                count += stack.getCount();
            }
        }
        ItemStack offhand = player.getOffhandItem();
        return offhand.is(item) ? count + offhand.getCount() : count;
    }
}
