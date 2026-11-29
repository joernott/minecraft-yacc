package de.joernott.yacc.content;

import de.joernott.yacc.menu.CopycatMenu;
import de.joernott.yacc.platform.Platform;
import java.util.function.Supplier;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.inventory.MenuType;

/** The menu types of the mod. */
public final class YaccMenus {
    public static Supplier<MenuType<CopycatMenu>> COPYCAT;

    private YaccMenus() {}

    public static void register() {
        COPYCAT = Platform.INSTANCE.register(
                BuiltInRegistries.MENU, "copycat", () -> Platform.INSTANCE.menuType(CopycatMenu::client));
    }
}
