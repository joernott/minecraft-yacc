package de.joernott.yacc.platform.fabric;

//? if fabric {
/*import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import de.joernott.yacc.Yacc;
import net.fabricmc.fabric.api.resource.conditions.v1.ResourceCondition;
import net.fabricmc.fabric.api.resource.conditions.v1.ResourceConditionType;
import org.jetbrains.annotations.Nullable;

/^*
 * Recipe condition {@code {"condition": "yacc:config", "option": "enableWrench"}} in {@code fabric:load_conditions}:
 * true if the boolean option of the configuration is on (like the NeoForge condition of the same name).
 ^/
public record ConfigCondition(String option) implements ResourceCondition {
    public static final MapCodec<ConfigCondition> CODEC = RecordCodecBuilder.mapCodec(
            builder -> builder.group(Codec.STRING.fieldOf("option").forGetter(ConfigCondition::option))
                    .apply(builder, ConfigCondition::new));

    public static final ResourceConditionType<ConfigCondition> TYPE =
            ResourceConditionType.create(Yacc.id("config"), CODEC);

    @Override
    public ResourceConditionType<?> getType() {
        return TYPE;
    }

    @Override
    //? if >=1.21.11 {
    /^public boolean test(@Nullable net.minecraft.resources.RegistryOps.RegistryInfoLookup registries) {
    ^///?} else {
    public boolean test(@Nullable net.minecraft.core.HolderLookup.Provider registries) {
    //?}
        return Yacc.configEnabled(option);
    }
}
*///?}
