package de.joernott.yacc.gametest.neoforge;

//? if neoforge {
import de.joernott.yacc.Yacc;
import de.joernott.yacc.gametest.SmokeTests;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** Registers the GameTests with NeoForge, which finds this class by its annotation. */
@GameTestHolder(Yacc.MOD_ID)
@PrefixGameTestTemplate(false)
public class NeoForgeGameTests {
    @GameTest(template = "empty")
    public static void modIsInitialized(GameTestHelper helper) {
        SmokeTests.modIsInitialized(helper);
    }
}
//?}
