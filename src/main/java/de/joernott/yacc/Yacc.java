package de.joernott.yacc;

import de.joernott.yacc.content.YaccBlockEntities;
import de.joernott.yacc.content.YaccBlocks;
import de.joernott.yacc.content.YaccCreativeTab;
import de.joernott.yacc.content.YaccItems;
import de.joernott.yacc.content.YaccMenus;
import de.joernott.yacc.core.config.YaccConfig;
import de.joernott.yacc.platform.Platform;
import java.io.IOException;
import net.minecraft.resources.ResourceLocation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Loader-independent entry point of the mod. The loader-specific entry points call {@link #init()}. */
public final class Yacc {
    public static final String MOD_ID = "yacc";
    public static final String VERSION = /*$ mod_version*/ "0.6.0";
    public static final String MINECRAFT = /*$ minecraft*/ "1.21.1";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    private static YaccConfig config = YaccConfig.defaults();

    private Yacc() {}

    /** Initializes the mod. Called once by the loader-specific entry point. */
    public static void init() {
        LOGGER.info("yacc {} for Minecraft {} on {}", VERSION, MINECRAFT, Platform.INSTANCE.loaderName());
        config = loadConfig();
        YaccCreativeTab.register();
        YaccBlocks.register();
        YaccBlockEntities.register();
        YaccItems.register();
        YaccMenus.register();
        de.joernott.yacc.filter.SetFilterPayload.register();
        de.joernott.yacc.elevator.ElevatorPayload.register();
    }

    /** The configuration of the mod. */
    public static YaccConfig config() {
        return config;
    }

    /** Replaces the configuration. Only for GameTests, which try other settings and restore the original. */
    public static void useConfig(YaccConfig newConfig) {
        config = newConfig;
    }

    /**
     * True if the boolean option of the configuration is on; false for unknown options. Used by the recipe condition
     * {@code yacc:config} of both loaders.
     */
    public static boolean configEnabled(String option) {
        for (YaccConfig.Setting<?> setting : YaccConfig.SETTINGS) {
            if (setting.key().equals(option) && setting instanceof YaccConfig.BooleanSetting booleanSetting) {
                return config.get(booleanSetting);
            }
        }
        LOGGER.warn("Recipe condition yacc:config with unknown option {}", option);
        return false;
    }

    /** An identifier in the namespace of the mod. */
    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }

    private static YaccConfig loadConfig() {
        try {
            YaccConfig loaded = YaccConfig.load(Platform.INSTANCE.configDir());
            for (String problem : loaded.problems()) {
                LOGGER.warn("Configuration file {}: {}", YaccConfig.FILE_NAME, problem);
            }
            return loaded;
        } catch (IOException e) {
            LOGGER.error("Can't read the configuration file {}, using the default values", YaccConfig.FILE_NAME, e);
            return YaccConfig.defaults();
        }
    }
}
