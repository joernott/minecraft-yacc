package de.joernott.yacc.core.config;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Properties;
import java.util.regex.Pattern;

/**
 * The settings of the mod, stored in the configuration file {@code yacc.properties}.
 *
 * <p>A missing file is created with the default values. Invalid or unknown entries don't stop the
 * mod: they are reported as {@link #problems()} and the default value is used instead.
 */
public final class YaccConfig {
    public static final String FILE_NAME = "yacc.properties";

    /** Blocks (IDs or {@code #tags}) that are allowed as skins in addition to the rules of the mod. */
    public static final IdListSetting SKIN_WHITELIST = new IdListSetting(
            "skinWhitelist",
            "Blocks allowed as skins in addition to the full blocks without block entity, separated by commas.",
            "Block IDs (minecraft:glass) or block tags (#minecraft:leaves).");

    /** Blocks (IDs or {@code #tags}) that are never allowed as skins. */
    public static final IdListSetting SKIN_BLACKLIST = new IdListSetting(
            "skinBlacklist",
            "Blocks never allowed as skins, separated by commas. Block IDs or block tags.",
            "The blacklist wins over the whitelist.");

    /** Blocks (IDs or {@code #tags}) that door blocks accept as skins in addition to the tag {@code yacc:door_skins}. */
    public static final IdListSetting DOOR_SKINS = new IdListSetting(
            "doorSkins",
            "Blocks door blocks accept as skins in addition to the full blocks and the tag yacc:door_skins",
            "(doors, trapdoors, glass panes, iron bars), separated by commas. Block IDs or block tags.");

    public static final BooleanSetting LIGHT_FROM_SKINS =
            new BooleanSetting("lightFromSkins", true, "yacc blocks emit the light level of their brightest skin.");

    public static final BooleanSetting ENABLE_WRENCH = new BooleanSetting(
            "enableWrench",
            true,
            "The yacc wrench has a recipe and is shown in the creative tab.",
            "Wrenches of other mods (tag c:tools/wrench) work in any case.");

    public static final BooleanSetting ENABLE_GRANITE_ALLOY = new BooleanSetting(
            "enableGraniteAlloy", true, "Granite alloy has a recipe and is shown in the creative tab.");

    public static final BooleanSetting ENABLE_STONE_ALLOY =
            new BooleanSetting("enableStoneAlloy", true, "Stone alloy has a recipe and is shown in the creative tab.");

    public static final IntSetting MAX_DOOR_SIZE =
            new IntSetting("maxDoorSize", 16, 1, 64, "Maximum width and height of a door in blocks (1 to 64).");

    public static final IntSetting BRUSH_FLOOD_LIMIT = new IntSetting(
            "brushFloodLimit",
            256,
            1,
            4096,
            "Maximum number of blocks the paintbrush paints with one sneaking left-click (1 to 4096).");

    /** All settings in the order they are written to the file. */
    public static final List<Setting<?>> SETTINGS = List.of(
            SKIN_WHITELIST,
            SKIN_BLACKLIST,
            DOOR_SKINS,
            LIGHT_FROM_SKINS,
            ENABLE_WRENCH,
            ENABLE_GRANITE_ALLOY,
            ENABLE_STONE_ALLOY,
            MAX_DOOR_SIZE,
            BRUSH_FLOOD_LIMIT);

    private final Map<Setting<?>, Object> values = new LinkedHashMap<>();
    private final List<String> problems = new ArrayList<>();

    private YaccConfig() {
        for (Setting<?> setting : SETTINGS) {
            values.put(setting, setting.defaultValue());
        }
    }

    /** A configuration with the default values. */
    public static YaccConfig defaults() {
        return new YaccConfig();
    }

    /**
     * Loads the configuration from {@code directory/yacc.properties}. If the file doesn't exist, it is
     * created with the default values.
     */
    public static YaccConfig load(Path directory) throws IOException {
        Path file = directory.resolve(FILE_NAME);
        YaccConfig config = new YaccConfig();
        if (!Files.exists(file)) {
            Files.createDirectories(directory);
            try (Writer writer = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
                config.write(writer);
            }
            return config;
        }
        try (Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            config.read(reader);
        }
        return config;
    }

    /** Reads the settings in the {@link Properties} format. */
    public void read(Reader reader) throws IOException {
        Properties properties = new Properties();
        properties.load(reader);
        for (String key : properties.stringPropertyNames()) {
            if (SETTINGS.stream().noneMatch(s -> s.key().equals(key))) {
                problems.add("Unknown setting '" + key + "' is ignored.");
            }
        }
        for (Setting<?> setting : SETTINGS) {
            String text = properties.getProperty(setting.key());
            if (text == null) {
                continue;
            }
            try {
                values.put(setting, setting.parse(text.trim()));
            } catch (IllegalArgumentException e) {
                problems.add("Invalid value '" + text.trim() + "' for setting '" + setting.key() + "': "
                        + e.getMessage() + " The default value " + formatDefault(setting)
                        + " is used.");
            }
        }
    }

    /** Writes all settings with their descriptions. */
    public void write(Writer writer) throws IOException {
        writer.write("# Configuration of the yacc mod\n");
        for (Setting<?> setting : SETTINGS) {
            writer.write("\n");
            for (String line : setting.description()) {
                writer.write("# " + line + "\n");
            }
            writer.write("# Default: " + formatDefault(setting) + "\n");
            writer.write(setting.key() + "=" + formatValue(setting) + "\n");
        }
    }

    private static <T> String formatDefault(Setting<T> setting) {
        return setting.format(setting.defaultValue());
    }

    private <T> String formatValue(Setting<T> setting) {
        return setting.format(get(setting));
    }

    /** The value of a setting. */
    public <T> T get(Setting<T> setting) {
        return setting.type().cast(values.get(setting));
    }

    /** Problems found while reading the file, e.g. invalid values. Empty if the file was valid. */
    public List<String> problems() {
        return List.copyOf(problems);
    }

    /** A setting of the configuration file. */
    public sealed interface Setting<T> permits IntSetting, BooleanSetting, IdListSetting {
        String key();

        T defaultValue();

        List<String> description();

        Class<T> type();

        /** Parses the value from the file. Throws {@link IllegalArgumentException} if it is invalid. */
        T parse(String text);

        /** The value as it is written to the file. */
        default String format(T value) {
            return String.valueOf(value);
        }
    }

    /** An integer setting with a range. */
    public record IntSetting(String key, Integer defaultValue, int min, int max, List<String> description)
            implements Setting<Integer> {
        IntSetting(String key, int defaultValue, int min, int max, String... description) {
            this(key, defaultValue, min, max, List.of(description));
        }

        @Override
        public Class<Integer> type() {
            return Integer.class;
        }

        @Override
        public Integer parse(String text) {
            int value;
            try {
                value = Integer.parseInt(text);
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("It is not an integer.");
            }
            if (value < min || value > max) {
                throw new IllegalArgumentException("It must be between " + min + " and " + max + ".");
            }
            return value;
        }
    }

    /** A boolean setting. */
    public record BooleanSetting(String key, Boolean defaultValue, List<String> description)
            implements Setting<Boolean> {
        BooleanSetting(String key, boolean defaultValue, String... description) {
            this(key, defaultValue, List.of(description));
        }

        @Override
        public Class<Boolean> type() {
            return Boolean.class;
        }

        @Override
        public Boolean parse(String text) {
            return switch (text.toLowerCase(Locale.ROOT)) {
                case "true" -> true;
                case "false" -> false;
                default -> throw new IllegalArgumentException("It must be true or false.");
            };
        }
    }

    /**
     * A comma-separated list of resource IDs ({@code namespace:path}) and tags ({@code #namespace:path}).
     * An ID without namespace gets {@code minecraft}. The default is the empty list.
     */
    @SuppressWarnings("unchecked")
    public record IdListSetting(String key, List<String> description) implements Setting<List<String>> {
        private static final Pattern ID = Pattern.compile("#?[a-z0-9_.-]+:[a-z0-9_./-]+");

        IdListSetting(String key, String... description) {
            this(key, List.of(description));
        }

        @Override
        public List<String> defaultValue() {
            return List.of();
        }

        @Override
        public Class<List<String>> type() {
            return (Class<List<String>>) (Class<?>) List.class;
        }

        @Override
        public List<String> parse(String text) {
            if (text.isEmpty()) {
                return List.of();
            }
            List<String> ids = new ArrayList<>();
            for (String part : Arrays.asList(text.split(","))) {
                String id = part.trim().toLowerCase(Locale.ROOT);
                if (id.isEmpty()) {
                    continue;
                }
                boolean tag = id.startsWith("#");
                String name = tag ? id.substring(1) : id;
                if (!name.contains(":")) {
                    name = "minecraft:" + name;
                }
                String normalized = (tag ? "#" : "") + name;
                if (!ID.matcher(normalized).matches()) {
                    throw new IllegalArgumentException("'" + part.trim() + "' is not a block ID or tag.");
                }
                ids.add(normalized);
            }
            return List.copyOf(ids);
        }

        @Override
        public String format(List<String> value) {
            return String.join(",", value);
        }
    }
}
