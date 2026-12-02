package de.joernott.yacc.mixin.fabric;

//? if fabric {
/*import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import de.joernott.yacc.block.CopycatBlock;
import de.joernott.yacc.platform.fabric.FabricPlatform;
import net.minecraft.world.level.lighting.BlockLightEngine;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/^*
 * Light from skins on Fabric (task 14.3): the light a block emits comes from its state, but the light of a yacc block
 * comes from its skins, which are in its block entity. NeoForge asks the block with the position; on Fabric this
 * mixin asks {@link FabricPlatform} for the light set at the position.
 ^/
@Mixin(BlockLightEngine.class)
public abstract class BlockLightEngineMixin {
    @ModifyExpressionValue(
            method = "getEmission",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/level/block/state/BlockState;getLightEmission()I"))
    private int yacc$lightFromSkins(int original, long pos, BlockState state) {
        if (!(state.getBlock() instanceof CopycatBlock)) {
            return original;
        }
        Object level = ((LightEngineAccessor) (Object) this).yacc$chunkSource().getLevel();
        return Math.max(original, FabricPlatform.light((net.minecraft.world.level.BlockGetter) level, pos));
    }
}
*///?}
