package de.joernott.yacc.gametest;

import de.joernott.yacc.content.YaccBlocks;
import de.joernott.yacc.elevator.ElevatorTravel;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/** GameTests of the elevator (sprint 28). */
public final class ElevatorTests {
    // The test structure is 8 blocks high: the elevators and the room above them stay inside it
    private static final BlockPos LOW = new BlockPos(1, 0, 1);

    private ElevatorTests() {}

    private static void elevators(GameTestHelper helper, int... heights) {
        for (int y : heights) {
            helper.setBlock(LOW.atY(y), YaccBlocks.ELEVATOR.get().defaultBlockState());
        }
    }

    private static void standOn(GameTestHelper helper, Entity entity, BlockPos elevator) {
        Vec3 top = Vec3.atBottomCenterOf(helper.absolutePos(elevator.above()));
        entity.teleportTo(top.x, top.y, top.z);
    }

    private static int floor(GameTestHelper helper, Entity entity) {
        return (int) Math.round(entity.getY()) - helper.absolutePos(BlockPos.ZERO).getY() - 1;
    }

    /** E1, E3: jumping goes to the next elevator above, crouching to the next below; a cooldown stops chains. */
    public static void elevatorsTakePlayersUpAndDown(GameTestHelper helper) {
        elevators(helper, 0, 3);
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        // Mock players share one UUID; the cooldown is per UUID
        player.setUUID(java.util.UUID.randomUUID());
        standOn(helper, player, LOW);
        helper.assertTrue(ElevatorTravel.travel(player, true), "The player didn't go up");
        helper.assertTrue(floor(helper, player) == 3, "Not on the upper elevator: " + floor(helper, player));
        helper.assertFalse(ElevatorTravel.travel(player, true), "The cooldown didn't stop a second trip");
        helper.runAfterDelay(ElevatorTravelCooldown.TICKS, () -> {
            helper.assertTrue(ElevatorTravel.travel(player, false), "The player didn't go down");
            helper.assertTrue(floor(helper, player) == 0, "Not on the low elevator: " + floor(helper, player));
            helper.succeed();
        });
    }

    /** E1: elevators without room are skipped; without a target nothing happens. */
    public static void elevatorsWithoutRoomAreSkipped(GameTestHelper helper) {
        // The elevator at 2 has stone above it: no room for a player
        elevators(helper, 0, 2, 5);
        helper.setBlock(LOW.atY(3), Blocks.STONE);
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        // Mock players share one UUID; the cooldown is per UUID
        player.setUUID(java.util.UUID.randomUUID());
        standOn(helper, player, LOW);
        helper.assertTrue(ElevatorTravel.travel(player, true), "The player didn't go up");
        helper.assertTrue(floor(helper, player) == 5, "The blocked elevator was not skipped: " + floor(helper, player));
        helper.runAfterDelay(ElevatorTravelCooldown.TICKS, () -> {
            helper.assertFalse(ElevatorTravel.travel(player, true), "The player went up from the highest elevator");
            helper.setBlock(LOW, Blocks.STONE);
            helper.setBlock(LOW.atY(2), Blocks.STONE);
            helper.assertFalse(ElevatorTravel.travel(player, false), "The player went down without an elevator below");
            helper.succeed();
        });
    }

    /** E5: a mount on an elevator takes its rider along. */
    public static void mountsComeAlong(GameTestHelper helper) {
        elevators(helper, 0, 4);
        var pig = helper.spawn(EntityType.PIG, LOW.above());
        standOn(helper, pig, LOW);
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        // Mock players share one UUID; the cooldown is per UUID
        player.setUUID(java.util.UUID.randomUUID());
        //? if >=1.21.11 {
        /*player.startRiding(pig, true, true);
        *///?} else {
        player.startRiding(pig, true);
        //?}
        helper.assertTrue(player.isPassenger(), "The player doesn't ride the pig");
        helper.assertTrue(ElevatorTravel.travel(player, true), "The pig didn't go up");
        helper.assertTrue(floor(helper, pig) == 4, "The pig is not on the upper elevator: " + floor(helper, pig));
        helper.assertTrue(player.getVehicle() == pig, "The player lost the pig");
        helper.succeed();
    }

    /** Task 30.3: an elevator at the build limit is a target, though its top is above the world. */
    public static void elevatorsWorkAtTheBuildLimit(GameTestHelper helper) {
        elevators(helper, 0);
        var level = helper.getLevel();
        BlockPos low = helper.absolutePos(LOW);
        BlockPos top = low.atY(ElevatorTravel.top(level));
        level.setBlock(top, YaccBlocks.ELEVATOR.get().defaultBlockState(), net.minecraft.world.level.block.Block.UPDATE_ALL);
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setUUID(java.util.UUID.randomUUID());
        standOn(helper, player, LOW);
        helper.assertTrue(ElevatorTravel.travel(player, true), "The player didn't go to the build limit");
        helper.assertTrue(
                (int) Math.round(player.getY()) == top.getY() + 1, "The player is not on top: " + player.getY());
        level.setBlock(top, Blocks.AIR.defaultBlockState(), net.minecraft.world.level.block.Block.UPDATE_ALL);
        helper.succeed();
    }

    /** The cooldown of {@link ElevatorTravel}, plus a tick. */
    private static final class ElevatorTravelCooldown {
        static final int TICKS = 11;
    }
}
