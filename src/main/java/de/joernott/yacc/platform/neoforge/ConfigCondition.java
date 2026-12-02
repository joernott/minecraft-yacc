package de.joernott.yacc.platform.neoforge;

//? if neoforge {
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import de.joernott.yacc.Yacc;
import de.joernott.yacc.core.config.YaccConfig;
import net.neoforged.neoforge.common.conditions.ICondition;

/**
 * Recipe condition {@code {"type": "yacc:config", "option": "enableWrench"}}: true if the boolean option of the
 * configuration is on. Unknown options are false.
 */
public record ConfigCondition(String option) implements ICondition {
    public static final MapCodec<ConfigCondition> CODEC = RecordCodecBuilder.mapCodec(
            builder -> builder.group(Codec.STRING.fieldOf("option").forGetter(ConfigCondition::option))
                    .apply(builder, ConfigCondition::new));

    @Override
    public boolean test(IContext context) {
        return Yacc.configEnabled(option);
    }

    @Override
    public MapCodec<? extends ICondition> codec() {
        return CODEC;
    }
}
//?}
