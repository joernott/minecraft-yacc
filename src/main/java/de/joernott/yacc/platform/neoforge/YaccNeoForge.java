package de.joernott.yacc.platform.neoforge;

//? if neoforge {
import de.joernott.yacc.Yacc;
import de.joernott.yacc.platform.Platform;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;

/** Entry point for NeoForge. */
@Mod(Yacc.MOD_ID)
public class YaccNeoForge {
    public YaccNeoForge(IEventBus modEventBus, ModContainer modContainer) {
        NeoForgePlatform.setModEventBus(modEventBus);
        Yacc.init();
        NeoForgeEvents.register(modEventBus);
        if (Platform.INSTANCE.isClient()) {
            YaccNeoForgeClient.init(modEventBus);
        }
        //? if >=1.21.11 {
        /*de.joernott.yacc.gametest.neoforge.GameTestRegistration.register(modEventBus);
        *///?}
    }
}
//?}
