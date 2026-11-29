package de.joernott.yacc.platform.neoforge;

//? if neoforge {
import de.joernott.yacc.client.YaccClient;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;

/** Client setup on NeoForge. Only loaded on the physical client. */
public final class YaccNeoForgeClient {
    private YaccNeoForgeClient() {}

    public static void init(IEventBus modEventBus) {
        modEventBus.addListener(FMLClientSetupEvent.class, event -> event.enqueueWork(YaccClient::init));
    }
}
//?}
