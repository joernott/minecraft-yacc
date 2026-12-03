package de.joernott.yacc.skin;

import de.joernott.yacc.block.CopycatBlock;
import de.joernott.yacc.content.YaccTags;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * Clicks on yacc blocks that the blocks themselves don't see: wrenches (also while sneaking, when Minecraft
 * doesn't ask the block) and shift-left-click with an empty hand. The loader-specific code calls these methods
 * from its events.
 */
public final class YaccInteractions {
    /**
     * Holding the mouse button sends a new "start" every few ticks. A start within this many ticks after the
     * previous one of the same player continues the same click and doesn't rotate again.
     */
    static final int HOLD_TICKS = 6;

    private static final Map<UUID, Long> LAST_LEFT_CLICK = new ConcurrentHashMap<>();

    private YaccInteractions() {}

    /**
     * Right-click on a block. With a wrench on a yacc block: rotates the texture of the clicked face, or the
     * block while sneaking. Returns true if the click was handled and the normal use must be cancelled.
     */
    public static boolean rightClick(Player player, Level level, BlockPos pos, InteractionHand hand, BlockHitResult hit) {
        ItemStack stack = player.getItemInHand(hand);
        if (Paintbrush.is(stack)) {
            // The paintbrush (sprint 24): shift-right-click resets it, right-click picks up
            if (player.isShiftKeyDown()) {
                Paintbrush.reset(level, player, stack);
                return true;
            }
            return Paintbrush.pickUp(level, pos, player, stack);
        }
        if (!stack.is(YaccTags.WRENCHES) || !(level.getBlockState(pos).getBlock() instanceof CopycatBlock)) {
            return false;
        }
        return player.isShiftKeyDown() ? SkinActions.rotateBlock(level, pos, player) : SkinActions.rotateTexture(level, pos, hit);
    }

    /**
     * True if a left-click on this block is handled by yacc instead of breaking the block: on a yacc block, sneaking
     * with an empty main hand (rotates a texture) or with the paintbrush (paints, sprint 24).
     */
    public static boolean handlesLeftClick(Player player, Level level, BlockPos pos) {
        ItemStack stack = player.getMainHandItem();
        if (!(level.getBlockState(pos).getBlock() instanceof CopycatBlock)) {
            // The paintbrush also paints the copycats of Create (sprint 25)
            return Paintbrush.is(stack) && CreateCopycats.is(level, pos);
        }
        return Paintbrush.is(stack) || (player.isShiftKeyDown() && stack.isEmpty());
    }

    /**
     * A left-click handled by yacc, on the server: paints with the brush, or rotates the texture of the clicked face.
     * Once per click, not again while the button is held.
     */
    public static void leftClick(Player player, Level level, BlockPos pos, Direction face) {
        long now = level.getGameTime();
        Long last = LAST_LEFT_CLICK.put(player.getUUID(), now);
        if (last != null && now - last <= HOLD_TICKS && now >= last) {
            return;
        }
        ItemStack stack = player.getMainHandItem();
        if (Paintbrush.is(stack)) {
            Paintbrush.leftClick(level, pos, player, stack);
        } else {
            SkinActions.rotateTexture(level, pos, hitOf(player, pos, face));
        }
    }

    /** Forgets the clicks of a player who left. */
    public static void forget(Player player) {
        LAST_LEFT_CLICK.remove(player.getUUID());
    }

    /** Where the player looks at the block; the center of the clicked side if the ray misses it. */
    private static BlockHitResult hitOf(Player player, BlockPos pos, Direction face) {
        HitResult hit = player.pick(player.blockInteractionRange() + 1, 1, false);
        if (hit instanceof BlockHitResult blockHit
                && blockHit.getType() == HitResult.Type.BLOCK
                && blockHit.getBlockPos().equals(pos)) {
            return blockHit;
        }
        Vec3 center = Vec3.atCenterOf(pos).add(Vec3.atLowerCornerOf(face.getNormal()).scale(0.5));
        return new BlockHitResult(center, face, pos, false);
    }
}
