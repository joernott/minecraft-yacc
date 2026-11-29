package de.joernott.yacc.gametest;

import de.joernott.yacc.Yacc;
import de.joernott.yacc.content.YaccCreativeTab;
import de.joernott.yacc.core.config.YaccConfig;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTestHelper;

/**
 * GameTests that check that the mod is loaded and initialized. The loader-specific classes in
 * {@code gametest.neoforge} register them with the GameTest framework.
 */
public final class SmokeTests {
    /** Structure for tests that don't need any blocks: a single air block. */
    public static final String EMPTY_STRUCTURE = Yacc.MOD_ID + ":empty";

    private SmokeTests() {}

    public static void modIsInitialized(GameTestHelper helper) {
        helper.assertTrue(Yacc.config() != null, "The configuration is not loaded");
        helper.assertTrue(
                Yacc.config().get(YaccConfig.MAX_DOOR_SIZE) >= 1, "The maximum door size is below 1");
        helper.assertTrue(
                BuiltInRegistries.CREATIVE_MODE_TAB.getKey(YaccCreativeTab.tab()) != null,
                "The creative tab is not registered");
        helper.succeed();
    }
}
