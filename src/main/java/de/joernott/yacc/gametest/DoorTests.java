package de.joernott.yacc.gametest;

import de.joernott.yacc.block.DoorBlock;
import de.joernott.yacc.block.DoorEdgeState;
import de.joernott.yacc.block.DoorHingeBlock;
import de.joernott.yacc.blockentity.CopycatBlockEntity;
import de.joernott.yacc.content.YaccBlocks;
import de.joernott.yacc.core.door.DoorShapes;
import de.joernott.yacc.door.DoorWorld;
import de.joernott.yacc.skin.Skin;
import de.joernott.yacc.skin.SkinActions;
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
        if (helper.getBlockEntity(hingePos.east()) instanceof CopycatBlockEntity entity) {
            entity.setSkin(DoorShapes.SLOT, new Skin(new ItemStack(Blocks.OAK_PLANKS), 0, false));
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
                helper.getBlockEntity(hingePos.south()) instanceof CopycatBlockEntity entity
                        && entity.skin(DoorShapes.SLOT).item().is(Blocks.OAK_PLANKS.asItem()),
                "The skin was lost");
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
