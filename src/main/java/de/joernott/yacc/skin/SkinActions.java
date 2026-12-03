package de.joernott.yacc.skin;

import de.joernott.yacc.block.CopycatBlock;
import de.joernott.yacc.blockentity.CopycatBlockEntity;
import de.joernott.yacc.core.geometry.Face;
import de.joernott.yacc.core.geometry.Side;
import de.joernott.yacc.core.geometry.Vec3;
import de.joernott.yacc.core.skin.SkinSlot;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/** What players do with the skins of yacc blocks in the world (concept, "Applying and removing skins"). */
public final class SkinActions {
    private SkinActions() {}

    /** The skin slot of the face that a player clicked. */
    public static Optional<SkinSlot> slotAt(Level level, BlockPos pos, BlockHitResult hit) {
        BlockState state = level.getBlockState(pos);
        if (!(state.getBlock() instanceof CopycatBlock block)) {
            return Optional.empty();
        }
        net.minecraft.world.phys.Vec3 location = hit.getLocation();
        Vec3 local = new Vec3(location.x - pos.getX(), location.y - pos.getY(), location.z - pos.getZ());
        Face face = block.shape(state).faceAt(local, side(hit.getDirection()));
        return block.slots().stream().filter(s -> s.id().equals(Face.skinSlot(face.slot()))).findFirst();
    }

    /**
     * Right-click on a face with a block item: puts one item of the block into the slot of the face. Returns
     * false if the block is not allowed or already the skin of the slot; the item is then used normally (e.g. the
     * block is placed).
     */
    public static boolean applySkin(
            Level level, BlockPos pos, Player player, InteractionHand hand, ItemStack stack, BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof CopycatBlockEntity entity)) {
            return false;
        }
        Optional<SkinSlot> found = slotAt(level, pos, hit);
        if (found.isEmpty() || !SkinRules.isAllowed(stack, found.get().kind())) {
            return false;
        }
        SkinSlot slot = target(entity, found.get());
        if (!SkinRules.isAllowed(stack, slot.kind())) {
            return false;
        }
        Skin old = entity.skin(slot.id());
        if (!old.isEmpty() && ItemStack.isSameItemSameComponents(old.item(), stack)) {
            return false;
        }
        if (!level.isClientSide()) {
            ItemStack applied = stack.copyWithCount(1);
            entity.setSkin(slot.id(), old.withItem(applied));
            if (!player.getAbilities().instabuild) {
                stack.shrink(1);
            }
            // The replaced skin goes back to the player, also in creative mode
            if (!old.isEmpty()) {
                de.joernott.yacc.compat.Compat.giveBack(player, old.item());
            }
            playSound(level, pos, applied);
        }
        return true;
    }

    /** Rotates the texture of the clicked face by a quarter turn. Returns false if there is no yacc block. */
    public static boolean rotateTexture(Level level, BlockPos pos, BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof CopycatBlockEntity entity)) {
            return false;
        }
        Optional<SkinSlot> found = slotAt(level, pos, hit);
        if (found.isEmpty()) {
            return false;
        }
        SkinSlot slot = target(entity, found.get());
        if (!level.isClientSide()) {
            entity.setSkin(slot.id(), entity.skin(slot.id()).next());
            level.playSound(null, pos, SoundEvents.ITEM_FRAME_ROTATE_ITEM, SoundSource.BLOCKS, 0.5f, 1.2f);
        }
        return true;
    }

    /** The slot that a click on a face of the slot changes: the first slot while the block is linked (sprint 17). */
    private static SkinSlot target(CopycatBlockEntity entity, SkinSlot slot) {
        String id = entity.target(slot.id());
        return entity.slots().stream().filter(s -> s.id().equals(id)).findFirst().orElse(slot);
    }

    /** Turns the block a quarter turn clockwise (its {@code facing}). Returns false if there is no yacc block. */
    public static boolean rotateBlock(Level level, BlockPos pos) {
        return rotateBlock(level, pos, null);
    }

    /** Turns the block (door blocks: their whole door), telling the player (or null) if it can't turn. */
    public static boolean rotateBlock(Level level, BlockPos pos, Player player) {
        BlockState state = level.getBlockState(pos);
        if (!(state.getBlock() instanceof CopycatBlock block)) {
            return false;
        }
        return block.rotateInLevel(level, pos, state, player);
    }

    private static void playSound(Level level, BlockPos pos, ItemStack item) {
        if (item.getItem() instanceof net.minecraft.world.item.BlockItem blockItem) {
            var sound = blockItem.getBlock().defaultBlockState().getSoundType();
            level.playSound(null, pos, sound.getPlaceSound(), SoundSource.BLOCKS, sound.getVolume(), sound.getPitch());
        }
    }

    public static Side side(Direction direction) {
        return Side.values()[direction.ordinal()];
    }
}
