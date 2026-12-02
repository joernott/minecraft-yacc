package de.joernott.yacc.platform.neoforge;

//? if neoforge {
import de.joernott.yacc.Yacc;
import de.joernott.yacc.platform.Platform;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.core.Registry;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.registries.DeferredRegister;

/** The platform implementation for NeoForge. */
public final class NeoForgePlatform implements Platform {
    private static final String PROTOCOL = "1";
    private static IEventBus modEventBus;
    private final Map<ResourceKey<?>, DeferredRegister<?>> registers = new HashMap<>();

    /** Called by the entry point before the mod is initialized. */
    public static void setModEventBus(IEventBus bus) {
        modEventBus = bus;
    }

    @Override
    public String loaderName() {
        return "NeoForge";
    }

    @Override
    public Path configDir() {
        return FMLPaths.CONFIGDIR.get();
    }

    @Override
    public boolean isClient() {
        //? if >=1.21.11 {
        /*return FMLEnvironment.getDist().isClient();
        *///?} else {
        return FMLEnvironment.dist.isClient();
        //?}
    }

    @Override
    public boolean isModLoaded(String id) {
        return ModList.get().isLoaded(id);
    }

    @Override
    public String modVersion(String id) {
        return ModList.get().getModContainerById(id).orElseThrow().getModInfo().getVersion().toString();
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T> Supplier<T> register(Registry<? super T> registry, String name, Supplier<T> factory) {
        DeferredRegister<Object> deferred = (DeferredRegister<Object>) registers.computeIfAbsent(registry.key(), key -> {
            DeferredRegister<Object> created =
                    DeferredRegister.create((ResourceKey<Registry<Object>>) key, Yacc.MOD_ID);
            created.register(modEventBus);
            return created;
        });
        return (Supplier<T>) deferred.register(name, factory);
    }

    @Override
    public <T extends CustomPacketPayload> void registerServerbound(
            CustomPacketPayload.Type<T> type,
            StreamCodec<? super RegistryFriendlyByteBuf, T> codec,
            BiConsumer<T, ServerPlayer> handler) {
        modEventBus.addListener(RegisterPayloadHandlersEvent.class, event -> event.registrar(PROTOCOL)
                .playToServer(type, codec, (payload, context) -> handler.accept(payload, (ServerPlayer) context.player())));
    }

    @Override
    public <T extends CustomPacketPayload> void registerClientbound(
            CustomPacketPayload.Type<T> type,
            StreamCodec<? super RegistryFriendlyByteBuf, T> codec,
            Supplier<Consumer<T>> handler) {
        modEventBus.addListener(RegisterPayloadHandlersEvent.class, event -> event.registrar(PROTOCOL)
                .playToClient(type, codec, (payload, context) -> handler.get().accept(payload)));
    }

    @Override
    public void sendToPlayer(ServerPlayer player, CustomPacketPayload payload) {
        PacketDistributor.sendToPlayer(player, payload);
    }

    @Override
    public void sendToServer(CustomPacketPayload payload) {
        //? if >=1.21.11 {
        /*net.neoforged.neoforge.client.network.ClientPacketDistributor.sendToServer(payload);
        *///?} else {
        PacketDistributor.sendToServer(payload);
        //?}
    }

    @Override
    public <T extends AbstractContainerMenu> MenuType<T> menuType(MenuFactory<T> factory) {
        return IMenuTypeExtension.create((id, inventory, buffer) -> factory.create(id, inventory, buffer.readNbt()));
    }

    @Override
    public <T extends net.minecraft.world.level.block.entity.BlockEntity>
            net.minecraft.world.level.block.entity.BlockEntityType<T> blockEntityType(
                    java.util.function.BiFunction<net.minecraft.core.BlockPos, net.minecraft.world.level.block.state.BlockState, T>
                            factory,
                    net.minecraft.world.level.block.Block... blocks) {
        //? if >=1.21.2 {
        /*return new net.minecraft.world.level.block.entity.BlockEntityType<>(factory::apply, java.util.Set.of(blocks));
        *///?} else {
        return net.minecraft.world.level.block.entity.BlockEntityType.Builder.of(factory::apply, blocks)
                .build(null);
        //?}
    }

    @Override
    public void setDynamicLight(net.minecraft.world.level.Level level, net.minecraft.core.BlockPos pos, int light) {
        net.neoforged.neoforge.common.world.AuxiliaryLightManager manager = level.getAuxLightManager(pos);
        if (manager == null || manager.getLightAt(pos) == light) {
            return;
        }
        manager.setLightAt(pos, light);
        level.getChunkSource().getLightEngine().checkBlock(pos);
    }

    @Override
    public int dynamicLight(net.minecraft.world.level.BlockGetter level, net.minecraft.core.BlockPos pos) {
        net.neoforged.neoforge.common.world.AuxiliaryLightManager manager = level.getAuxLightManager(pos);
        return manager == null ? 0 : manager.getLightAt(pos);
    }

    @Override
    public void refreshModel(net.minecraft.world.level.block.entity.BlockEntity entity) {
        entity.requestModelDataUpdate();
        // The new model data is only used when the chunk section is built again
        net.minecraft.world.level.Level level = entity.getLevel();
        if (level != null && level.isClientSide()) {
            net.minecraft.world.level.block.state.BlockState state = entity.getBlockState();
            level.sendBlockUpdated(entity.getBlockPos(), state, state, net.minecraft.world.level.block.Block.UPDATE_ALL);
        }
    }

    @Override
    public void openMenu(ServerPlayer player, MenuProvider provider, CompoundTag data) {
        player.openMenu(provider, buffer -> buffer.writeNbt(data));
    }
}
//?}
