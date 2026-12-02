package de.joernott.yacc.platform.fabric;

//? if fabric {
/*import de.joernott.yacc.Yacc;
import de.joernott.yacc.platform.Platform;
import java.nio.file.Path;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.fabricmc.api.EnvType;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/^* The platform implementation for Fabric (sprint 14). ^/
public final class FabricPlatform implements Platform {
    private final FabricLoader loader = FabricLoader.getInstance();

    /^* A payload that the server sends to clients, whose receiver the client entry point registers. ^/
    public record Clientbound<T extends CustomPacketPayload>(
            CustomPacketPayload.Type<T> type, Supplier<Consumer<T>> handler) {}

    /^* The clientbound payloads, registered on the client by {@link YaccFabricClient}. ^/
    public static final List<Clientbound<?>> CLIENTBOUND = new CopyOnWriteArrayList<>();

    /^*
     * The light that yacc blocks emit because of their skins, per level and position. Fabric has no light that
     * depends on the position, so the light engine asks for it ({@code BlockLightEngineMixin}). The block entities
     * set it when they are loaded; it is not saved.
     ^/
    private static final Map<BlockGetter, Map<Long, Integer>> LIGHT =
            Collections.synchronizedMap(new WeakHashMap<>());

    @Override
    public String loaderName() {
        return "Fabric";
    }

    @Override
    public Path configDir() {
        return loader.getConfigDir();
    }

    @Override
    public boolean isClient() {
        return loader.getEnvironmentType() == EnvType.CLIENT;
    }

    @Override
    public boolean isModLoaded(String id) {
        return loader.isModLoaded(id);
    }

    @Override
    public String modVersion(String id) {
        return loader.getModContainer(id).orElseThrow().getMetadata().getVersion().getFriendlyString();
    }

    @Override
    public <T> Supplier<T> register(Registry<? super T> registry, String name, Supplier<T> factory) {
        T value = Registry.register(registry, Yacc.id(name), factory.get());
        return () -> value;
    }

    @Override
    public <T extends CustomPacketPayload> void registerServerbound(
            CustomPacketPayload.Type<T> type,
            StreamCodec<? super RegistryFriendlyByteBuf, T> codec,
            BiConsumer<T, ServerPlayer> handler) {
        //? if >=26.1 {
        /^PayloadTypeRegistry.serverboundPlay().register(type, codec);
        ^///?} else {
        PayloadTypeRegistry.playC2S().register(type, codec);
        //?}
        ServerPlayNetworking.registerGlobalReceiver(type, (payload, context) -> handler.accept(payload, context.player()));
    }

    @Override
    public <T extends CustomPacketPayload> void registerClientbound(
            CustomPacketPayload.Type<T> type,
            StreamCodec<? super RegistryFriendlyByteBuf, T> codec,
            Supplier<Consumer<T>> handler) {
        //? if >=26.1 {
        /^PayloadTypeRegistry.clientboundPlay().register(type, codec);
        ^///?} else {
        PayloadTypeRegistry.playS2C().register(type, codec);
        //?}
        CLIENTBOUND.add(new Clientbound<>(type, handler));
    }

    @Override
    public void sendToPlayer(ServerPlayer player, CustomPacketPayload payload) {
        ServerPlayNetworking.send(player, payload);
    }

    @Override
    public void sendToServer(CustomPacketPayload payload) {
        net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking.send(payload);
    }

    @Override
    public <T extends AbstractContainerMenu> MenuType<T> menuType(MenuFactory<T> factory) {
        //? if >=26.1 {
        /^return new net.fabricmc.fabric.api.menu.v1.ExtendedMenuType<>(factory::create, ByteBufCodecs.COMPOUND_TAG);
        ^///?} else {
        return new net.fabricmc.fabric.api.screenhandler.v1.ExtendedScreenHandlerType<>(
                factory::create, ByteBufCodecs.COMPOUND_TAG);
        //?}
    }

    @Override
    public void openMenu(ServerPlayer player, MenuProvider provider, CompoundTag data) {
        //? if >=26.1 {
        /^player.openMenu(new net.fabricmc.fabric.api.menu.v1.ExtendedMenuProvider<CompoundTag>() {
        ^///?} else {
        player.openMenu(new net.fabricmc.fabric.api.screenhandler.v1.ExtendedScreenHandlerFactory<CompoundTag>() {
        //?}
            @Override
            public CompoundTag getScreenOpeningData(ServerPlayer target) {
                return data;
            }

            @Override
            public Component getDisplayName() {
                return provider.getDisplayName();
            }

            @Override
            public AbstractContainerMenu createMenu(int id, Inventory inventory, Player target) {
                return provider.createMenu(id, inventory, target);
            }
        });
    }

    @Override
    public <T extends BlockEntity> BlockEntityType<T> blockEntityType(
            BiFunction<BlockPos, BlockState, T> factory, Block... blocks) {
        // The factory interface of the vanilla builder is not accessible on Fabric
        return FabricBlockEntityTypeBuilder.create(factory::apply, blocks).build();
    }

    @Override
    public void setDynamicLight(Level level, BlockPos pos, int light) {
        Map<Long, Integer> lights = LIGHT.computeIfAbsent(level, key -> new ConcurrentHashMap<>());
        Integer old = light > 0 ? lights.put(pos.asLong(), light) : lights.remove(pos.asLong());
        if ((old == null ? 0 : old) != light) {
            level.getChunkSource().getLightEngine().checkBlock(pos);
        }
    }

    @Override
    public int dynamicLight(BlockGetter level, BlockPos pos) {
        return light(level, pos.asLong());
    }

    /^* The light set for a position (packed with {@link BlockPos#asLong}), or 0. Called by the light engine. ^/
    public static int light(BlockGetter level, long pos) {
        Map<Long, Integer> lights = LIGHT.get(level);
        Integer light = lights == null ? null : lights.get(pos);
        return light == null ? 0 : light;
    }

    /^* Forgets the light of a block entity that is unloaded, without updating the light around it. ^/
    public static void forgetLight(BlockGetter level, BlockPos pos) {
        Map<Long, Integer> lights = LIGHT.get(level);
        if (lights != null) {
            lights.remove(pos.asLong());
        }
    }

    @Override
    public void refreshModel(BlockEntity entity) {
        // Fabric reads the render data when the chunk section is built again
        Level level = entity.getLevel();
        if (level != null && level.isClientSide()) {
            BlockState state = entity.getBlockState();
            level.sendBlockUpdated(entity.getBlockPos(), state, state, Block.UPDATE_ALL);
        }
    }
}
*///?}
