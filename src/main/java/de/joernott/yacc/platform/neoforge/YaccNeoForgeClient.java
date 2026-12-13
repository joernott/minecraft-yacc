package de.joernott.yacc.platform.neoforge;

//? if neoforge {
import de.joernott.yacc.block.CopycatBlock;
import de.joernott.yacc.client.CopycatScreen;
import de.joernott.yacc.client.YaccClient;
import de.joernott.yacc.content.YaccBlocks;
import de.joernott.yacc.content.YaccMenus;
import net.minecraft.client.Minecraft;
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
        //? if <1.21.11 {
        de.joernott.yacc.client.RenderCheck.benchmark = () -> {
            de.joernott.yacc.client.neoforge.ModelBenchmark.states();
            de.joernott.yacc.client.neoforge.ModelBenchmark.run();
        };
        //?} else {
        /*modEventBus.addListener(
                net.neoforged.neoforge.client.event.RegisterItemModelsEvent.class,
                event -> event.register(
                        de.joernott.yacc.client.CopycatItemModel.TYPE,
                        de.joernott.yacc.client.CopycatItemModel.MAP_CODEC));
        *///?}
        modEventBus.addListener(RegisterMenuScreensEvent.class, event -> event.register(YaccMenus.COPYCAT.get(), CopycatScreen::new));
        modEventBus.addListener(ModelEvent.ModifyBakingResult.class, YaccNeoForgeClient::wrapModels);
        //? if >=26.1 {
        /*modEventBus.addListener(RegisterColorHandlersEvent.BlockTintSources.class, event -> event.register(
                de.joernott.yacc.client.CopycatColors.tintSources(), YaccBlocks.copycats().toArray(CopycatBlock[]::new)));
        *///?} else {
        modEventBus.addListener(RegisterColorHandlersEvent.Block.class, YaccNeoForgeClient::registerColors);
        //?}
        //? if <1.21.4 {
        modEventBus.addListener(RegisterColorHandlersEvent.Item.class, event -> event.register(
                de.joernott.yacc.client.CopycatColors::brushColor, de.joernott.yacc.content.YaccItems.PAINTBRUSH.get()));
        //?}
        // Before the player ticks: elevators (sprint 28)
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(
                net.neoforged.neoforge.client.event.ClientTickEvent.Pre.class,
                event -> de.joernott.yacc.client.ElevatorClient.tick(Minecraft.getInstance()));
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
                        context -> new de.joernott.yacc.client.DoorSwingRenderer()));
    }

    //? if >=1.21.11 {
    /*/^* Replaces the models of all states of the yacc blocks with {@code CopycatStateModel}. ^/
    private static void wrapModels(ModelEvent.ModifyBakingResult event) {
        de.joernott.yacc.client.CopycatQuads.forget();
        var models = event.getBakingResult().blockStateModels();
        for (CopycatBlock block : YaccBlocks.copycats()) {
            for (BlockState state : block.getStateDefinition().getPossibleStates()) {
                var model = models.get(state);
                if (model != null && !(model instanceof de.joernott.yacc.client.neoforge.CopycatStateModel)) {
                    models.put(state, new de.joernott.yacc.client.neoforge.CopycatStateModel(model));
                }
            }
        }
    }
    *///?} else {
    /** Replaces the models of all states of the yacc blocks with {@code CopycatModel}. */
    private static void wrapModels(ModelEvent.ModifyBakingResult event) {
        de.joernott.yacc.client.CopycatQuads.forget();
        var models = event.getModels();
        for (CopycatBlock block : YaccBlocks.copycats()) {
            for (BlockState state : block.getStateDefinition().getPossibleStates()) {
                var location = net.minecraft.client.renderer.block.BlockModelShaper.stateToModelLocation(state);
                var model = models.get(location);
                if (model != null && !(model instanceof de.joernott.yacc.client.neoforge.CopycatModel)) {
                    models.put(location, new de.joernott.yacc.client.neoforge.CopycatModel(model));
                }
            }
            var item = net.minecraft.client.resources.model.ModelResourceLocation.inventory(
                    net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(block.asItem()));
            var itemModel = models.get(item);
            if (itemModel != null && !(itemModel instanceof de.joernott.yacc.client.neoforge.CopycatModel)) {
                models.put(item, new de.joernott.yacc.client.neoforge.CopycatModel(itemModel, block.itemState()));
            }
        }
    }
    //?}

    //? if <26.1 {
    /** The color of a tinted skin (grass, leaves): the color of the skin block at this position. */
    private static void registerColors(RegisterColorHandlersEvent.Block event) {
        event.register(
                de.joernott.yacc.client.CopycatColors::color, YaccBlocks.copycats().toArray(CopycatBlock[]::new));
    }
    //?}
}
//?}
