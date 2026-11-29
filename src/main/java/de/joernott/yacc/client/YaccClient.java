package de.joernott.yacc.client;

import de.joernott.yacc.Yacc;

/** Loader-independent client setup: screens, renderers and models are registered here from sprint 2 on. */
public final class YaccClient {
    private YaccClient() {}

    public static void init() {
        Yacc.LOGGER.debug("yacc client initialized");
        RenderCheck.init();
    }
}
