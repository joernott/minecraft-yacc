package de.joernott.yacc.core.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.StringReader;
import java.io.StringWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class YaccConfigTest {
    @Test
    void defaultsMatchTheConcept() {
        YaccConfig config = YaccConfig.defaults();
        assertEquals(List.of(), config.get(YaccConfig.SKIN_WHITELIST));
        assertEquals(List.of(), config.get(YaccConfig.SKIN_BLACKLIST));
        assertTrue(config.get(YaccConfig.LIGHT_FROM_SKINS));
        assertTrue(config.get(YaccConfig.ENABLE_WRENCH));
        assertTrue(config.get(YaccConfig.ENABLE_GRANITE_ALLOY));
        assertTrue(config.get(YaccConfig.ENABLE_STONE_ALLOY));
        assertEquals(16, config.get(YaccConfig.MAX_DOOR_SIZE));
    }

    @Test
    void missingFileIsCreatedWithTheDefaults(@TempDir Path directory) throws IOException {
        YaccConfig.load(directory);
        String text = Files.readString(directory.resolve(YaccConfig.FILE_NAME));
        assertTrue(text.contains("maxDoorSize=16"));
        assertTrue(text.contains("skinWhitelist=\n"));
        assertTrue(text.contains("enableWrench=true"));
    }

    @Test
    void valuesAreRead() throws IOException {
        YaccConfig config = read("skinWhitelist=glass, #minecraft:leaves\n" + "skinBlacklist=create:gearbox\n"
                + "enableWrench=false\n" + "maxDoorSize=32\n");
        assertEquals(List.of("minecraft:glass", "#minecraft:leaves"), config.get(YaccConfig.SKIN_WHITELIST));
        assertEquals(List.of("create:gearbox"), config.get(YaccConfig.SKIN_BLACKLIST));
        assertEquals(false, config.get(YaccConfig.ENABLE_WRENCH));
        assertEquals(32, config.get(YaccConfig.MAX_DOOR_SIZE));
        assertEquals(List.of(), config.problems());
    }

    @Test
    void invalidValuesKeepTheDefaultAndAreReported() throws IOException {
        YaccConfig config = read("maxDoorSize=0\nlightFromSkins=maybe\nskinBlacklist=Not A Block\nfoo=1\n");
        assertEquals(16, config.get(YaccConfig.MAX_DOOR_SIZE));
        assertTrue(config.get(YaccConfig.LIGHT_FROM_SKINS));
        assertEquals(List.of(), config.get(YaccConfig.SKIN_BLACKLIST));
        assertEquals(4, config.problems().size(), config.problems().toString());
    }

    @Test
    void writtenFileCanBeReadAgain() throws IOException {
        YaccConfig config = read("skinWhitelist=minecraft:glass,#c:glass_blocks\nmaxDoorSize=8\n");
        StringWriter writer = new StringWriter();
        config.write(writer);
        YaccConfig again = read(writer.toString());
        assertEquals(config.get(YaccConfig.SKIN_WHITELIST), again.get(YaccConfig.SKIN_WHITELIST));
        assertEquals(8, again.get(YaccConfig.MAX_DOOR_SIZE));
        assertEquals(List.of(), again.problems());
    }

    private static YaccConfig read(String text) throws IOException {
        YaccConfig config = YaccConfig.defaults();
        config.read(new StringReader(text));
        return config;
    }
}
