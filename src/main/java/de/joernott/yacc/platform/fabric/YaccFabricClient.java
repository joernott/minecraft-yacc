package de.joernott.yacc.platform.fabric;

//? if fabric {
/*import de.joernott.yacc.Yacc;
import de.joernott.yacc.block.CopycatBlock;
import de.joernott.yacc.blockentity.CopycatBlockEntity;
import de.joernott.yacc.client.CopycatColors;
import de.joernott.yacc.client.CopycatScreen;
import de.joernott.yacc.client.DoorSwingRenderer;
import de.joernott.yacc.client.RenderCheck;
import de.joernott.yacc.client.YaccClient;
import de.joernott.yacc.content.YaccBlockEntities;
import de.joernott.yacc.content.YaccBlocks;
import de.joernott.yacc.content.YaccMenus;
import de.joernott.yacc.door.DoorAnimations;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientBlockEntityEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.item.BlockItem;

/^* Client entry point for Fabric (sprint 14). ^/
public class YaccFabricClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        YaccClient.init();
        FabricPlatform.CLIENTBOUND.forEach(YaccFabricClient::receive);
        MenuScreens.register(YaccMenus.COPYCAT.get(), CopycatScreen::new);
        BlockEntityRendererRegistry.register(YaccBlockEntities.DOOR.get(), context -> new DoorSwingRenderer());
        //? if >=26.1 {
        /^net.fabricmc.fabric.api.client.rendering.v1.BlockColorRegistry.register(
                CopycatColors.tintSources(), YaccBlocks.copycats().toArray(CopycatBlock[]::new));
        ^///?} else {
        net.fabricmc.fabric.api.client.rendering.v1.ColorProviderRegistry.BLOCK.register(
                CopycatColors::color, YaccBlocks.copycats().toArray(CopycatBlock[]::new));
        //?}
        //? if <1.21.4 {
        net.fabricmc.fabric.api.client.rendering.v1.ColorProviderRegistry.ITEM.register(
                CopycatColors::brushColor, de.joernott.yacc.content.YaccItems.PAINTBRUSH.get());
        //?}
        registerModels();
        // Before the player ticks: elevators (sprint 28)
        ClientTickEvents.START_CLIENT_TICK.register(de.joernott.yacc.client.ElevatorClient::tick);
        ClientTickEvents.END_CLIENT_TICK.register(minecraft -> {
            RenderCheck.tick(minecraft);
            DoorAnimations.tick();
        });
        ClientBlockEntityEvents.BLOCK_ENTITY_LOAD.register((entity, level) -> {
            if (entity instanceof CopycatBlockEntity copycat) {
                copycat.loaded();
            }
        });
        ClientBlockEntityEvents.BLOCK_ENTITY_UNLOAD.register((entity, level) -> {
            if (entity instanceof CopycatBlockEntity) {
                FabricPlatform.forgetLight(level, entity.getBlockPos());
            }
        });
    }

    //? if >=1.21.11 {
    /^// The models of all block states of the yacc blocks become FabricCopycatStateModels; the items get the item
    // model type yacc:copycat
    private static void registerModels() {
        net.minecraft.client.renderer.item.ItemModels.ID_MAPPER.put(
                de.joernott.yacc.client.CopycatItemModel.TYPE, de.joernott.yacc.client.CopycatItemModel.MAP_CODEC);
        ModelLoadingPlugin.register(plugin -> plugin.modifyBlockModelAfterBake().register((model, context) ->
                context.state().getBlock() instanceof CopycatBlock
                                && !(model instanceof de.joernott.yacc.client.fabric.FabricCopycatStateModel)
                        ? new de.joernott.yacc.client.fabric.FabricCopycatStateModel(model)
                        : model));
    }
    ^///?} else {
    // The models of all block states and items of the yacc blocks become FabricCopycatModels
    private static void registerModels() {
        ModelLoadingPlugin.register(plugin -> plugin.modifyModelAfterBake()
                .register((model, context) -> wrap(model, context.topLevelId())));
    }

    private static net.minecraft.client.resources.model.BakedModel wrap(
            net.minecraft.client.resources.model.BakedModel model,
            net.minecraft.client.resources.model.ModelResourceLocation id) {
        if (id == null
                || !id.id().getNamespace().equals(Yacc.MOD_ID)
                || model instanceof de.joernott.yacc.client.fabric.FabricCopycatModel) {
            return model;
        }
        if (id.variant().equals(net.minecraft.client.resources.model.ModelResourceLocation.INVENTORY_VARIANT)) {
            return BuiltInRegistries.ITEM.get(id.id()) instanceof BlockItem item
                            && item.getBlock() instanceof CopycatBlock block
                    ? new de.joernott.yacc.client.fabric.FabricCopycatModel(model, block.itemState())
                    : model;
        }
        return BuiltInRegistries.BLOCK.get(id.id()) instanceof CopycatBlock
                ? new de.joernott.yacc.client.fabric.FabricCopycatModel(model, null)
                : model;
    }
    //?}

    @SuppressWarnings("unchecked")
    private static <T extends CustomPacketPayload> void receive(FabricPlatform.Clientbound<T> clientbound) {
        ClientPlayNetworking.registerGlobalReceiver(
                clientbound.type(), (payload, context) -> clientbound.handler().get().accept(payload));
    }
}
*///?}
