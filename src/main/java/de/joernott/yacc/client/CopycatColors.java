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
        Skin skin = entity.skin(slots.get(slotIndex).id());
        BlockState skinState = skin.blockState();
        if (skinState == null) {
            return -1;
        }
        return Minecraft.getInstance()
                .getBlockColors()
                .getColor(skinState, level, pos, tintIndex % CopycatQuads.TINT_FACTOR);
    }
}
