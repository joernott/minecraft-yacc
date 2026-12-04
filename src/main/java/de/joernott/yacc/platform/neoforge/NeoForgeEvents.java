package de.joernott.yacc.platform.neoforge;

//? if neoforge {
import com.mojang.serialization.MapCodec;
import de.joernott.yacc.Yacc;
import de.joernott.yacc.skin.YaccInteractions;
import net.minecraft.world.InteractionResult;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.conditions.ICondition;
import net.neoforged.neoforge.common.util.TriState;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

/** The NeoForge events of the mod and the recipe condition {@code yacc:config}. */
public final class NeoForgeEvents {
    private NeoForgeEvents() {}

    public static void register(IEventBus modEventBus) {
        DeferredRegister<MapCodec<? extends ICondition>> conditions =
                DeferredRegister.create(NeoForgeRegistries.Keys.CONDITION_CODECS, Yacc.MOD_ID);
        conditions.register("config", () -> ConfigCondition.CODEC);
        conditions.register(modEventBus);

        // Lightning finds the yacc rods like Minecraft's, and powers them when it strikes (sprint 20)
        modEventBus.addListener(net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent.class, event -> event.enqueueWork(
                () -> de.joernott.yacc.block.LightningRodBlock.registerPointsOfInterest(
                        java.util.List.of(de.joernott.yacc.content.YaccBlocks.LIGHTNING_ROD.get()))));
        NeoForge.EVENT_BUS.addListener(
                net.neoforged.neoforge.event.entity.EntityJoinLevelEvent.class,
                event -> de.joernott.yacc.block.LightningRodBlock.onEntityJoin(event.getEntity(), event.getLevel()));
        NeoForge.EVENT_BUS.addListener(PlayerInteractEvent.RightClickBlock.class, event -> {
            if (YaccInteractions.rightClick(
                    event.getEntity(), event.getLevel(), event.getPos(), event.getHand(), event.getHitVec())) {
                event.setCanceled(true);
                event.setCancellationResult(de.joernott.yacc.compat.Compat.success(event.getLevel()));
            }
        });

        NeoForge.EVENT_BUS.addListener(PlayerInteractEvent.LeftClickBlock.class, event -> {
            if (event.getAction() != PlayerInteractEvent.LeftClickBlock.Action.START
                    || !YaccInteractions.handlesLeftClick(event.getEntity(), event.getLevel(), event.getPos())) {
                return;
            }
            // On the client, this stops the creative mode from breaking the block and the survival mode from
            // starting to break it; the server rotates the texture or paints
            event.setUseBlock(TriState.FALSE);
            event.setUseItem(TriState.FALSE);
            event.setCanceled(true);
            if (!event.getLevel().isClientSide() && event.getFace() != null) {
                YaccInteractions.leftClick(event.getEntity(), event.getLevel(), event.getPos(), event.getFace());
            }
        });

        NeoForge.EVENT_BUS.addListener(
                PlayerEvent.PlayerLoggedOutEvent.class, event -> {
                    YaccInteractions.forget(event.getEntity());
                    de.joernott.yacc.elevator.ElevatorTravel.forget(event.getEntity());
                });
    }
}
//?}
