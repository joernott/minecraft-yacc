package de.joernott.yacc.gametest;

import de.joernott.yacc.Yacc;
import de.joernott.yacc.block.RoofBlock;
import de.joernott.yacc.block.RoofCornerState;
import de.joernott.yacc.blockentity.CopycatBlockEntity;
import de.joernott.yacc.content.YaccBlocks;
import de.joernott.yacc.skin.SkinActions;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** GameTests of the 45° roof (sprint 3). */
public final class RoofTests {
    private static final BlockPos CENTER = new BlockPos(3, 1, 3);

    private RoofTests() {}

    public static void outerCornersFormLikeStairs(GameTestHelper helper) {
        place(helper, CENTER, Direction.NORTH, Half.BOTTOM);
        // The roof behind (north) faces west, counterclockwise of north: outer left
        place(helper, CENTER.north(), Direction.WEST, Half.BOTTOM);
        assertCorner(helper, CENTER, RoofCornerState.OUTER_LEFT);
        place(helper, CENTER.north(), Direction.EAST, Half.BOTTOM);
        assertCorner(helper, CENTER, RoofCornerState.OUTER_RIGHT);
        helper.succeed();
    }

    public static void innerCornersFormLikeStairs(GameTestHelper helper) {
        place(helper, CENTER, Direction.NORTH, Half.BOTTOM);
        // The roof in front (south) faces west: inner left
        place(helper, CENTER.south(), Direction.WEST, Half.BOTTOM);
        assertCorner(helper, CENTER, RoofCornerState.INNER_LEFT);
        place(helper, CENTER.south(), Direction.EAST, Half.BOTTOM);
        assertCorner(helper, CENTER, RoofCornerState.INNER_RIGHT);
        helper.succeed();
    }

    public static void roofsOfDifferentHalvesDontJoin(GameTestHelper helper) {
        place(helper, CENTER, Direction.NORTH, Half.BOTTOM);
        place(helper, CENTER.north(), Direction.WEST, Half.TOP);
        assertCorner(helper, CENTER, RoofCornerState.STRAIGHT);
        place(helper, CENTER.south(), Direction.WEST, Half.TOP);
        assertCorner(helper, CENTER, RoofCornerState.STRAIGHT);
        helper.succeed();
    }

    public static void aRoofInARowStaysStraight(GameTestHelper helper) {
        place(helper, CENTER.west(), Direction.NORTH, Half.BOTTOM);
        place(helper, CENTER, Direction.NORTH, Half.BOTTOM);
        place(helper, CENTER.east(), Direction.NORTH, Half.BOTTOM);
        place(helper, CENTER.north(), Direction.NORTH, Half.BOTTOM);
        assertCorner(helper, CENTER, RoofCornerState.STRAIGHT);
        helper.succeed();
    }

    public static void shapeFollowsFacingAndHalf(GameTestHelper helper) {
        place(helper, CENTER, Direction.NORTH, Half.BOTTOM);
        VoxelShape bottom = shape(helper, CENTER);
        // High at the north side, low at the south side: the steps of a stair (sprint 36)
        helper.assertTrue(bottom.bounds().maxY == 1 && bottom.bounds().minY == 0, "Bounds " + bottom.bounds());
        helper.assertTrue(
                topAt(bottom, 0.5, 0.05) > 0.8 && topAt(bottom, 0.5, 0.95) < 0.6,
                "Not high in the north: " + topAt(bottom, 0.5, 0.05) + " / " + topAt(bottom, 0.5, 0.95));
        place(helper, CENTER, Direction.NORTH, Half.TOP);
        VoxelShape top = shape(helper, CENTER);
        // Upside down: the full face is at the top
        helper.assertTrue(
                bottomAt(top, 0.5, 0.95) > 0.4 && bottomAt(top, 0.5, 0.05) < 0.2,
                "Not upside down: " + bottomAt(top, 0.5, 0.05) + " / " + bottomAt(top, 0.5, 0.95));
        helper.succeed();
    }

    public static void roofsCanBeWaterlogged(GameTestHelper helper) {
        helper.setBlock(CENTER, state(Direction.NORTH, Half.BOTTOM).setValue(RoofBlock.WATERLOGGED, true));
        helper.assertTrue(
                helper.getLevel().getFluidState(helper.absolutePos(CENTER)).is(Fluids.WATER), "No water in the roof");
        helper.succeed();
    }

    /** Sprint 21: a lantern hangs from the anchor of an upside-down roof; the anchor of a roof reaches its top. */
    public static void lampsHangFromTheAnchor(GameTestHelper helper) {
        helper.setBlock(CENTER, state(Direction.NORTH, Half.TOP).setValue(RoofBlock.ANCHOR, true));
        BlockState lantern = net.minecraft.world.level.block.Blocks.LANTERN.defaultBlockState()
                .setValue(net.minecraft.world.level.block.LanternBlock.HANGING, true);
        helper.assertTrue(
                lantern.canSurvive(helper.getLevel(), helper.absolutePos(CENTER.below())),
                "A lantern can't hang from the anchor");
        helper.setBlock(CENTER, state(Direction.NORTH, Half.TOP));
        helper.assertFalse(
                lantern.canSurvive(helper.getLevel(), helper.absolutePos(CENTER.below())),
                "A lantern hangs from a roof without anchor");
        helper.setBlock(CENTER, state(Direction.NORTH, Half.BOTTOM).setValue(RoofBlock.ANCHOR, true));
        var shape = helper.getBlockState(CENTER).getCollisionShape(helper.getLevel(), helper.absolutePos(CENTER));
        helper.assertTrue(shape.max(Direction.Axis.Y) == 1.0, "The anchor doesn't reach the top of the block");
        helper.succeed();
    }

    public static void theSlopeOfARoofTakesTheSlopeSkin(GameTestHelper helper) {
        place(helper, CENTER, Direction.NORTH, Half.BOTTOM);
        BlockPos pos = helper.absolutePos(CENTER);
        CopycatBlockEntity entity = (CopycatBlockEntity) TestCompat.blockEntity(helper, CENTER);
        helper.assertTrue(entity.slots().size() == 6, "A roof has not six skins (sprints 17, 21)");
        BlockHitResult slope =
                new BlockHitResult(Vec3.atLowerCornerOf(pos).add(0.5, 0.5, 0.5), Direction.UP, pos, false);
        BlockHitResult back = new BlockHitResult(Vec3.atLowerCornerOf(pos).add(0.5, 0.5, 0), Direction.NORTH, pos, false);
        BlockHitResult under = new BlockHitResult(Vec3.atLowerCornerOf(pos).add(0.5, 0, 0.5), Direction.DOWN, pos, false);
        helper.assertTrue(slot(helper, pos, slope).equals("slope"), "slope: " + slot(helper, pos, slope));
        helper.assertTrue(slot(helper, pos, back).equals("back"), "back: " + slot(helper, pos, back));
        BlockHitResult left = new BlockHitResult(Vec3.atLowerCornerOf(pos).add(0, 0.2, 0.5), Direction.WEST, pos, false);
        helper.assertTrue(slot(helper, pos, left).equals("left"), "left: " + slot(helper, pos, left));
        helper.assertTrue(slot(helper, pos, under).equals("bottom"), "bottom: " + slot(helper, pos, under));
        helper.succeed();
    }

    public static void roofRecipesExist(GameTestHelper helper) {
                helper.assertTrue(TestCompat.hasRecipe(helper, "roof_from_granite_alloy"), "granite alloy");
        helper.assertTrue(TestCompat.hasRecipe(helper, "roof_from_stone_alloy"), "stone alloy");
        helper.assertTrue(
                TestCompat.hasRecipe(helper, "roof_from_andesite_alloy")
                        == de.joernott.yacc.platform.Platform.INSTANCE.isModLoaded("create"),
                "andesite alloy without Create");
        helper.succeed();
    }

    public static void windowRoofHasAGlassSkin(GameTestHelper helper) {
        helper.setBlock(CENTER, YaccBlocks.WINDOW_ROOF.get().defaultBlockState());
        CopycatBlockEntity entity = (CopycatBlockEntity) TestCompat.blockEntity(helper, CENTER);
        helper.assertTrue(entity.slots().size() == 6, "A window roof has not six skins (sprint 17)");
        helper.assertTrue(entity.canPlaceItem(5, new net.minecraft.world.item.ItemStack(
                net.minecraft.world.item.Items.GLASS_PANE)), "The glass slot does not accept a pane");
        helper.assertFalse(entity.canPlaceItem(0, new net.minecraft.world.item.ItemStack(
                net.minecraft.world.item.Items.GLASS_PANE)), "The slope accepts a pane");
        BlockPos pos = helper.absolutePos(CENTER);
        BlockHitResult window =
                new BlockHitResult(Vec3.atLowerCornerOf(pos).add(0.5, 0.5, 0.5), Direction.UP, pos, false);
        helper.assertTrue(slot(helper, pos, window).equals("glass"), "window: " + slot(helper, pos, window));
        helper.succeed();
    }

    /**
     * Task 13.12: glowstone on the underside of a roof lights the space below it. The roof kept the light inside, and
     * only light around its sides reached the ground, two levels darker.
     */
    public static void aGlowingUndersideLightsTheSpaceBelow(GameTestHelper helper) {
        BlockPos roof = new BlockPos(2, 4, 2);
        helper.setBlock(roof, YaccBlocks.ROOF.get());
        CopycatBlockEntity entity = (CopycatBlockEntity) TestCompat.blockEntity(helper, roof);
        for (var slot : entity.slots()) {
            var item = slot.id().equals("bottom")
                    ? net.minecraft.world.item.Items.GLOWSTONE
                    : net.minecraft.world.item.Items.STONE;
            entity.setSkin(slot.id(), de.joernott.yacc.skin.Skin.EMPTY.withItem(new net.minecraft.world.item.ItemStack(item)));
        }
        BlockPos below = helper.absolutePos(roof.below(2));
        TestCompat.succeedWithinSeconds(
                helper,
                10,
                () -> helper.getLevel().getBrightness(net.minecraft.world.level.LightLayer.BLOCK, below) >= 13,
                () -> "Light two blocks below the glowing roof: "
                        + helper.getLevel().getBrightness(net.minecraft.world.level.LightLayer.BLOCK, below));
    }

    public static void lightFallsThroughTheWindow(GameTestHelper helper) {
        helper.setBlock(CENTER, YaccBlocks.WINDOW_ROOF.get().defaultBlockState());
        // A roof with opaque skins (task 13.12: empty slots are see-through and let light through)
        helper.setBlock(CENTER.east(), state(Direction.NORTH, Half.BOTTOM).setValue(de.joernott.yacc.block.CopycatBlock.CLEAR, false));
        BlockPos window = helper.absolutePos(CENTER);
        BlockPos roof = helper.absolutePos(CENTER.east());
        var level = helper.getLevel();
        helper.assertFalse(
                net.minecraft.world.level.block.Block.isFaceFull(
                        TestCompat.occlusionShape(helper.getBlockState(CENTER), level, window), Direction.DOWN),
                "The window roof blocks the light downwards");
        helper.assertTrue(
                net.minecraft.world.level.block.Block.isFaceFull(
                        TestCompat.occlusionShape(helper.getBlockState(CENTER.east()), level, roof), Direction.DOWN),
                "The roof lets light through");
        // But it is as solid as a roof
        helper.assertTrue(
                shape(helper, CENTER).bounds().equals(shape(helper, CENTER.east()).bounds()), "Not as solid as a roof");
        helper.succeed();
    }

    public static void windowRoofsJoinRoofsButStayStraight(GameTestHelper helper) {
        place(helper, CENTER, Direction.NORTH, Half.BOTTOM);
        helper.setBlock(CENTER.north(), YaccBlocks.WINDOW_ROOF.get().defaultBlockState()
                .setValue(RoofBlock.FACING, Direction.WEST));
        assertCorner(helper, CENTER, RoofCornerState.OUTER_LEFT);
        helper.setBlock(CENTER, YaccBlocks.WINDOW_ROOF.get().defaultBlockState());
        place(helper, CENTER.north(), Direction.WEST, Half.BOTTOM);
        assertCorner(helper, CENTER, RoofCornerState.STRAIGHT);
        helper.succeed();
    }

    /**
     * Sprint 37: a roof shows its slope upwards and to its low side, its back to its high side; towards the models of
     * other blocks it appears as the skin of that slot (NeoForge 1.21.1), so that connected textures continue on it.
     */
    public static void roofsAppearAsTheSkinTheyShow(GameTestHelper helper) {
        place(helper, CENTER, Direction.NORTH, Half.BOTTOM);
        BlockState state = helper.getBlockState(CENTER);
        RoofBlock roof = (RoofBlock) state.getBlock();
        var entity = (de.joernott.yacc.blockentity.CopycatBlockEntity) TestCompat.blockEntity(helper, CENTER);
        entity.setLinked(false, null);
        entity.setSkin("slope", de.joernott.yacc.skin.Skin.EMPTY.withItem(new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.BRICKS)));
        entity.setSkin("back", de.joernott.yacc.skin.Skin.EMPTY.withItem(new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.STONE)));
        String[][] expected = {
            {"UP", "slope"}, {"SOUTH", "slope"}, {"NORTH", "back"}, {"DOWN", "bottom"}, {"EAST", "right"}, {"WEST", "left"}
        };
        for (String[] pair : expected) {
            String slot = roof.slotFacing(state, Direction.valueOf(pair[0]));
            helper.assertTrue(pair[1].equals(slot), "The roof shows " + slot + " to " + pair[0]);
        }
        helper.assertTrue(roof.connectsTextures(), "Roofs don't connect textures");
        //? if neoforge && <1.21.11 {
        BlockPos pos = helper.absolutePos(CENTER);
        // Asked by the roof next to it
        place(helper, CENTER.east(), Direction.NORTH, Half.BOTTOM);
        helper.setBlock(CENTER.west(), net.minecraft.world.level.block.Blocks.BRICKS);
        state = helper.getBlockState(CENTER);
        BlockState asking = helper.getBlockState(CENTER.east());
        helper.assertTrue(
                state.getAppearance(helper.getLevel(), pos, Direction.UP, asking, pos.east()).is(net.minecraft.world.level.block.Blocks.BRICKS),
                "The roof does not appear as bricks from above");
        helper.assertTrue(
                state.getAppearance(helper.getLevel(), pos, Direction.NORTH, asking, pos.east()).is(net.minecraft.world.level.block.Blocks.STONE),
                "The roof does not appear as stone from behind");
        // A side without a skin: the roof itself
        helper.assertTrue(
                state.getAppearance(helper.getLevel(), pos, Direction.DOWN, asking, pos.east()) == state,
                "The bare bottom appears as another block");
        // Ordinary blocks next to the roof don't connect to it
        helper.assertTrue(
                state.getAppearance(helper.getLevel(), pos, Direction.UP, helper.getBlockState(CENTER.west()), pos.west()) == state,
                "The roof appears as its skin to an ordinary block");
        //?}
        helper.succeed();
    }

    private static String slot(GameTestHelper helper, BlockPos pos, BlockHitResult hit) {
        return SkinActions.slotAt(helper.getLevel(), pos, hit).map(s -> s.id()).orElse("none");
    }

    private static BlockState state(Direction facing, Half half) {
        return YaccBlocks.ROOF.get().defaultBlockState().setValue(RoofBlock.FACING, facing).setValue(RoofBlock.HALF, half);
    }

    /** Places a roof like setblock does: the neighbours update their corners, the placed roof keeps its state. */
    private static void place(GameTestHelper helper, BlockPos pos, Direction facing, Half half) {
        helper.setBlock(pos, state(facing, half));
    }

    private static void assertCorner(GameTestHelper helper, BlockPos pos, RoofCornerState expected) {
        var actual = RoofBlock.corner(helper.getBlockState(pos));
        helper.assertTrue(actual == expected.corner(), "Expected " + expected + " at " + pos + ", was " + actual);
    }

    private static VoxelShape shape(GameTestHelper helper, BlockPos pos) {
        return helper.getBlockState(pos)
                .getShape(helper.getLevel(), helper.absolutePos(pos), CollisionContext.empty());
    }

    /** The highest point of the shape above a point of the floor. */
    private static double topAt(VoxelShape shape, double x, double z) {
        return shape.toAabbs().stream()
                .filter(b -> b.minX <= x && x <= b.maxX && b.minZ <= z && z <= b.maxZ)
                .mapToDouble(b -> b.maxY)
                .max()
                .orElse(0);
    }

    /** The lowest point of the shape above a point of the floor. */
    private static double bottomAt(VoxelShape shape, double x, double z) {
        return shape.toAabbs().stream()
                .filter(b -> b.minX <= x && x <= b.maxX && b.minZ <= z && z <= b.maxZ)
                .mapToDouble(b -> b.minY)
                .min()
                .orElse(1);
    }
}
