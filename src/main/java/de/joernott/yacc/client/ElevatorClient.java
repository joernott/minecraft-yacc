package de.joernott.yacc.client;

import de.joernott.yacc.elevator.ElevatorPayload;
import de.joernott.yacc.elevator.ElevatorTravel;
import de.joernott.yacc.platform.Platform;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;

/**
 * Notices on the client that the player starts to jump or to crouch while standing (or riding) on an elevator, and
 * asks the server to move it (sprint 28, decision E2). Called at the start of every client tick, before the player's
 * input reaches the server, so that a mount is moved before crouching makes the player get off (E5).
 */
public final class ElevatorClient {
    private static boolean jumpWasDown;
    private static boolean shiftWasDown;

    private ElevatorClient() {}

    public static void tick(Minecraft minecraft) {
        var player = minecraft.player;
        if (player == null || minecraft.level == null || screenOpen(minecraft)) {
            jumpWasDown = false;
            shiftWasDown = false;
            return;
        }
        boolean jump = minecraft.options.keyJump.isDown();
        boolean shift = minecraft.options.keyShift.isDown();
        boolean jumpStarted = jump && !jumpWasDown;
        boolean shiftStarted = shift && !shiftWasDown;
        jumpWasDown = jump;
        shiftWasDown = shift;
        if (!jumpStarted && !shiftStarted) {
            return;
        }
        Entity mover = ElevatorTravel.mover(player);
        var elevator = ElevatorTravel.elevatorUnder(mover);
        if (!mover.onGround() || elevator == null) {
            return;
        }
        if (mover != player) {
            // The client moves the mount of its player: the server moves it too, but the position of the mount this
            // client sends in the same tick would move it back (decision E5)
            var target = ElevatorTravel.target(mover, elevator, jumpStarted);
            if (target.isPresent()) {
                mover.setPos(mover.getX(), target.getAsInt() + 1, mover.getZ());
                mover.setDeltaMovement(0, 0, 0);
            }
        }
        Platform.INSTANCE.sendToServer(new ElevatorPayload(elevator, jumpStarted));
    }

    private static boolean screenOpen(Minecraft minecraft) {
        //? if >=26.2 {
        /*return minecraft.gui.screen() != null;
        *///?} else {
        return minecraft.screen != null;
        //?}
    }
}
