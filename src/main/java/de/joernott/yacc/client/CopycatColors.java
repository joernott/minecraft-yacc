package de.joernott.yacc.client;

import de.joernott.yacc.block.CopycatBlock;
import de.joernott.yacc.blockentity.CopycatBlockEntity;
import de.joernott.yacc.core.skin.SkinSlot;
import de.joernott.yacc.skin.Skin;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/** The tint of skins like grass and leaves, registered by the loaders for all yacc blocks. */
public final class CopycatColors {
    private CopycatColors() {}

    /** The color of a tinted skin: the color of the skin block at this position, or -1 (no tint). */
    public static int color(
            BlockState state, @Nullable BlockAndTintGetter level, @Nullable BlockPos pos, int tintIndex) {
        if (level == null || pos == null || tintIndex < CopycatQuads.TINT_FACTOR) {
            return -1;
        }
        if (!(level.getBlockEntity(pos) instanceof CopycatBlockEntity entity)
                || !(state.getBlock() instanceof CopycatBlock block)) {
            return -1;
        }
        int slotIndex = tintIndex / CopycatQuads.TINT_FACTOR - 1;
        List<SkinSlot> slots = block.slots();
        if (slotIndex >= slots.size()) {
            return -1;
        }
        Skin skin = entity.shown(slots.get(slotIndex).id());
        BlockState skinState = skin.blockState();
        if (skinState == null) {
            return -1;
        }
        //? if >=26.1 {
        /*var source = Minecraft.getInstance()
                .getBlockColors()
                .getTintSource(skinState, tintIndex % CopycatQuads.TINT_FACTOR);
        return source == null ? -1 : source.colorInWorld(skinState, level, pos);
        *///?} else {
        return Minecraft.getInstance()
                .getBlockColors()
                .getColor(skinState, level, pos, tintIndex % CopycatQuads.TINT_FACTOR);
        //?}
    }

    //? if >=26.1 {
    /*/^* The tint sources of the yacc blocks: one per tint index of a skin quad (slot and tint index of the skin). ^/
    public static java.util.List<net.minecraft.client.color.block.BlockTintSource> tintSources() {
        int slots = de.joernott.yacc.content.YaccBlocks.copycats().stream()
                .mapToInt(block -> block.slots().size())
                .max()
                .orElse(1);
        var sources = new java.util.ArrayList<net.minecraft.client.color.block.BlockTintSource>();
        for (int i = 0; i < (slots + 1) * CopycatQuads.TINT_FACTOR; i++) {
            int tintIndex = i;
            sources.add(new net.minecraft.client.color.block.BlockTintSource() {
                @Override
                public int color(BlockState state) {
                    return -1;
                }

                @Override
                public int colorInWorld(BlockState state, BlockAndTintGetter level, BlockPos pos) {
                    return CopycatColors.color(state, level, pos, tintIndex);
                }
            });
        }
        return sources;
    }
    *///?}

    //? if <1.21.4 {
    /**
     * The color of the paintbrush on 1.21.1 (sprint 24): the bristles (tint index 1) show the color of the first skin
     * (white for a neutral brush), the handle is not tinted. Later versions tint by the item model definition.
     */
    public static int brushColor(net.minecraft.world.item.ItemStack stack, int tintIndex) {
        return tintIndex == 1
                ? net.minecraft.world.item.component.DyedItemColor.getOrDefault(stack, 0xFFFFFFFF) | 0xFF000000
                : -1;
    }
    //?}
}
