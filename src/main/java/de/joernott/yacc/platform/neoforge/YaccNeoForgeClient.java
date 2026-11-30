package de.joernott.yacc.platform.neoforge;

//? if neoforge {
import de.joernott.yacc.block.CopycatBlock;
import de.joernott.yacc.blockentity.CopycatBlockEntity;
import de.joernott.yacc.client.CopycatScreen;
import de.joernott.yacc.client.YaccClient;
import de.joernott.yacc.client.neoforge.CopycatModel;
import de.joernott.yacc.content.YaccBlocks;
import de.joernott.yacc.content.YaccMenus;
import de.joernott.yacc.skin.Skin;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;

/** Client setup on NeoForge. Only loaded on the physical client. */
public final class YaccNeoForgeClient {
    private YaccNeoForgeClient() {}

    public static void init(IEventBus modEventBus) {
        modEventBus.addListener(FMLClientSetupEvent.class, event -> event.enqueueWork(YaccClient::init));
        de.joernott.yacc.client.RenderCheck.benchmark = de.joernott.yacc.client.neoforge.ModelBenchmark::run;
        modEventBus.addListener(RegisterMenuScreensEvent.class, event -> event.register(YaccMenus.COPYCAT.get(), CopycatScreen::new));
        modEventBus.addListener(ModelEvent.ModifyBakingResult.class, YaccNeoForgeClient::wrapModels);
        modEventBus.addListener(RegisterColorHandlersEvent.Block.class, YaccNeoForgeClient::registerColors);
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(
                net.neoforged.neoforge.client.event.ClientTickEvent.Post.class,
                event -> {
                    de.joernott.yacc.client.RenderCheck.tick(Minecraft.getInstance());
                    de.joernott.yacc.door.DoorAnimations.tick();
                });
        modEventBus.addListener(
                net.neoforged.neoforge.client.event.EntityRenderersEvent.RegisterRenderers.class,
                event -> event.registerBlockEntityRenderer(
                        de.joernott.yacc.content.YaccBlockEntities.DOOR.get(),
                        context -> new de.joernott.yacc.client.neoforge.DoorSwingRenderer()));
    }

    /** Replaces the models of all states of the yacc blocks with {@link CopycatModel}. */
    private static void wrapModels(ModelEvent.ModifyBakingResult event) {
        Map<ModelResourceLocation, BakedModel> models = event.getModels();
        for (CopycatBlock block : YaccBlocks.copycats()) {
            for (BlockState state : block.getStateDefinition().getPossibleStates()) {
                ModelResourceLocation location = net.minecraft.client.renderer.block.BlockModelShaper.stateToModelLocation(state);
                BakedModel model = models.get(location);
                if (model != null && !(model instanceof CopycatModel)) {
                    models.put(location, new CopycatModel(model));
                }
            }
            ModelResourceLocation item = ModelResourceLocation.inventory(
                    net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(block.asItem()));
            BakedModel itemModel = models.get(item);
            if (itemModel != null && !(itemModel instanceof CopycatModel)) {
                models.put(item, new CopycatModel(itemModel, block.itemState()));
            }
        }
    }

    /** The color of a tinted skin (grass, leaves): the color of the skin block at this position. */
    private static void registerColors(RegisterColorHandlersEvent.Block event) {
        event.register(
                (state, level, pos, tintIndex) -> {
                    if (level == null || pos == null || tintIndex < CopycatModel.TINT_FACTOR) {
                        return -1;
                    }
                    if (!(level.getBlockEntity(pos) instanceof CopycatBlockEntity entity)
                            || !(state.getBlock() instanceof CopycatBlock block)) {
                        return -1;
                    }
                    int slotIndex = tintIndex / CopycatModel.TINT_FACTOR - 1;
                    List<de.joernott.yacc.core.skin.SkinSlot> slots = block.slots();
                    if (slotIndex >= slots.size()) {
                        return -1;
                    }
                    Skin skin = entity.skin(slots.get(slotIndex).id());
                    BlockState skinState = skin.blockState();
                    if (skinState == null) {
                        return -1;
                    }
                    return Minecraft.getInstance()
                            .getBlockColors()
                            .getColor(skinState, level, pos, tintIndex % CopycatModel.TINT_FACTOR);
                },
                YaccBlocks.copycats().toArray(CopycatBlock[]::new));
    }
}
//?}
