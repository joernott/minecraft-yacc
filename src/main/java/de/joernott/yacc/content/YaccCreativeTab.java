package de.joernott.yacc.content;

import de.joernott.yacc.Yacc;
import de.joernott.yacc.platform.Platform;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;

/**
 * The creative tab "yacc". Items add themselves with {@link #add}; the tab shows them in that order. Items
 * that are turned off in the configuration are left out by their {@code shown} condition.
 */
public final class YaccCreativeTab {
    private static final List<Entry> ENTRIES = new ArrayList<>();
    private static Supplier<CreativeModeTab> tab;

    private YaccCreativeTab() {}

    public static void register() {
        tab = Platform.INSTANCE.register(BuiltInRegistries.CREATIVE_MODE_TAB, Yacc.MOD_ID, () -> CreativeModeTab.builder(
                        CreativeModeTab.Row.TOP, 0)
                .title(Component.translatable("itemGroup.yacc"))
                .icon(YaccCreativeTab::icon)
                .displayItems((parameters, output) -> {
                    for (Entry entry : ENTRIES) {
                        if (entry.shown().get()) {
                            output.accept(entry.item().get());
                        }
                    }
                })
                .build());
    }

    /** Adds an item to the tab. */
    public static void add(Supplier<? extends ItemLike> item, Supplier<Boolean> shown) {
        ENTRIES.add(new Entry(item, shown));
    }

    /** The registered tab. Only after the registration. */
    public static CreativeModeTab tab() {
        return tab.get();
    }

    private static ItemStack icon() {
        return ENTRIES.isEmpty()
                ? new ItemStack(Items.BRICKS)
                : new ItemStack(ENTRIES.get(0).item().get());
    }

    private record Entry(Supplier<? extends ItemLike> item, Supplier<Boolean> shown) {}
}
