package de.joernott.yacc.content;

import de.joernott.yacc.Yacc;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

/** The tags the mod uses. */
public final class YaccTags {
    /** Blocks that are allowed as skins although they are not full blocks. */
    public static final TagKey<Block> SKIN_WHITELIST = block(Yacc.id("skin_whitelist"));
    /** Blocks that are never allowed as skins. */
    public static final TagKey<Block> SKIN_BLACKLIST = block(Yacc.id("skin_blacklist"));
    /** Blocks that door blocks accept as skins in addition to full blocks. */
    public static final TagKey<Block> DOOR_SKINS = block(Yacc.id("door_skins"));
    /** Glass panes, accepted by glass slots. */
    public static final TagKey<Block> GLASS_PANES = block(ResourceLocation.fromNamespaceAndPath("c", "glass_panes"));

    /** Wrenches of all mods. */
    public static final TagKey<Item> WRENCHES = item(ResourceLocation.fromNamespaceAndPath("c", "tools/wrench"));

    private YaccTags() {}

    private static TagKey<Block> block(ResourceLocation id) {
        return TagKey.create(Registries.BLOCK, id);
    }

    private static TagKey<Item> item(ResourceLocation id) {
        return TagKey.create(Registries.ITEM, id);
    }
}
