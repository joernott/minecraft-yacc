package de.joernott.yacc.gametest;

import de.joernott.yacc.block.DoorBlock;
import de.joernott.yacc.block.DoorHingeStyleState;
import de.joernott.yacc.block.DoorEdgeState;
import de.joernott.yacc.block.DoorKnucklesState;
import de.joernott.yacc.block.DoorHingeBlock;
import de.joernott.yacc.block.DoorPartState;
import de.joernott.yacc.blockentity.CopycatBlockEntity;
import de.joernott.yacc.content.YaccBlocks;
import de.joernott.yacc.core.door.DoorShapes;
import de.joernott.yacc.door.DoorMotion;
import de.joernott.yacc.door.DoorWorld;
import de.joernott.yacc.skin.Skin;
import de.joernott.yacc.core.skin.SkinSlot;
import de.joernott.yacc.skin.SkinActions;
import de.joernott.yacc.skin.SkinRules;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/**
 * GameTests of the door structure (sprint 10, task 10.7). The mock player looks south, so new doors face north; seen
 * from their front, east is left and west is right.
 */
public final class DoorTests {
    /** The wall the first hinge is placed against, in the west of the door. */
    private static final BlockPos WALL = new BlockPos(1, 1, 3);

    private DoorTests() {}

    public static void extensionsNeedAHinge(GameTestHelper helper) {
        helper.setBlock(WALL, Blocks.STONE);
        helper.assertTrue(place(helper, extension(), WALL, Direction.EAST) == null, "An extension started a door");
        BlockState hinge = place(helper, hinge(), WALL, Direction.EAST);
        helper.assertTrue(hinge != null, "The hinge was not placed");
        helper.assertTrue(hinge.getValue(DoorBlock.FACING) == Direction.NORTH, "The door faces " + hinge);
        helper.assertTrue(
                hinge.getValue(DoorHingeBlock.HINGE) == DoorEdgeState.RIGHT, "The hinge is not at the wall: " + hinge);
        // Extensions join the door in its plane only, not on its front or back
        helper.assertTrue(place(helper, extension(), WALL.east(), Direction.NORTH) == null, "Placed on the front");
        helper.assertTrue(place(helper, extension(), WALL.east(), Direction.EAST) != null, "No extension in the plane");
        helper.assertTrue(place(helper, extension(), WALL.east(), Direction.UP) != null, "No extension above");
        DoorWorld.Door door = DoorWorld.find(helper.getLevel(), helper.absolutePos(WALL.east()));
        helper.assertTrue(door.structure().cells().size() == 3, "The door has " + door.structure().cells());
        helper.assertTrue(door.structure().canOpen(DoorWorld.maxSize()), "The door cannot open");
        helper.succeed();
    }

    /** Task 13.14: extensions in one line with the hinge along the axis show the knuckles, the others don't. */
    public static void extensionsInLineWithTheHingeShowItsKnuckles(GameTestHelper helper) {
        helper.setBlock(WALL, Blocks.STONE);
        BlockPos hinge = WALL.east();
        place(helper, hinge(), WALL, Direction.EAST);
        place(helper, extension(), hinge, Direction.UP);
        place(helper, extension(), hinge.above(), Direction.UP);
        place(helper, extension(), hinge, Direction.EAST);
        helper.assertTrue(
                knuckles(helper, hinge.above()) == DoorKnucklesState.RIGHT,
                "No knuckles above the hinge: " + helper.getBlockState(hinge.above()));
        helper.assertTrue(
                knuckles(helper, hinge.above(2)) == DoorKnucklesState.RIGHT,
                "No knuckles two blocks above the hinge: " + helper.getBlockState(hinge.above(2)));
        helper.assertTrue(
                knuckles(helper, hinge.east()) == DoorKnucklesState.NONE,
                "Knuckles beside the hinge: " + helper.getBlockState(hinge.east()));
        // Without the hinge, the line has no knuckles any more
        helper.setBlock(hinge, Blocks.AIR);
        helper.assertTrue(
                knuckles(helper, hinge.above(2)) == DoorKnucklesState.NONE,
                "Knuckles without a hinge: " + helper.getBlockState(hinge.above(2)));
        helper.succeed();
    }

    private static DoorKnucklesState knuckles(GameTestHelper helper, BlockPos pos) {
        return helper.getBlockState(pos).getValue(DoorBlock.KNUCKLES);
    }

    /** Task 11.8: an extension placed against the floor joins the door block next to it. */
    public static void extensionsJoinNeighbouringDoorBlocks(GameTestHelper helper) {
        helper.setBlock(WALL, Blocks.STONE);
        helper.setBlock(WALL.east(2).below(), Blocks.STONE);
        helper.setBlock(WALL.east(4).below(), Blocks.STONE);
        place(helper, hinge(), WALL, Direction.EAST);
        // No door block next to it
        helper.assertTrue(
                place(helper, extension(), WALL.east(4).below(), Direction.UP) == null,
                "An extension without a door next to it was placed");
        BlockState joined = place(helper, extension(), WALL.east(2).below(), Direction.UP);
        helper.assertTrue(
                joined != null && joined.getValue(DoorBlock.FACING) == Direction.NORTH,
                "The extension did not join the door: " + joined);
        DoorWorld.Door door = DoorWorld.find(helper.getLevel(), helper.absolutePos(WALL.east()));
        helper.assertTrue(door.structure().cells().size() == 2, "The door has " + door.structure().cells());
        helper.succeed();
    }

    /** Hinge – extension – hinge between two walls: a door that opens in the middle. */
    public static void hehHasTwoHinges(GameTestHelper helper) {
        BlockPos[] heh = heh(helper);
        BlockState second = helper.getBlockState(heh[2]);
        helper.assertTrue(second.getValue(DoorHingeBlock.HINGE) == DoorEdgeState.LEFT, "Second hinge: " + second);
        DoorWorld.Door door = DoorWorld.find(helper.getLevel(), helper.absolutePos(heh[1]));
        helper.assertTrue(door.structure().hinges().size() == 2, "Hinges: " + door.structure().hinges());
        helper.assertTrue(door.structure().canOpen(DoorWorld.maxSize()), "The door cannot open");
        helper.succeed();
    }

    public static void invalidHingesAreRefused(GameTestHelper helper) {
        helper.setBlock(WALL, Blocks.STONE);
        BlockPos first = WALL.east();
        place(helper, hinge(), WALL, Direction.EAST);
        place(helper, extension(), first, Direction.EAST);
        // A hinge at the top of a door with a hinge on its right side: not opposite
        helper.assertTrue(
                place(helper, hinge(), first.east(), Direction.UP) == null, "A hinge was placed on a neighbouring side");
        // A second hinge on the same side
        place(helper, extension(), first, Direction.UP);
        helper.assertTrue(
                place(helper, hinge(), first.above(), Direction.WEST) == null, "A second hinge on the right side");
        // An extension beyond the hinge takes the hinge off the edge of the door
        helper.assertTrue(
                place(helper, extension(), first.above(), Direction.WEST) == null,
                "An extension was placed beyond the hinge");
        helper.succeed();
    }

    public static void breakingHinges(GameTestHelper helper) {
        BlockPos[] heh = heh(helper);
        helper.setBlock(heh[0], Blocks.AIR);
        DoorWorld.Door door = DoorWorld.find(helper.getLevel(), helper.absolutePos(heh[1]));
        helper.assertTrue(door.structure().cells().size() == 2, "The door broke apart");
        helper.assertTrue(door.structure().canOpen(DoorWorld.maxSize()), "One hinge doesn't keep the door working");
        helper.setBlock(heh[2], Blocks.AIR);
        door = DoorWorld.find(helper.getLevel(), helper.absolutePos(heh[1]));
        helper.assertTrue(door.structure().hinges().isEmpty(), "Hinges are left");
        // A door without a hinge tells the player (task 10.6)
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        BlockPos pos = helper.absolutePos(heh[1]);
        InteractionResult result = helper.getBlockState(heh[1])
                .useWithoutItem(helper.getLevel(), player, new BlockHitResult(Vec3.atCenterOf(pos), Direction.NORTH, pos, false));
        helper.assertTrue(result.consumesAction(), "No feedback on a door without a hinge: " + result);
        // A new hinge at its edge makes it a door again
        helper.assertTrue(place(helper, hinge(), heh[1], Direction.EAST) != null, "No new hinge");
        door = DoorWorld.find(helper.getLevel(), pos);
        helper.assertTrue(door.structure().canOpen(DoorWorld.maxSize()), "The new hinge doesn't work");
        helper.succeed();
    }

    public static void joiningAndSplittingDoors(GameTestHelper helper) {
        BlockPos east = WALL.east(5);
        helper.setBlock(WALL, Blocks.STONE);
        helper.setBlock(east, Blocks.STONE);
        place(helper, hinge(), WALL, Direction.EAST);
        place(helper, extension(), WALL.east(), Direction.EAST);
        place(helper, hinge(), east, Direction.WEST);
        helper.assertTrue(
                DoorWorld.find(helper.getLevel(), helper.absolutePos(WALL.east())).structure().cells().size() == 2,
                "The doors are joined too early");
        // The extension in the gap joins both doors into one with two hinges
        helper.assertTrue(place(helper, extension(), WALL.east(2), Direction.EAST) != null, "Not joined");
        DoorWorld.Door joined = DoorWorld.find(helper.getLevel(), helper.absolutePos(WALL.east()));
        helper.assertTrue(joined.structure().cells().size() == 4, "Joined door: " + joined.structure().cells());
        helper.assertTrue(joined.structure().hinges().size() == 2, "Joined door: " + joined.structure().hinges());
        // Breaking a block in the middle splits it again, each part keeps its hinge
        helper.setBlock(WALL.east(3), Blocks.AIR);
        helper.assertTrue(
                DoorWorld.find(helper.getLevel(), helper.absolutePos(WALL.east(4))).structure().cells().size() == 1,
                "Not split");
        helper.succeed();
    }

    /** The dialog turns the whole door around its hinge, with the skins (task 10.5). */
    public static void turningTheWholeDoor(GameTestHelper helper) {
        helper.setBlock(WALL, Blocks.STONE);
        BlockPos hingePos = WALL.east();
        place(helper, hinge(), WALL, Direction.EAST);
        place(helper, extension(), hingePos, Direction.EAST);
        if (TestCompat.blockEntity(helper, hingePos.east()) instanceof CopycatBlockEntity entity) {
            entity.setSkin(DoorShapes.FRONT_SLOT, new Skin(new ItemStack(Blocks.OAK_PLANKS), 0, false));
        }
        // Blocked: no space south of the hinge
        helper.setBlock(hingePos.south(), Blocks.STONE);
        SkinActions.rotateBlock(helper.getLevel(), helper.absolutePos(hingePos.east()));
        helper.assertBlockPresent(YaccBlocks.DOOR_EXTENSION.get(), hingePos.east());
        helper.setBlock(hingePos.south(), Blocks.AIR);
        SkinActions.rotateBlock(helper.getLevel(), helper.absolutePos(hingePos.east()));
        helper.assertBlockNotPresent(YaccBlocks.DOOR_EXTENSION.get(), hingePos.east());
        helper.assertBlockPresent(YaccBlocks.DOOR_EXTENSION.get(), hingePos.south());
        BlockState turned = helper.getBlockState(hingePos.south());
        helper.assertTrue(turned.getValue(DoorBlock.FACING) == Direction.EAST, "Turned to " + turned);
        helper.assertTrue(
                helper.getBlockState(hingePos).getValue(DoorBlock.FACING) == Direction.EAST, "The hinge didn't turn");
        helper.assertTrue(
                TestCompat.blockEntity(helper, hingePos.south()) instanceof CopycatBlockEntity entity
                        && entity.skin(DoorShapes.FRONT_SLOT).item().is(Blocks.OAK_PLANKS.asItem()),
                "The skin was lost");
        helper.succeed();
    }

    /**
     * Sprint 18: a door block placed next to a door takes its skin, if the player has one item of it (decision O5);
     * a player without it gets a block without skin.
     */
    public static void doorBlocksTakeTheSkinOfTheirDoor(GameTestHelper helper) {
        helper.setBlock(WALL, Blocks.STONE);
        BlockPos hingePos = WALL.east();
        place(helper, hinge(), WALL, Direction.EAST);
        CopycatBlockEntity hinge = (CopycatBlockEntity) TestCompat.blockEntity(helper, hingePos);
        hinge.setSkin(DoorShapes.FRONT_SLOT, new Skin(new ItemStack(Blocks.OAK_PLANKS), 0, false));
        Player poor = helper.makeMockPlayer(GameType.SURVIVAL);
        BlockPos first = hingePos.east();
        place(helper, extension(), hingePos, Direction.EAST);
        extension().setPlacedBy(helper.getLevel(), helper.absolutePos(first), helper.getBlockState(first), poor,
                new ItemStack(extension()));
        helper.assertTrue(
                ((CopycatBlockEntity) TestCompat.blockEntity(helper, first)).skins().isEmpty(),
                "A skin was made from nothing");
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.getInventory().setItem(10, new ItemStack(Blocks.OAK_PLANKS, 2));
        BlockPos second = first.east();
        place(helper, extension(), first, Direction.EAST);
        extension().setPlacedBy(helper.getLevel(), helper.absolutePos(second), helper.getBlockState(second), player,
                new ItemStack(extension()));
        helper.assertTrue(
                ((CopycatBlockEntity) TestCompat.blockEntity(helper, second)).skin(DoorShapes.FRONT_SLOT).item()
                        .is(Blocks.OAK_PLANKS.asItem()),
                "The extension took no skin from its door");
        helper.succeed();
    }

    /**
     * Sprint 19: the hinge style is set for the whole door; new blocks take the style of their door; the hinges keep
     * their own skin while the block is linked.
     */
    public static void hingeStylesApplyToTheWholeDoor(GameTestHelper helper) {
        BlockPos hingePos = threeWide(helper);
        helper.assertTrue(
                helper.getBlockState(hingePos).getValue(DoorBlock.HINGE_STYLE) == DoorHingeStyleState.SMALL,
                "A new door has not the small hinges");
        DoorBlock.setHingeStyle(helper.getLevel(), helper.absolutePos(hingePos), DoorHingeStyleState.LARGE);
        for (BlockPos pos : java.util.List.of(hingePos, hingePos.east(), hingePos.east(2))) {
            helper.assertTrue(
                    DoorBlock.hingeStyle(helper.getLevel(), helper.absolutePos(pos)) == DoorHingeStyleState.LARGE,
                    "Not all blocks have the large hinges: " + pos);
        }
        // Sprint 39: only the hinge has the style in its block state
        helper.assertFalse(
                helper.getBlockState(hingePos.east()).hasProperty(DoorBlock.HINGE_STYLE),
                "An extension has a hinge style in its block state");
        BlockPos above = hingePos.east().above();
        place(helper, extension(), hingePos.east(), Direction.UP);
        extension().setPlacedBy(helper.getLevel(), helper.absolutePos(above), helper.getBlockState(above),
                helper.makeMockPlayer(GameType.CREATIVE), new ItemStack(extension()));
        helper.assertTrue(
                DoorBlock.hingeStyle(helper.getLevel(), helper.absolutePos(above)) == DoorHingeStyleState.LARGE,
                "A new block didn't take the style of its door");
        // An extension above the hinge shows the knuckles of its hinge, in the style of the door (the context)
        BlockPos overHinge = hingePos.above();
        place(helper, extension(), hingePos, Direction.UP);
        BlockState over = helper.getBlockState(overHinge);
        DoorBlock overBlock = (DoorBlock) over.getBlock();
        int context = overBlock.context(helper.getLevel(), helper.absolutePos(overHinge), over);
        helper.assertTrue(
                overBlock.shape(over, context).faces().size() > overBlock.shape(over).faces().size()
                        || !overBlock.shape(over, context).faces().equals(overBlock.shape(over).faces()),
                "The extension above the hinge does not show the large hinges");
        helper.assertTrue((context & DoorBlock.UPPER) != 0, "The extension above the hinge is in the bottom row");
        helper.assertTrue(
                helper.getBlockState(hingePos).getBlock().getStateDefinition().getPossibleStates().size() == 4608
                        && over.getBlock().getStateDefinition().getPossibleStates().size() == 1920,
                "The doors have other numbers of block states than 4608 and 1920");
        CopycatBlockEntity hinge = (CopycatBlockEntity) TestCompat.blockEntity(helper, hingePos);
        hinge.setSkin(DoorShapes.FRONT_SLOT, new Skin(new ItemStack(Blocks.OAK_PLANKS), 0, false));
        helper.assertTrue(hinge.linked() && hinge.shown(DoorShapes.HINGE_SLOT).isEmpty(),
                "The hinges show the skin of the door");
        helper.assertTrue(hinge.target(DoorShapes.HINGE_SLOT).equals(DoorShapes.HINGE_SLOT),
                "A click on the hinges changes the door");
        helper.succeed();
    }

    /** Sprint 11: a door three blocks wide with its hinge at the wall in the west, facing north. */
    private static BlockPos threeWide(GameTestHelper helper) {
        helper.setBlock(WALL, Blocks.STONE);
        BlockPos hingePos = WALL.east();
        place(helper, hinge(), WALL, Direction.EAST);
        place(helper, extension(), hingePos, Direction.EAST);
        place(helper, extension(), hingePos.east(), Direction.EAST);
        return hingePos;
    }

    private static void toggle(GameTestHelper helper, BlockPos pos) {
        DoorMotion.toggle(helper.getLevel(), helper.absolutePos(pos), helper.makeMockPlayer(GameType.SURVIVAL));
    }

    private static boolean isOpen(GameTestHelper helper, BlockPos pos) {
        BlockState state = helper.getBlockState(pos);
        return state.getBlock() instanceof DoorBlock && state.getValue(DoorBlock.OPEN);
    }

    private static AABB collision(GameTestHelper helper, BlockPos pos) {
        return helper.getBlockState(pos)
                .getCollisionShape(helper.getLevel(), helper.absolutePos(pos))
                .bounds();
    }

    /** Task 11.5: the open door stands in front of its hinge; its old place is free. */
    public static void openingAndClosingByHand(GameTestHelper helper) {
        BlockPos hingePos = threeWide(helper);
        toggle(helper, hingePos.east());
        // The door swings forwards (north) around its hinge in the west
        helper.assertTrue(isOpen(helper, hingePos), "The hinge is not open");
        helper.assertTrue(isOpen(helper, hingePos.north()), "No open block in front of the hinge");
        helper.assertTrue(isOpen(helper, hingePos.north(2)), "No open block two in front of the hinge");
        helper.assertBlockPresent(Blocks.AIR, hingePos.east());
        helper.assertBlockPresent(Blocks.AIR, hingePos.east(2));
        // The open panel lies at the west side of its blocks, from back to front
        AABB open = collision(helper, hingePos.north());
        helper.assertTrue(open.minX < 0.01 && open.maxX < 0.2 && open.minZ < 0.01 && open.maxZ > 0.99, "Open: " + open);
        toggle(helper, hingePos.north(2));
        helper.assertTrue(!isOpen(helper, hingePos) && !isOpen(helper, hingePos.east(2)), "Not closed");
        helper.assertBlockPresent(YaccBlocks.DOOR_EXTENSION.get(), hingePos.east(2));
        helper.assertBlockPresent(Blocks.AIR, hingePos.north());
        AABB closed = collision(helper, hingePos.east());
        helper.assertTrue(closed.minZ > 0.8 && closed.minX < 0.01 && closed.maxX > 0.99, "Closed: " + closed);
        helper.succeed();
    }

    /** Tasks 11.3 and 11.9: a door does not open into a block, but may pass blocks on its way. */
    public static void blockedDoorsStayClosed(GameTestHelper helper) {
        BlockPos hingePos = threeWide(helper);
        // A block in the space the door passes on its way is no obstacle (task 11.9)
        helper.setBlock(hingePos.north(2).east(), Blocks.STONE);
        // One at an open position is
        helper.setBlock(hingePos.north(2), Blocks.STONE);
        toggle(helper, hingePos.east());
        helper.assertTrue(!isOpen(helper, hingePos.east()), "The door opened into a block");
        helper.assertBlockPresent(YaccBlocks.DOOR_EXTENSION.get(), hingePos.east(2));
        helper.setBlock(hingePos.north(2), Blocks.AIR);
        toggle(helper, hingePos.east());
        helper.assertTrue(isOpen(helper, hingePos.north(2)), "The free door did not open");
        // Nor does it close into one
        helper.setBlock(hingePos.east(2), Blocks.STONE);
        toggle(helper, hingePos.north());
        helper.assertTrue(isOpen(helper, hingePos.north(2)), "The door closed into a block");
        helper.succeed();
    }

    /**
     * Task 11.9: an irregular door in a wall that follows its shape (W wall, D extension, H hinge, seen from the
     * front). Its top block passes the corner of the wall next to it on its way, which does not keep it from opening.
     *
     * <pre>
     * WWD
     * WDD
     * WD
     * WH
     * </pre>
     */
    public static void irregularDoorsOpenInsideWalls(GameTestHelper helper) {
        for (int y = 1; y <= 4; y++) {
            helper.setBlock(WALL.atY(y), Blocks.STONE);
        }
        BlockPos hingePos = WALL.east();
        place(helper, hinge(), WALL, Direction.EAST);
        place(helper, extension(), hingePos, Direction.UP);
        place(helper, extension(), hingePos.above(), Direction.UP);
        place(helper, extension(), hingePos.above(2), Direction.EAST);
        place(helper, extension(), hingePos.above(2).east(), Direction.UP);
        helper.setBlock(hingePos.above(3), Blocks.STONE);
        DoorWorld.Door door = DoorWorld.find(helper.getLevel(), helper.absolutePos(hingePos));
        helper.assertTrue(door.structure().cells().size() == 5, "The door has " + door.structure().cells());
        toggle(helper, hingePos);
        helper.assertTrue(isOpen(helper, hingePos.above(3).north()), "The irregular door did not open");
        toggle(helper, hingePos.above(3).north());
        helper.assertTrue(
                helper.getBlockState(hingePos.above(3).east()).getBlock() == extension()
                        && !isOpen(helper, hingePos.above(3).east()),
                "The irregular door did not close");
        helper.succeed();
    }

    /** Task 11.2: a redstone signal at any block opens the door; when it ends, the door closes. */
    public static void redstoneOpensAndCloses(GameTestHelper helper) {
        BlockPos hingePos = threeWide(helper);
        BlockPos power = hingePos.east(2).south();
        helper.setBlock(power, Blocks.REDSTONE_BLOCK);
        helper.assertTrue(isOpen(helper, hingePos.north(2)), "The signal did not open the door");
        helper.setBlock(power, Blocks.AIR);
        // The signal was at the closed position, which is empty now: the open door notices it within a moment
        helper.succeedWhen(() -> helper.assertTrue(
                helper.getBlockState(hingePos.east(2)).getBlock() instanceof DoorBlock && !isOpen(helper, hingePos),
                "The door did not close"));
    }

    /** Task 11.1: hinge – extension – hinge opens into two wings of 1.5 blocks; the middle block is split. */
    public static void hehSplitsTheMiddleBlock(GameTestHelper helper) {
        BlockPos[] heh = heh(helper);
        if (TestCompat.blockEntity(helper, heh[1]) instanceof CopycatBlockEntity entity) {
            entity.setSkin(DoorShapes.FRONT_SLOT, new Skin(new ItemStack(Blocks.OAK_PLANKS), 0, false));
        }
        toggle(helper, heh[1]);
        helper.assertBlockPresent(Blocks.AIR, heh[1]);
        BlockState west = helper.getBlockState(heh[0].north());
        BlockState east = helper.getBlockState(heh[2].north());
        // The east wing (hinge on the left, seen from the front) owns the split block, the west wing shows a copy
        helper.assertTrue(west.getValue(DoorBlock.PART) == DoorPartState.HALF_COPY, "West half: " + west);
        helper.assertTrue(east.getValue(DoorBlock.PART) == DoorPartState.HALF, "East half: " + east);
        AABB half = collision(helper, heh[2].north());
        helper.assertTrue(half.minZ > 0.45 && half.minX > 0.8, "The east half is " + half);
        for (BlockPos pos : new BlockPos[] {heh[0].north(), heh[2].north()}) {
            helper.assertTrue(
                    TestCompat.blockEntity(helper, pos) instanceof CopycatBlockEntity entity
                            && entity.skin(DoorShapes.FRONT_SLOT).item().is(Blocks.OAK_PLANKS.asItem()),
                    "No skin on the half at " + pos);
        }
        toggle(helper, heh[0].north());
        helper.assertBlockPresent(Blocks.AIR, heh[0].north());
        helper.assertBlockPresent(Blocks.AIR, heh[2].north());
        BlockState middle = helper.getBlockState(heh[1]);
        helper.assertTrue(
                middle.getBlock() == extension() && middle.getValue(DoorBlock.PART) == DoorPartState.FULL,
                "The middle block is " + middle);
        helper.assertTrue(
                TestCompat.blockEntity(helper, heh[1]) instanceof CopycatBlockEntity entity
                        && entity.skin(DoorShapes.FRONT_SLOT).item().is(Blocks.OAK_PLANKS.asItem()),
                "The middle block lost its skin");
        helper.succeed();
    }

    /** Task 11.6: a hinge at the top makes a garage door that swings up and lies in front of the top row. */
    public static void garageDoorsSwingUp(GameTestHelper helper) {
        BlockPos ceiling = new BlockPos(2, 4, 3);
        helper.setBlock(ceiling, Blocks.STONE);
        BlockState hingeState = place(helper, hinge(), ceiling, Direction.DOWN);
        helper.assertTrue(
                hingeState != null && hingeState.getValue(DoorHingeBlock.HINGE) == DoorEdgeState.TOP,
                "The hinge is not at the top: " + hingeState);
        place(helper, extension(), ceiling.below(), Direction.DOWN);
        toggle(helper, ceiling.below(2));
        helper.assertTrue(isOpen(helper, ceiling.below().north()), "The garage door did not swing up");
        helper.assertBlockPresent(Blocks.AIR, ceiling.below(2));
        AABB open = collision(helper, ceiling.below().north());
        helper.assertTrue(open.minY > 0.8 && open.maxZ > 0.99 && open.minZ < 0.01, "Open: " + open);
        helper.succeed();
    }

    /** Task 12.1: door blocks accept doors, trapdoors, panes and bars; other blocks don't. */
    public static void doorSlotsAcceptDoorSkins(GameTestHelper helper) {
        for (Block skin : new Block[] {Blocks.OAK_DOOR, Blocks.IRON_TRAPDOOR, Blocks.GLASS_PANE, Blocks.IRON_BARS}) {
            helper.assertTrue(SkinRules.isAllowed(skin, SkinSlot.Kind.DOOR), skin + " is no door skin");
            helper.assertFalse(SkinRules.isAllowed(skin, SkinSlot.Kind.NORMAL), skin + " is a roof skin");
        }
        helper.assertTrue(SkinRules.isAllowed(Blocks.OAK_PLANKS, SkinSlot.Kind.DOOR), "Full blocks are no door skins");
        helper.assertFalse(SkinRules.isAllowed(Blocks.OAK_FENCE, SkinSlot.Kind.DOOR), "Fences are door skins");
        helper.succeed();
    }

    /** Task 12.2: a door skin shows its lower half on the bottom row of the door and its upper half above. */
    public static void doorSkinsShowTheUpperHalfAbove(GameTestHelper helper) {
        helper.setBlock(WALL, Blocks.STONE);
        BlockPos hingePos = WALL.east();
        place(helper, hinge(), WALL, Direction.EAST);
        place(helper, extension(), hingePos, Direction.UP);
        BlockState lower = helper.getBlockState(hingePos);
        BlockState upper = helper.getBlockState(hingePos.above());
        boolean lowerUp = DoorBlock.upper(helper.getLevel(), helper.absolutePos(hingePos), lower);
        boolean upperUp = DoorBlock.upper(helper.getLevel(), helper.absolutePos(hingePos.above()), upper);
        helper.assertFalse(lowerUp, "The hinge is not at the bottom");
        helper.assertTrue(upperUp, "The extension above is at the bottom");
        Skin door = new Skin(new ItemStack(Blocks.OAK_DOOR), 0, false);
        Map<String, Skin> skins = Map.of(DoorShapes.FRONT_SLOT, door);
        helper.assertTrue(
                DoorBlock.displaySkins(lowerUp, skins).get(DoorShapes.FRONT_SLOT).blockState().getValue(
                                net.minecraft.world.level.block.DoorBlock.HALF)
                        == DoubleBlockHalf.LOWER,
                "The bottom row doesn't show the lower half");
        helper.assertTrue(
                DoorBlock.displaySkins(upperUp, skins).get(DoorShapes.FRONT_SLOT).blockState().getValue(
                                net.minecraft.world.level.block.DoorBlock.HALF)
                        == DoubleBlockHalf.UPPER,
                "The row above doesn't show the upper half");
        // Rotating cycles through the rotations of the lower half, then of the upper half
        Skin last = new Skin(new ItemStack(Blocks.OAK_DOOR), 3, false);
        helper.assertTrue(last.next().rotation() == 0 && last.next().alternate(), "No upper half after 4 rotations");
        Skin planks = new Skin(new ItemStack(Blocks.OAK_PLANKS), 3, false);
        helper.assertTrue(!planks.next().alternate(), "Rotating planks switched the texture");
        // Opening keeps the rows: the extension is still above the hinge
        toggle(helper, hingePos);
        BlockPos openAbove = helper.absolutePos(hingePos.above());
        helper.assertTrue(
                DoorBlock.upper(helper.getLevel(), openAbove, helper.getLevel().getBlockState(openAbove)),
                "Open: at the bottom");
        helper.succeed();
    }

    /** Builds hinge – extension – hinge between two stone walls east of {@link #WALL}. */
    private static BlockPos[] heh(GameTestHelper helper) {
        BlockPos[] heh = {WALL.east(), WALL.east(2), WALL.east(3)};
        helper.setBlock(WALL, Blocks.STONE);
        helper.setBlock(WALL.east(4), Blocks.STONE);
        place(helper, hinge(), WALL, Direction.EAST);
        place(helper, extension(), heh[0], Direction.EAST);
        helper.assertTrue(place(helper, hinge(), heh[1], Direction.EAST) != null, "No second hinge");
        return heh;
    }

    private static Block hinge() {
        return YaccBlocks.DOOR_HINGE.get();
    }

    private static Block extension() {
        return YaccBlocks.DOOR_EXTENSION.get();
    }

    /** Places the block like a player looking south who clicks the face of {@code against}; null if refused. */
    private static BlockState place(GameTestHelper helper, Block block, BlockPos against, Direction face) {
        Player player = helper.makeMockPlayer(GameType.CREATIVE);
        ItemStack stack = new ItemStack(block);
        player.setItemInHand(InteractionHand.MAIN_HAND, stack);
        BlockPos pos = helper.absolutePos(against);
        Vec3 point = Vec3.atCenterOf(pos).add(Vec3.atLowerCornerOf(face.getNormal()).scale(0.5));
        BlockPlaceContext context =
                new BlockPlaceContext(player, InteractionHand.MAIN_HAND, stack, new BlockHitResult(point, face, pos, false));
        BlockState state = block.getStateForPlacement(context);
        if (state != null) {
            helper.getLevel().setBlockAndUpdate(context.getClickedPos(), state);
        }
        return state;
    }
}
