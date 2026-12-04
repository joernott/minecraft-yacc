package de.joernott.yacc.content;

import de.joernott.yacc.Yacc;
import de.joernott.yacc.core.config.YaccConfig;
import de.joernott.yacc.platform.Platform;
import java.util.function.Supplier;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

/** The items of the mod. */
public final class YaccItems {
    public static Supplier<Item> WRENCH;
    public static Supplier<Item> PAINTBRUSH;
    public static Supplier<Item> GRANITE_ALLOY;
    public static Supplier<Item> STONE_ALLOY;
    /** Vanilla has copper nuggets only from 1.21.9 on (concept, "Recipes"). */
    public static Supplier<Item> COPPER_NUGGET;

    public static Supplier<Item> TEST_CUBE;
    public static Supplier<Item> ROOF;
    public static Supplier<Item> WINDOW_ROOF;
    public static Supplier<Item> TOP_ROOF;
    public static Supplier<Item> STEEP_ROOF_LOWER;
    public static Supplier<Item> STEEP_ROOF_UPPER;
    public static Supplier<Item> STEEP_TOP_ROOF;
    public static Supplier<Item> WIDE_ROOF_LOWER;
    public static Supplier<Item> WIDE_ROOF_UPPER;
    public static Supplier<Item> WIDE_TOP_ROOF;
    public static Supplier<Item> SHINGLED_ROOF;
    public static Supplier<Item> SHINGLED_TOP_ROOF;
    public static Supplier<Item> SHINGLED_STEEP_ROOF_LOWER;
    public static Supplier<Item> SHINGLED_STEEP_ROOF_UPPER;
    public static Supplier<Item> SHINGLED_STEEP_TOP_ROOF;
    public static Supplier<Item> SHINGLED_WIDE_ROOF_LOWER;
    public static Supplier<Item> SHINGLED_WIDE_ROOF_UPPER;
    public static Supplier<Item> SHINGLED_WIDE_TOP_ROOF;
    public static Supplier<Item> DOOR_HINGE;
    public static Supplier<Item> DOOR_EXTENSION;
    public static Supplier<Item> FILTER_BLOCK;
    public static Supplier<Item> LIGHTNING_ROD;
    public static Supplier<Item> ANCHOR_SLAB;
    public static Supplier<Item> ELEVATOR;

    private YaccItems() {}

    public static void register() {
        WRENCH = item("wrench", p -> new Item(p.stacksTo(1)));
        PAINTBRUSH = item("paintbrush", p -> new PaintbrushItem(p.stacksTo(1)));
        GRANITE_ALLOY = item("granite_alloy", Item::new);
        STONE_ALLOY = item("stone_alloy", Item::new);
        //? if <1.21.9 {
        // Since 1.21.9 Minecraft has its own copper nugget
        COPPER_NUGGET = item("copper_nugget", Item::new);
        //?} else {
        /*COPPER_NUGGET = () -> net.minecraft.world.item.Items.COPPER_NUGGET;
        *///?}
        TEST_CUBE = blockItem("test_cube", YaccBlocks.TEST_CUBE);
        ROOF = blockItem("roof", YaccBlocks.ROOF);
        WINDOW_ROOF = blockItem("window_roof", YaccBlocks.WINDOW_ROOF);
        TOP_ROOF = blockItem("top_roof", YaccBlocks.TOP_ROOF);
        STEEP_ROOF_LOWER = blockItem("steep_roof_lower", YaccBlocks.STEEP_ROOF_LOWER);
        STEEP_ROOF_UPPER = blockItem("steep_roof_upper", YaccBlocks.STEEP_ROOF_UPPER);
        STEEP_TOP_ROOF = blockItem("steep_top_roof", YaccBlocks.STEEP_TOP_ROOF);
        WIDE_ROOF_LOWER = blockItem("wide_roof_lower", YaccBlocks.WIDE_ROOF_LOWER);
        WIDE_ROOF_UPPER = blockItem("wide_roof_upper", YaccBlocks.WIDE_ROOF_UPPER);
        WIDE_TOP_ROOF = blockItem("wide_top_roof", YaccBlocks.WIDE_TOP_ROOF);
        SHINGLED_ROOF = blockItem("shingled_roof", YaccBlocks.SHINGLED_ROOF);
        SHINGLED_TOP_ROOF = blockItem("shingled_top_roof", YaccBlocks.SHINGLED_TOP_ROOF);
        SHINGLED_STEEP_ROOF_LOWER = blockItem("shingled_steep_roof_lower", YaccBlocks.SHINGLED_STEEP_ROOF_LOWER);
        SHINGLED_STEEP_ROOF_UPPER = blockItem("shingled_steep_roof_upper", YaccBlocks.SHINGLED_STEEP_ROOF_UPPER);
        SHINGLED_STEEP_TOP_ROOF = blockItem("shingled_steep_top_roof", YaccBlocks.SHINGLED_STEEP_TOP_ROOF);
        SHINGLED_WIDE_ROOF_LOWER = blockItem("shingled_wide_roof_lower", YaccBlocks.SHINGLED_WIDE_ROOF_LOWER);
        SHINGLED_WIDE_ROOF_UPPER = blockItem("shingled_wide_roof_upper", YaccBlocks.SHINGLED_WIDE_ROOF_UPPER);
        SHINGLED_WIDE_TOP_ROOF = blockItem("shingled_wide_top_roof", YaccBlocks.SHINGLED_WIDE_TOP_ROOF);
        DOOR_HINGE = blockItem("door_hinge", YaccBlocks.DOOR_HINGE);
        DOOR_EXTENSION = blockItem("door_extension", YaccBlocks.DOOR_EXTENSION);
        FILTER_BLOCK = blockItem("filter_block", YaccBlocks.FILTER_BLOCK);
        LIGHTNING_ROD = blockItem("lightning_rod", YaccBlocks.LIGHTNING_ROD);
        ANCHOR_SLAB = blockItem("anchor_slab", YaccBlocks.ANCHOR_SLAB);
        ELEVATOR = blockItem("elevator", YaccBlocks.ELEVATOR);
        java.util.List<Supplier<Item>> vanes = new java.util.ArrayList<>();
        vanes.add(blockItem("weather_vane_pole", YaccBlocks.WEATHER_VANE_POLE));
        for (int i = 0; i < YaccBlocks.WEATHER_VANES.size(); i++) {
            var figure = de.joernott.yacc.core.vane.VaneShapes.Figure.values()[i];
            vanes.add(blockItem("weather_vane_" + figure.id(), YaccBlocks.WEATHER_VANES.get(i)));
        }

        YaccCreativeTab.add(ROOF, () -> true);
        YaccCreativeTab.add(WINDOW_ROOF, () -> true);
        YaccCreativeTab.add(TOP_ROOF, () -> true);
        YaccCreativeTab.add(STEEP_ROOF_LOWER, () -> true);
        YaccCreativeTab.add(STEEP_ROOF_UPPER, () -> true);
        YaccCreativeTab.add(STEEP_TOP_ROOF, () -> true);
        YaccCreativeTab.add(WIDE_ROOF_LOWER, () -> true);
        YaccCreativeTab.add(WIDE_ROOF_UPPER, () -> true);
        YaccCreativeTab.add(WIDE_TOP_ROOF, () -> true);
        YaccCreativeTab.add(SHINGLED_ROOF, () -> true);
        YaccCreativeTab.add(SHINGLED_TOP_ROOF, () -> true);
        YaccCreativeTab.add(SHINGLED_STEEP_ROOF_LOWER, () -> true);
        YaccCreativeTab.add(SHINGLED_STEEP_ROOF_UPPER, () -> true);
        YaccCreativeTab.add(SHINGLED_STEEP_TOP_ROOF, () -> true);
        YaccCreativeTab.add(SHINGLED_WIDE_ROOF_LOWER, () -> true);
        YaccCreativeTab.add(SHINGLED_WIDE_ROOF_UPPER, () -> true);
        YaccCreativeTab.add(SHINGLED_WIDE_TOP_ROOF, () -> true);
        YaccCreativeTab.add(DOOR_HINGE, () -> true);
        YaccCreativeTab.add(DOOR_EXTENSION, () -> true);
        YaccCreativeTab.add(FILTER_BLOCK, () -> true);
        YaccCreativeTab.add(LIGHTNING_ROD, () -> true);
        YaccCreativeTab.add(ANCHOR_SLAB, () -> true);
        YaccCreativeTab.add(ELEVATOR, () -> true);
        vanes.forEach(vane -> YaccCreativeTab.add(vane, () -> true));
        YaccCreativeTab.add(PAINTBRUSH, () -> true);
        YaccCreativeTab.add(WRENCH, () -> Yacc.config().get(YaccConfig.ENABLE_WRENCH));
        YaccCreativeTab.add(GRANITE_ALLOY, () -> Yacc.config().get(YaccConfig.ENABLE_GRANITE_ALLOY));
        YaccCreativeTab.add(STONE_ALLOY, () -> Yacc.config().get(YaccConfig.ENABLE_STONE_ALLOY));
        //? if <1.21.9 {
        YaccCreativeTab.add(COPPER_NUGGET, () -> true);
        //?}
    }

    /** Registers an item; since 1.21.2 the properties contain its ID. */
    private static Supplier<Item> item(String name, java.util.function.Function<Item.Properties, Item> factory) {
        return Platform.INSTANCE.register(BuiltInRegistries.ITEM, name, () -> {
            Item.Properties properties = new Item.Properties();
            //? if >=1.21.2 {
            /*properties.setId(net.minecraft.resources.ResourceKey.create(
                    net.minecraft.core.registries.Registries.ITEM, Yacc.id(name)));
            *///?}
            return factory.apply(properties);
        });
    }

    private static Supplier<Item> blockItem(String name, Supplier<? extends Block> block) {
        //? if >=1.21.2 {
        /*return item(name, properties -> new BlockItem(block.get(), properties.useBlockDescriptionPrefix()));
        *///?} else {
        return item(name, properties -> new BlockItem(block.get(), properties));
        //?}
    }
}
