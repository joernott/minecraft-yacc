package de.joernott.yacc.platform.fabric;

//? if fabric {
/*import de.joernott.yacc.Yacc;
import de.joernott.yacc.blockentity.CopycatBlockEntity;
import de.joernott.yacc.skin.YaccInteractions;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerBlockEntityEvents;
import net.fabricmc.fabric.api.event.player.AttackBlockCallback;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.resource.conditions.v1.ResourceConditions;
import net.minecraft.world.InteractionResult;

/^* Entry point for Fabric (sprint 14): the mod, and the events that NeoForge has as hooks. ^/
public class YaccFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        Yacc.init();
        ResourceConditions.register(ConfigCondition.TYPE);
        // Lightning finds the yacc rods like Minecraft's, and powers them when it strikes (sprint 20)
        de.joernott.yacc.block.LightningRodBlock.registerPointsOfInterest(
                java.util.List.of(de.joernott.yacc.content.YaccBlocks.LIGHTNING_ROD.get()));
        net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents.ENTITY_LOAD.register(
                de.joernott.yacc.block.LightningRodBlock::onEntityJoin);
        de.joernott.yacc.block.CopycatBlock.precomputeShapes(de.joernott.yacc.content.YaccBlocks.copycats());

        UseBlockCallback.EVENT.register((player, level, hand, hit) ->
                YaccInteractions.rightClick(player, level, hit.getBlockPos(), hand, hit)
                        ? de.joernott.yacc.compat.Compat.success(level)
                        : InteractionResult.PASS);

        // Left-click while sneaking with an empty hand turns the texture, with the paintbrush it paints, instead of
        // breaking the block; the client stops breaking it, the server does the rest
        AttackBlockCallback.EVENT.register((player, level, hand, pos, direction) -> {
            if (!YaccInteractions.handlesLeftClick(player, level, pos)) {
                return InteractionResult.PASS;
            }
            if (!level.isClientSide()) {
                YaccInteractions.leftClick(player, level, pos, direction);
            }
            return InteractionResult.SUCCESS;
        });

        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> {
            YaccInteractions.forget(handler.player);
            de.joernott.yacc.elevator.ElevatorTravel.forget(handler.player);
        });

        // NeoForge calls onLoad of block entities; Fabric has events
        ServerBlockEntityEvents.BLOCK_ENTITY_LOAD.register((entity, level) -> {
            if (entity instanceof CopycatBlockEntity copycat) {
                copycat.loaded();
            }
        });
        ServerBlockEntityEvents.BLOCK_ENTITY_UNLOAD.register((entity, level) -> {
            if (entity instanceof CopycatBlockEntity) {
                FabricPlatform.forgetLight(level, entity.getBlockPos());
            }
        });
    }
}
*///?}
