package de.joernott.yacc.compat;

import com.mojang.authlib.GameProfile;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/**
 * Small differences between the Minecraft versions of the mod (sprint 15), each behind one method, so that the rest
 * of the code reads the same on all versions. Taken from c0de.
 */
public final class Compat {
    private Compat() {}

    /** The result of a block interaction with an item that succeeded (useItemOn). */
    //? if >=1.21.2 {
    /*public static InteractionResult itemSuccess(Level level) {
        return InteractionResult.SUCCESS;
    }
    *///?} else {
    public static net.minecraft.world.ItemInteractionResult itemSuccess(Level level) {
        return net.minecraft.world.ItemInteractionResult.sidedSuccess(level.isClientSide());
    }
    //?}

    /** The result of a block interaction with an item that did nothing: Minecraft tries it with an empty hand. */
    //? if >=1.21.2 {
    /*public static InteractionResult itemPass() {
        return InteractionResult.TRY_WITH_EMPTY_HAND;
    }
    *///?} else {
    public static net.minecraft.world.ItemInteractionResult itemPass() {
        return net.minecraft.world.ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }
    //?}

    /** The result of an interaction that succeeded, on the client and the server. */
    public static InteractionResult success(Level level) {
        //? if >=1.21.2 {
        /*return InteractionResult.SUCCESS;
        *///?} else {
        return InteractionResult.sidedSuccess(level.isClientSide());
        //?}
    }

    /** The level a server player is in. */
    public static net.minecraft.server.level.ServerLevel level(net.minecraft.server.level.ServerPlayer player) {
        //? if >=1.21.6 {
        /*return player.level();
        *///?} else {
        return player.serverLevel();
        //?}
    }

    /** Shows a message to the player: above the hotbar (overlay) or in the chat. */
    public static void message(Player player, net.minecraft.network.chat.Component message, boolean overlay) {
        //? if >=26.1 {
        /*if (overlay) {
            player.sendOverlayMessage(message);
        } else {
            player.sendSystemMessage(message);
        }
        *///?} else {
        player.displayClientMessage(message, overlay);
        //?}
    }

    /** Gives an item back to a player, or drops it if the inventory is full. */
    public static void giveBack(Player player, net.minecraft.world.item.ItemStack stack) {
        //? if >=26.3 {
        /*player.getInventory().placeItemBackInInventory(stack, net.minecraft.util.Prediction.SERVER_ONLY);
        *///?} else {
        player.getInventory().placeItemBackInInventory(stack);
        //?}
    }

    /** True for operators with permission level 2 or higher. */
    public static boolean isOperator(Player player) {
        //? if >=1.21.11 {
        /*return player.permissions().hasPermission(net.minecraft.server.permissions.Permissions.COMMANDS_GAMEMASTER);
        *///?} else {
        return player.hasPermissions(2);
        //?}
    }

    /** The name of a player profile. */
    public static String name(GameProfile profile) {
        //? if >=1.21.9 {
        /*return profile.name();
        *///?} else {
        return profile.getName();
        //?}
    }

    /** Loads the data of a block entity, including its components, from a tag. */
    public static void loadBlockEntity(
            net.minecraft.world.level.block.entity.BlockEntity entity,
            net.minecraft.nbt.CompoundTag tag,
            net.minecraft.core.HolderLookup.Provider registries) {
        //? if >=1.21.6 {
        /*entity.loadWithComponents(net.minecraft.world.level.storage.TagValueInput.create(
                net.minecraft.util.ProblemReporter.DISCARDING, registries, tag));
        *///?} else {
        entity.loadWithComponents(tag, registries);
        //?}
    }
}
