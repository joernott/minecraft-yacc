package de.joernott.yacc.elevator;

import de.joernott.yacc.block.ElevatorBlock;
import de.joernott.yacc.core.elevator.Elevators;
import java.util.Map;
import java.util.OptionalInt;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

/**
 * Moves players and their mounts between elevators (sprint 28, decisions E1–E5), on the server.
 */
public final class ElevatorTravel {
    /** Ticks between two trips of a player, so that holding the key doesn't chain trips (E3). */
    static final int COOLDOWN = 10;

    private static final Map<UUID, Long> LAST_TRIP = new ConcurrentHashMap<>();

    private ElevatorTravel() {}

    /**
     * The elevator the entity stands on, or null: the block under its feet, if the entity stands on its top.
     */
    public static BlockPos elevatorUnder(Entity entity) {
        BlockPos below = BlockPos.containing(entity.getX(), entity.getY() - 0.2, entity.getZ());
        Level level = entity.level();
        if (!(level.getBlockState(below).getBlock() instanceof ElevatorBlock)
                || Math.abs(entity.getY() - (below.getY() + 1)) > 0.5) {
            return null;
        }
        return below;
    }

    /** True if the entity is close above the elevator at {@code pos}: on it, or jumping from it. */
    private static boolean near(Entity entity, BlockPos pos) {
        double above = entity.getY() - (pos.getY() + 1);
        return entity.level().getBlockState(pos).getBlock() instanceof ElevatorBlock
                && above > -0.5
                && above < 1.5
                && Math.abs(entity.getX() - (pos.getX() + 0.5)) < 1
                && Math.abs(entity.getZ() - (pos.getZ() + 0.5)) < 1;
    }

    /** What moves: the mount the player rides (with all its riders), or the player. */
    public static Entity mover(Player player) {
        return player.isPassenger() ? player.getRootVehicle() : player;
    }

    /**
     * Moves the player (with the mount) to the next elevator above or below, if there is one where it fits. Returns
     * true if it moved.
     */
    public static boolean travel(Player player, boolean up) {
        return travel(player, up, null);
    }

    /**
     * Like {@link #travel(Player, boolean)}, from the elevator the client saw the player on, accepted while the player
     * (or the mount) is close above it. A mount is moved by the client of its rider, which has already moved it to the
     * target (see {@code ElevatorClient}): otherwise the position of the mount it sends in the same tick would move
     * it back.
     */
    public static boolean travel(Player player, boolean up, @org.jetbrains.annotations.Nullable BlockPos seen) {
        Level level = player.level();
        long now = level.getGameTime();
        Long last = LAST_TRIP.get(player.getUUID());
        if (last != null && now - last < COOLDOWN && now >= last) {
            return false;
        }
        Entity mover = mover(player);
        BlockPos from = seen != null && near(mover, seen) ? seen : elevatorUnder(mover);
        if (from == null) {
            return false;
        }
        OptionalInt target = target(mover, from, up);
        if (target.isEmpty()) {
            return false;
        }
        LAST_TRIP.put(player.getUUID(), now);
        double landing = target.getAsInt() + 1;
        level.playSound(null, mover.blockPosition(), SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 0.4f, 1.6f);
        mover.teleportTo(mover.getX(), landing, mover.getZ());
        mover.setDeltaMovement(0, 0, 0);
        if (mover != player
                && mover.getControllingPassenger() instanceof net.minecraft.server.level.ServerPlayer rider) {
            // The client of the rider moves the mount; it has to learn about the trip, or it moves the mount back
            //? if >=1.21.2 {
            /*rider.connection.send(net.minecraft.network.protocol.game.ClientboundMoveVehiclePacket.fromEntity(mover));
            *///?} else {
            rider.connection.send(new net.minecraft.network.protocol.game.ClientboundMoveVehiclePacket(mover));
            //?}
        }
        mover.resetFallDistance();
        for (Entity passenger : mover.getIndirectPassengers()) {
            passenger.resetFallDistance();
        }
        level.playSound(null, mover.blockPosition(), SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 0.4f, 1.6f);
        return true;
    }

    /** The height of the elevator the entity standing on {@code from} goes to, on the server and the client. */
    public static OptionalInt target(Entity mover, BlockPos from, boolean up) {
        Level level = mover.level();
        return Elevators.target(
                from.getY(),
                bottom(level),
                top(level),
                up,
                y -> level.getBlockState(new BlockPos(from.getX(), y, from.getZ())).getBlock() instanceof ElevatorBlock,
                y -> fits(level, mover, y + 1 - mover.getY()));
    }

    /** True if the entity and its riders fit when moved up or down by dy. */
    private static boolean fits(Level level, Entity mover, double dy) {
        // The elevator under the landing place: the place itself is above the world on an elevator at the build
        // limit, and the world counts it as never loaded (task 30.3)
        if (!level.isLoaded(BlockPos.containing(mover.getX(), mover.getY() + dy - 1, mover.getZ()))) {
            return false;
        }
        // The mount with its riders on top: taken from the mount, since a rider is placed on it only when it ticks
        AABB box = mover.getBoundingBox();
        double height = mover.getBbHeight();
        for (Entity passenger : mover.getPassengers()) {
            height = Math.max(height, mover.getBbHeight() + passenger.getBbHeight());
        }
        box = box.setMaxY(box.minY + height);
        return level.noCollision(mover, box.move(0, dy, 0));
    }

    private static int bottom(Level level) {
        //? if >=1.21.2 {
        /*return level.getMinY();
        *///?} else {
        return level.getMinBuildHeight();
        //?}
    }

    /** The highest height of the world where a block can be. */
    public static int top(Level level) {
        //? if >=1.21.2 {
        /*return level.getMaxY();
        *///?} else {
        return level.getMaxBuildHeight() - 1;
        //?}
    }

    /** Forgets the trips of a player who left. */
    public static void forget(Player player) {
        LAST_TRIP.remove(player.getUUID());
    }
}
