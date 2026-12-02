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
import de.joernott.yacc.client.fabric.FabricCopycatModel;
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
import net.fabricmc.fabric.api.client.rendering.v1.ColorProviderRegistry;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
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
        ColorProviderRegistry.BLOCK.register(CopycatColors::color, YaccBlocks.copycats().toArray(CopycatBlock[]::new));
        ModelLoadingPlugin.register(plugin -> plugin.modifyModelAfterBake()
                .register((model, context) -> wrap(model, context.topLevelId())));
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

    /^* The models of all block states and items of the yacc blocks become {@link FabricCopycatModel}s. ^/
    private static BakedModel wrap(BakedModel model, ModelResourceLocation id) {
        if (id == null || !id.id().getNamespace().equals(Yacc.MOD_ID) || model instanceof FabricCopycatModel) {
            return model;
        }
        if (id.variant().equals(ModelResourceLocation.INVENTORY_VARIANT)) {
            return BuiltInRegistries.ITEM.get(id.id()) instanceof BlockItem item
                            && item.getBlock() instanceof CopycatBlock block
                    ? new FabricCopycatModel(model, block.itemState())
                    : model;
        }
        return BuiltInRegistries.BLOCK.get(id.id()) instanceof CopycatBlock
                ? new FabricCopycatModel(model, null)
                : model;
    }

    @SuppressWarnings("unchecked")
    private static <T extends CustomPacketPayload> void receive(FabricPlatform.Clientbound<T> clientbound) {
        ClientPlayNetworking.registerGlobalReceiver(
                clientbound.type(), (payload, context) -> clientbound.handler().get().accept(payload));
    }
}
*///?}
