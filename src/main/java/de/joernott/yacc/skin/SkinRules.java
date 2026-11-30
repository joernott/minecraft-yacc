package de.joernott.yacc.skin;

import de.joernott.yacc.Yacc;
import de.joernott.yacc.block.CopycatBlock;
import de.joernott.yacc.content.YaccTags;
import de.joernott.yacc.core.config.YaccConfig;
import de.joernott.yacc.core.skin.SkinSlot;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.IronBarsBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;

/** Which blocks are allowed as skins (concept, "Allowed skins"). */
public final class SkinRules {
    private SkinRules() {}

    /** True if the item may be put into a slot of this kind. */
    public static boolean isAllowed(ItemStack stack, SkinSlot.Kind kind) {
        return stack.getItem() instanceof BlockItem blockItem && isAllowed(blockItem.getBlock(), kind);
    }

    /** True if the block may be the skin of a slot of this kind. */
    public static boolean isAllowed(Block block, SkinSlot.Kind kind) {
        if (block instanceof CopycatBlock) {
            return false;
        }
        BlockState state = block.defaultBlockState();
        List<String> blacklist = Yacc.config().get(YaccConfig.SKIN_BLACKLIST);
        if (state.is(YaccTags.SKIN_BLACKLIST) || matches(block, blacklist)) {
            return false;
        }
        List<String> whitelist = Yacc.config().get(YaccConfig.SKIN_WHITELIST);
        if (state.is(YaccTags.SKIN_WHITELIST) || matches(block, whitelist)) {
            return true;
        }
        if (kind == SkinSlot.Kind.DOOR
                && (state.is(YaccTags.DOOR_SKINS) || matches(block, Yacc.config().get(YaccConfig.DOOR_SKINS)))) {
            return true;
        }
        if (kind == SkinSlot.Kind.GLASS && block instanceof IronBarsBlock && state.is(YaccTags.GLASS_PANES)) {
            return true;
        }
        return isFullBlock(state);
    }

    /** A block whose model is a full cube and that has no block entity. */
    static boolean isFullBlock(BlockState state) {
        if (state.getBlock() instanceof EntityBlock || state.getRenderShape() != RenderShape.MODEL) {
            return false;
        }
        return Block.isShapeFullBlock(state.getShape(EmptyBlockGetter.INSTANCE, BlockPos.ZERO));
    }

    private static boolean matches(Block block, List<String> entries) {
        if (entries.isEmpty()) {
            return false;
        }
        ResourceLocation id = BuiltInRegistries.BLOCK.getKey(block);
        BlockState state = block.defaultBlockState();
        for (String entry : entries) {
            if (entry.startsWith("#")) {
                ResourceLocation tag = ResourceLocation.tryParse(entry.substring(1));
                if (tag != null && state.is(TagKey.create(Registries.BLOCK, tag))) {
                    return true;
                }
            } else if (entry.equals(id.toString())) {
                return true;
            }
        }
        return false;
    }
}
