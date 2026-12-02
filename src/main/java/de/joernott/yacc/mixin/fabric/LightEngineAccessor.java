package de.joernott.yacc.mixin.fabric;

//? if fabric {
/*import net.minecraft.world.level.chunk.LightChunkGetter;
import net.minecraft.world.level.lighting.LightEngine;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/^* The source of the chunks of a light engine, whose level holds the light from skins ({@link BlockLightEngineMixin}). ^/
@Mixin(LightEngine.class)
public interface LightEngineAccessor {
    @Accessor("chunkSource")
    LightChunkGetter yacc$chunkSource();
}
*///?}
