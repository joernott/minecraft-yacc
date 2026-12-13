package de.joernott.yacc.gametest;

import de.joernott.yacc.Yacc;
import de.joernott.yacc.blockentity.CopycatBlockEntity;
import de.joernott.yacc.content.YaccBlocks;
import de.joernott.yacc.content.YaccItems;
import de.joernott.yacc.core.config.YaccConfig;
import de.joernott.yacc.core.skin.SkinSlot;
import de.joernott.yacc.skin.Skin;
import de.joernott.yacc.skin.SkinActions;
import de.joernott.yacc.skin.SkinRules;
import de.joernott.yacc.skin.YaccInteractions;
import java.io.IOException;
import java.io.StringReader;
import java.io.UncheckedIOException;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/** GameTests of the copycat framework (sprint 2), on the test cube. */
public final class SkinTests {
    private static final BlockPos CUBE = new BlockPos(1, 1, 1);

    private SkinTests() {}

    public static void fullBlocksAreAllowedAsSkins(GameTestHelper helper) {
        helper.assertTrue(SkinRules.isAllowed(Blocks.STONE, SkinSlot.Kind.NORMAL), "stone");
        helper.assertTrue(SkinRules.isAllowed(Blocks.OAK_LOG, SkinSlot.Kind.NORMAL), "oak log");
        helper.assertTrue(SkinRules.isAllowed(Blocks.GLOWSTONE, SkinSlot.Kind.NORMAL), "glowstone");
        helper.assertTrue(SkinRules.isAllowed(Blocks.GLASS, SkinSlot.Kind.GLASS), "glass");
        helper.assertFalse(SkinRules.isAllowed(Blocks.CHEST, SkinSlot.Kind.NORMAL), "chest has a block entity");
        helper.assertFalse(SkinRules.isAllowed(Blocks.OAK_SLAB, SkinSlot.Kind.NORMAL), "slab is not full");
        helper.assertFalse(SkinRules.isAllowed(Blocks.GLASS_PANE, SkinSlot.Kind.NORMAL), "pane in a normal slot");
        helper.assertTrue(SkinRules.isAllowed(Blocks.GLASS_PANE, SkinSlot.Kind.GLASS), "pane in a glass slot");
        helper.assertFalse(SkinRules.isAllowed(YaccBlocks.TEST_CUBE.get(), SkinSlot.Kind.NORMAL), "yacc block");
        helper.assertFalse(SkinRules.isAllowed(new ItemStack(Items.STICK), SkinSlot.Kind.NORMAL), "not a block");
        helper.succeed();
    }

    public static void configurationChangesTheAllowedSkins(GameTestHelper helper) {
        YaccConfig original = Yacc.config();
        try {
            Yacc.useConfig(config("skinBlacklist=minecraft:stone,#minecraft:logs\nskinWhitelist=oak_slab\n"));
            helper.assertFalse(SkinRules.isAllowed(Blocks.STONE, SkinSlot.Kind.NORMAL), "blacklisted stone");
            helper.assertFalse(SkinRules.isAllowed(Blocks.OAK_LOG, SkinSlot.Kind.NORMAL), "blacklisted tag");
            helper.assertTrue(SkinRules.isAllowed(Blocks.OAK_SLAB, SkinSlot.Kind.NORMAL), "whitelisted slab");
            helper.assertTrue(SkinRules.isAllowed(Blocks.DIRT, SkinSlot.Kind.NORMAL), "dirt");
        } finally {
            Yacc.useConfig(original);
        }
        helper.succeed();
    }

    public static void rightClickWithABlockAppliesTheSkinOfTheFace(GameTestHelper helper) {
        CopycatBlockEntity cube = placeCube(helper);
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.STONE, 3));
        BlockPos pos = helper.absolutePos(CUBE);
        // The cube faces north: the top face is the slot "up"
        BlockHitResult top = new BlockHitResult(Vec3.atCenterOf(pos).add(0, 0.5, 0), Direction.UP, pos, false);
        helper.assertTrue(
                SkinActions.applySkin(helper.getLevel(), pos, player, InteractionHand.MAIN_HAND, player.getMainHandItem(), top),
                "The skin was not applied");
        helper.assertTrue(cube.skin("up").item().is(Items.STONE), "The top has no stone skin");
        helper.assertTrue(player.getMainHandItem().getCount() == 2, "One stone was not used");
        // The same skin again: the block is placed normally instead
        helper.assertFalse(
                SkinActions.applySkin(helper.getLevel(), pos, player, InteractionHand.MAIN_HAND, player.getMainHandItem(), top),
                "The same skin was applied twice");
        // Sprint 35: another block does not replace the skin either; the click is used normally
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.DIRT));
        helper.assertFalse(
                SkinActions.applySkin(helper.getLevel(), pos, player, InteractionHand.MAIN_HAND, player.getMainHandItem(), top),
                "A skinned face was reskinned");
        helper.assertTrue(cube.skin("up").item().is(Items.STONE), "The top lost its stone skin");
        helper.assertTrue(player.getMainHandItem().getCount() == 1, "The dirt was used");
        // A bare face of the same block still takes a skin
        BlockHitResult side = new BlockHitResult(Vec3.atCenterOf(pos).add(0.5, 0, 0), Direction.EAST, pos, false);
        helper.assertTrue(
                SkinActions.applySkin(helper.getLevel(), pos, player, InteractionHand.MAIN_HAND, player.getMainHandItem(), side),
                "A bare face of a skinned block took no skin");
        // A chest is not allowed
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.CHEST));
        helper.assertFalse(
                SkinActions.applySkin(helper.getLevel(), pos, player, InteractionHand.MAIN_HAND, player.getMainHandItem(), top),
                "A chest was applied");
        helper.succeed();
    }

    /**
     * Task 13.12: a block hides the faces behind it only while all its skins are opaque and none glows; the state
     * shows it, because Minecraft remembers hidden faces per pair of states.
     */
    public static void clearSkinsHideNothing(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 2, 1);
        helper.setBlock(pos, de.joernott.yacc.content.YaccBlocks.ROOF.get());
        CopycatBlockEntity roof = (CopycatBlockEntity) TestCompat.blockEntity(helper, pos);
        helper.assertTrue(clear(helper, pos), "An empty roof hides the faces behind it");
        java.util.function.Consumer<net.minecraft.world.item.Item> skin = item -> {
            for (var slot : roof.slots()) {
                roof.setSkin(slot.id(), Skin.EMPTY.withItem(new ItemStack(item)));
            }
        };
        skin.accept(Items.STONE);
        helper.assertFalse(clear(helper, pos), "A stone roof is clear");
        helper.assertFalse(
                TestCompat.occlusionShape(helper.getBlockState(pos), helper.getLevel(), helper.absolutePos(pos)).isEmpty(),
                "A stone roof hides nothing");
        skin.accept(Items.GLASS);
        helper.assertTrue(clear(helper, pos), "A glass roof hides the faces behind it");
        helper.assertTrue(
                TestCompat.occlusionShape(helper.getBlockState(pos), helper.getLevel(), helper.absolutePos(pos)).isEmpty(),
                "A glass roof hides faces");
        skin.accept(Items.GLOWSTONE);
        helper.assertTrue(clear(helper, pos), "A glowing roof keeps its light inside");
        helper.succeed();
    }

    private static boolean clear(GameTestHelper helper, BlockPos pos) {
        return helper.getBlockState(pos).getValue(de.joernott.yacc.block.CopycatBlock.CLEAR);
    }

    /** Sprint 35: a right-click with a block leaves a skinned face alone, in creative mode too. */
    public static void rightClickLeavesASkinnedFaceAlone(GameTestHelper helper) {
        CopycatBlockEntity cube = placeCube(helper);
        cube.setSkin("up", Skin.EMPTY.withItem(new ItemStack(Items.BRICKS)));
        Player player = helper.makeMockPlayer(GameType.CREATIVE);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.STONE));
        BlockPos pos = helper.absolutePos(CUBE);
        BlockHitResult top = new BlockHitResult(Vec3.atCenterOf(pos).add(0, 0.5, 0), Direction.UP, pos, false);
        helper.assertFalse(
                SkinActions.applySkin(helper.getLevel(), pos, player, InteractionHand.MAIN_HAND, player.getMainHandItem(), top),
                "A skinned face was reskinned");
        helper.assertTrue(cube.skin("up").item().is(Items.BRICKS), "The top lost its bricks");
        helper.assertTrue(player.getInventory().countItem(Items.BRICKS) == 0, "The bricks were given to the player");
        helper.succeed();
    }

    public static void slotsTurnWithTheBlock(GameTestHelper helper) {
        CopycatBlockEntity cube = placeCube(helper);
        BlockPos pos = helper.absolutePos(CUBE);
        helper.getLevel().setBlock(
                pos,
                helper.getLevel().getBlockState(pos).setValue(HorizontalDirectionalBlock.FACING, Direction.EAST),
                3);
        BlockHitResult east = new BlockHitResult(Vec3.atCenterOf(pos).add(0.5, 0, 0), Direction.EAST, pos, false);
        helper.assertTrue(
                SkinActions.slotAt(helper.getLevel(), pos, east).orElseThrow().id().equals("north"),
                "The front of a cube facing east is not its east side");
        helper.assertTrue(cube.slots().size() == 6, "The cube has not six slots");
        helper.succeed();
    }

    public static void texturesAndBlocksRotate(GameTestHelper helper) {
        CopycatBlockEntity cube = placeCube(helper);
        BlockPos pos = helper.absolutePos(CUBE);
        cube.setSkin("up", Skin.EMPTY.withItem(new ItemStack(Items.OAK_LOG)));
        BlockHitResult top = new BlockHitResult(Vec3.atCenterOf(pos).add(0, 0.5, 0), Direction.UP, pos, false);
        SkinActions.rotateTexture(helper.getLevel(), pos, top);
        SkinActions.rotateTexture(helper.getLevel(), pos, top);
        helper.assertTrue(cube.skin("up").rotation() == 2, "The texture was not rotated twice");
        Direction before = helper.getLevel().getBlockState(pos).getValue(HorizontalDirectionalBlock.FACING);
        SkinActions.rotateBlock(helper.getLevel(), pos);
        Direction after = helper.getLevel().getBlockState(pos).getValue(HorizontalDirectionalBlock.FACING);
        helper.assertTrue(after == before.getClockWise(), "The block was not turned");
        helper.assertTrue(
                ((CopycatBlockEntity) helper.getLevel().getBlockEntity(pos)).skin("up").rotation() == 2,
                "Turning the block lost the skins");
        helper.succeed();
    }

    public static void wrenchesRotate(GameTestHelper helper) {
        CopycatBlockEntity cube = placeCube(helper);
        BlockPos pos = helper.absolutePos(CUBE);
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(YaccItems.WRENCH.get()));
        BlockHitResult top = new BlockHitResult(Vec3.atCenterOf(pos).add(0, 0.5, 0), Direction.UP, pos, false);
        helper.assertTrue(
                YaccInteractions.rightClick(player, helper.getLevel(), pos, InteractionHand.MAIN_HAND, top),
                "The wrench was not used");
        helper.assertTrue(cube.skin("up").rotation() == 1, "The wrench didn't rotate the texture");
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.STICK));
        helper.assertFalse(
                YaccInteractions.rightClick(player, helper.getLevel(), pos, InteractionHand.MAIN_HAND, top),
                "A stick works like a wrench");
        helper.succeed();
    }

    public static void brokenBlockDropsItsSkins(GameTestHelper helper) {
        CopycatBlockEntity cube = placeCube(helper);
        cube.setSkin("north", Skin.EMPTY.withItem(new ItemStack(Items.BRICKS)));
        cube.setSkin("up", Skin.EMPTY.withItem(new ItemStack(Items.DIRT)));
        helper.destroyBlock(CUBE);
        helper.assertItemEntityPresent(Items.BRICKS, CUBE, 2);
        helper.assertItemEntityPresent(Items.DIRT, CUBE, 2);
        helper.succeed();
    }

    public static void dialogOnlyAcceptsAllowedSkins(GameTestHelper helper) {
        CopycatBlockEntity cube = placeCube(helper);
        helper.assertTrue(cube.canPlaceItem(0, new ItemStack(Items.STONE)), "stone");
        helper.assertFalse(cube.canPlaceItem(0, new ItemStack(Items.CHEST)), "chest");
        helper.assertFalse(cube.canPlaceItem(6, new ItemStack(Items.STONE)), "slot 6 of six slots");
        helper.assertTrue(cube.getMaxStackSize() == 1, "more than one item per slot");
        cube.setItem(1, new ItemStack(Items.STONE, 5));
        helper.assertTrue(cube.getItem(1).getCount() == 1, "a slot holds more than one item");
        helper.succeed();
    }

    public static void skinsAreSaved(GameTestHelper helper) {
        CopycatBlockEntity cube = placeCube(helper);
        cube.setSkin("west", new Skin(new ItemStack(Items.OAK_LOG), 3, true));
        var tag = cube.saveWithoutMetadata(helper.getLevel().registryAccess());
        CopycatBlockEntity copy = new CopycatBlockEntity(cube.getBlockPos(), cube.getBlockState());
        TestCompat.load(copy, tag, helper);
        Skin skin = copy.skin("west");
        helper.assertTrue(skin.item().is(Items.OAK_LOG) && skin.rotation() == 3 && skin.alternate(), "lost: " + skin);
        helper.succeed();
    }

    public static void glowingSkinsEmitLight(GameTestHelper helper) {
        CopycatBlockEntity cube = placeCube(helper);
        cube.setSkin("up", Skin.EMPTY.withItem(new ItemStack(Items.GLOWSTONE)));
        BlockPos above = helper.absolutePos(CUBE.above());
        TestCompat.succeedWithinSeconds(
                helper,
                10,
                () -> helper.getLevel().getBrightness(LightLayer.BLOCK, above) == 14,
                () -> "Block light above the cube: " + helper.getLevel().getBrightness(LightLayer.BLOCK, above));
    }

    public static void alloyAndWrenchRecipesExist(GameTestHelper helper) {
        //? if <1.21.9 {
        var recipes = java.util.List.of(
                "granite_alloy", "stone_alloy", "wrench", "paintbrush", "copper_nugget", "copper_ingot_from_nuggets");
        //?} else {
        /*// Since 1.21.9 the copper nugget and its recipes are Minecraft's
        var recipes = java.util.List.of("granite_alloy", "stone_alloy", "wrench", "paintbrush");
        *///?}
        for (String recipe : recipes) {
            helper.assertTrue(
                    TestCompat.hasRecipe(helper, recipe),
                    "Recipe yacc:" + recipe + " is missing");
        }
        helper.assertTrue(
                new ItemStack(YaccItems.COPPER_NUGGET.get())
                        .is(net.minecraft.tags.TagKey.create(
                                net.minecraft.core.registries.Registries.ITEM,
                                net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("c", "nuggets/copper"))),
                "The copper nugget is not in c:nuggets/copper");
        helper.assertTrue(
                new ItemStack(YaccItems.WRENCH.get()).is(de.joernott.yacc.content.YaccTags.WRENCHES),
                "The wrench is not in c:tools/wrench");
        helper.succeed();
    }

    /** Sprint 17: a new block is linked, the skin of the first slot covers all its faces. */
    public static void aLinkedBlockShowsTheFirstSkinEverywhere(GameTestHelper helper) {
        CopycatBlockEntity cube = placeLinkedCube(helper);
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.STONE, 2));
        BlockPos pos = helper.absolutePos(CUBE);
        BlockHitResult top = new BlockHitResult(Vec3.atCenterOf(pos).add(0, 0.5, 0), Direction.UP, pos, false);
        helper.assertTrue(
                SkinActions.applySkin(helper.getLevel(), pos, player, InteractionHand.MAIN_HAND, player.getMainHandItem(), top),
                "The skin was not applied");
        String first = cube.slots().get(0).id();
        helper.assertTrue(cube.skin(first).item().is(Items.STONE), "The first slot has no stone skin");
        helper.assertTrue(cube.skin("up").isEmpty(), "The top holds an item of its own");
        helper.assertTrue(player.getMainHandItem().getCount() == 1, "Not exactly one stone was used");
        helper.assertTrue(cube.skins().size() == 6, "Not all six faces show the skin: " + cube.skins().keySet());
        helper.assertTrue(cube.inactive(1) && !cube.inactive(0), "The other slots are not greyed out");
        helper.succeed();
    }

    /** Sprint 17: switching the link on gives the skins of the other slots back (decision S3). */
    public static void linkingGivesTheOtherSkinsBack(GameTestHelper helper) {
        CopycatBlockEntity cube = placeCube(helper);
        String first = cube.slots().get(0).id();
        cube.setSkin(first, Skin.EMPTY.withItem(new ItemStack(Items.STONE)));
        cube.setSkin("up", Skin.EMPTY.withItem(new ItemStack(Items.DIRT)));
        helper.assertTrue(cube.shown("up").item().is(Items.DIRT), "The top doesn't show its own skin");
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        cube.setLinked(true, player);
        helper.assertTrue(cube.skin("up").isEmpty(), "The top still holds its skin");
        helper.assertTrue(cube.shown("up").item().is(Items.STONE), "The top doesn't show the first skin");
        helper.assertTrue(player.getInventory().contains(new ItemStack(Items.DIRT)), "The dirt was not given back");
        cube.setLinked(false, player);
        helper.assertTrue(cube.shown("up").isEmpty(), "Unlinked, the top shows a skin without an item");
        helper.succeed();
    }

    /** Sprint 17: blocks of 0.5.0 load unlinked; the new slots show the skins of the old ones (decision S5). */
    public static void blocksOfOlderVersionsKeepTheirLook(GameTestHelper helper) {
        helper.setBlock(CUBE, YaccBlocks.ROOF.get().defaultBlockState());
        CopycatBlockEntity roof = (CopycatBlockEntity) TestCompat.blockEntity(helper, CUBE);
        var registries = helper.getLevel().registryAccess();
        net.minecraft.nbt.CompoundTag skins = new net.minecraft.nbt.CompoundTag();
        skins.put("slope", Skin.EMPTY.withItem(new ItemStack(Items.STONE)).save(registries));
        skins.put("side", Skin.EMPTY.withItem(new ItemStack(Items.BRICKS)).save(registries));
        net.minecraft.nbt.CompoundTag tag = new net.minecraft.nbt.CompoundTag();
        tag.put("skins", skins);
        TestCompat.load(roof, tag, helper);
        helper.assertFalse(roof.linked(), "An old roof was loaded linked");
        helper.assertTrue(roof.skin("back").item().is(Items.BRICKS), "The side skin didn't move to the back");
        helper.assertTrue(roof.skin("left").isEmpty() && roof.shown("left").item().is(Items.BRICKS),
                "The left wall doesn't show the side skin");
        helper.assertTrue(roof.shown("slope").item().is(Items.STONE), "The slope lost its skin");
        // An own skin for the left wall ends the following
        roof.setSkin("left", Skin.EMPTY.withItem(new ItemStack(Items.DIRT)));
        roof.setSkin("left", Skin.EMPTY);
        helper.assertTrue(roof.shown("left").isEmpty(), "The left wall still follows the back");
        helper.succeed();
    }

    /** Places a yacc block at CUBE like a player with these items would (sprint 18). */
    private static CopycatBlockEntity placeBy(GameTestHelper helper, Player player, net.minecraft.world.level.block.Block block) {
        helper.setBlock(CUBE, Blocks.AIR);
        helper.setBlock(CUBE, block.defaultBlockState());
        BlockPos pos = helper.absolutePos(CUBE);
        block.setPlacedBy(helper.getLevel(), pos, helper.getLevel().getBlockState(pos), player, new ItemStack(block));
        return (CopycatBlockEntity) TestCompat.blockEntity(helper, CUBE);
    }

    /** Sprint 18: the block in the off hand becomes the skin; the inventory is used first (decisions O1, O2). */
    public static void theOffHandBlockBecomesTheSkin(GameTestHelper helper) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(Items.STONE, 3));
        player.getInventory().setItem(20, new ItemStack(Items.STONE, 2));
        player.getInventory().setItem(3, new ItemStack(Items.STONE, 2));
        CopycatBlockEntity roof = placeBy(helper, player, YaccBlocks.ROOF.get());
        helper.assertTrue(roof.skin("slope").item().is(Items.STONE), "The roof has no stone skin");
        helper.assertTrue(roof.linked(), "The roof is not linked");
        helper.assertTrue(player.getInventory().getItem(20).getCount() == 1, "The stone was not taken from slot 20");
        helper.assertTrue(player.getInventory().getItem(3).getCount() == 2, "The hotbar was used before slot 20");
        helper.assertTrue(player.getOffhandItem().getCount() == 3, "The off hand was used first");
        helper.succeed();
    }

    /** Sprint 18: only the off hand holds the block; not allowed blocks and creative mode (decisions O3, O4). */
    public static void theOffHandIsUsedLastAndOnlyForSkins(GameTestHelper helper) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(Items.STONE, 3));
        CopycatBlockEntity roof = placeBy(helper, player, YaccBlocks.ROOF.get());
        helper.assertTrue(roof.skin("slope").item().is(Items.STONE), "The roof has no stone skin");
        helper.assertTrue(player.getOffhandItem().getCount() == 2, "The off hand was not used");
        player.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(Items.CHEST, 1));
        roof = placeBy(helper, player, YaccBlocks.ROOF.get());
        helper.assertTrue(roof.skins().isEmpty(), "A chest became a skin");
        helper.assertTrue(player.getOffhandItem().getCount() == 1, "The chest was used");
        Player creative = helper.makeMockPlayer(GameType.CREATIVE);
        creative.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(Items.BRICKS, 1));
        roof = placeBy(helper, creative, YaccBlocks.ROOF.get());
        helper.assertTrue(roof.skin("slope").item().is(Items.BRICKS), "The roof has no brick skin in creative mode");
        helper.assertTrue(creative.getOffhandItem().getCount() == 1, "Bricks were used in creative mode");
        helper.succeed();
    }

    /** A test cube whose faces take their own skins (link off, sprint 17). */
    private static CopycatBlockEntity placeCube(GameTestHelper helper) {
        CopycatBlockEntity cube = placeLinkedCube(helper);
        cube.setLinked(false, null);
        return cube;
    }

    /** A new test cube: linked, the first skin covers all faces. */
    private static CopycatBlockEntity placeLinkedCube(GameTestHelper helper) {
        helper.setBlock(CUBE, YaccBlocks.TEST_CUBE.get().defaultBlockState());
        return (CopycatBlockEntity) TestCompat.blockEntity(helper, CUBE);
    }

    private static YaccConfig config(String text) {
        YaccConfig config = YaccConfig.defaults();
        try {
            config.read(new StringReader(text));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        return config;
    }
}
