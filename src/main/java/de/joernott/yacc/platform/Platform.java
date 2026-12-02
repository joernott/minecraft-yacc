package de.joernott.yacc.platform;

import java.nio.file.Path;
import java.util.function.BiConsumer;
import java.util.function.Supplier;
import net.minecraft.core.Registry;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;

/**
 * Access to the functionality of the mod loader. All loader-specific code outside of the entry points
 * goes through this interface, so that the rest of the mod is the same for all loaders.
 */
public interface Platform {
    Platform INSTANCE =
            //? if neoforge {
            new de.joernott.yacc.platform.neoforge.NeoForgePlatform();
            //?} else {
            /*new de.joernott.yacc.platform.fabric.FabricPlatform();
            *///?}

    /** Name of the mod loader, e.g. "NeoForge". */
    String loaderName();

    /** Directory of the configuration files. */
    Path configDir();

    /** True on the physical client, false on a dedicated server. */
    boolean isClient();

    /** True if a mod with this ID is loaded. */
    boolean isModLoaded(String id);

    /** The version of a loaded mod. */
    String modVersion(String id);

    /**
     * Registers an object in a registry of Minecraft under the name {@code yacc:<name>}. The returned
     * supplier MUST NOT be called before the registration is complete.
     */
    <T> Supplier<T> register(Registry<? super T> registry, String name, Supplier<T> factory);

    /**
     * Registers a payload that clients send to the server. The handler runs on the server thread with the
     * player who sent it.
     */
    <T extends CustomPacketPayload> void registerServerbound(
            CustomPacketPayload.Type<T> type,
            StreamCodec<? super RegistryFriendlyByteBuf, T> codec,
            BiConsumer<T, ServerPlayer> handler);

    /**
     * Registers a payload that the server sends to clients. The handler runs on the client thread. It is
     * only called on the physical client, so it may use client classes.
     */
    <T extends CustomPacketPayload> void registerClientbound(
            CustomPacketPayload.Type<T> type,
            StreamCodec<? super RegistryFriendlyByteBuf, T> codec,
            Supplier<java.util.function.Consumer<T>> handler);

    /** Sends a payload to a player. */
    void sendToPlayer(ServerPlayer player, CustomPacketPayload payload);

    /** Sends a payload to the server. Only on the client. */
    void sendToServer(CustomPacketPayload payload);

    /** Creates a menu type whose menus get additional data from the server when they are opened. */
    <T extends AbstractContainerMenu> MenuType<T> menuType(MenuFactory<T> factory);

    /** Opens a menu for a player and sends the data to the client menu. */
    void openMenu(ServerPlayer player, MenuProvider provider, CompoundTag data);

    /** Creates the type of a block entity of some blocks. */
    <T extends net.minecraft.world.level.block.entity.BlockEntity>
            net.minecraft.world.level.block.entity.BlockEntityType<T> blockEntityType(
                    java.util.function.BiFunction<net.minecraft.core.BlockPos, net.minecraft.world.level.block.state.BlockState, T>
                            factory,
                    net.minecraft.world.level.block.Block... blocks);

    /**
     * Sets the light that the block at {@code pos} emits, for blocks whose light depends on their block entity
     * (light from skins), and updates the light around it.
     */
    void setDynamicLight(net.minecraft.world.level.Level level, net.minecraft.core.BlockPos pos, int light);

    /** The light set with {@link #setDynamicLight}, or 0. */
    int dynamicLight(net.minecraft.world.level.BlockGetter level, net.minecraft.core.BlockPos pos);

    /** On the client: the block entity's model data changed; the block is rendered again. */
    void refreshModel(net.minecraft.world.level.block.entity.BlockEntity entity);

    /** Creates the client side of a menu from the data sent by the server. */
    @FunctionalInterface
    interface MenuFactory<T extends AbstractContainerMenu> {
        T create(int containerId, Inventory inventory, CompoundTag data);
    }
}
