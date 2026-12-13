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
        Face face = block.shape(state, block.context(level, pos, state)).faceAt(local, side(hit.getDirection()));
        return block.slots().stream().filter(s -> s.id().equals(Face.skinSlot(face.slot()))).findFirst();
    }

    /**
     * Right-click on a face with a block item: puts one item of the block into the slot of the face, if the face
     * shows no skin yet (sprint 35, decision K1). Returns false if the block is not allowed or the face already shows
     * a skin; the item is then used normally (e.g. the block is placed), so a skinned block is not reskinned by
     * accident. Skins are replaced in the dialog or with the paintbrush.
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
        // The skin the face shows: its own, the first one of a linked block, or the one it follows (old worlds)
        if (!entity.shown(found.get().id()).isEmpty() || !entity.skin(slot.id()).isEmpty()) {
            return false;
        }
        if (!level.isClientSide()) {
            ItemStack applied = stack.copyWithCount(1);
            // The slot keeps its texture rotation
            entity.setSkin(slot.id(), entity.skin(slot.id()).withItem(applied));
            if (!player.getAbilities().instabuild) {
                stack.shrink(1);
            }
            playSound(level, pos, applied);
        }
        return true;
    }

    /**
     * A yacc block was placed while the off hand holds a block (sprint 18, decisions O1–O4): one item of it becomes
     * the skin of the first slot. Returns true if a skin was applied.
     */
    public static boolean applyOffhand(Level level, BlockPos pos, Player player) {
        if (level.isClientSide() || !(level.getBlockEntity(pos) instanceof CopycatBlockEntity entity)) {
            return false;
        }
        ItemStack offhand = player.getOffhandItem();
        if (offhand.isEmpty() || entity.slots().isEmpty()) {
            return false;
        }
        if (Paintbrush.is(offhand)) {
            // A brush in the off hand paints the new block (decision P5); a neutral one does nothing
            var brush = Paintbrush.read(offhand, level.registryAccess());
            if (brush.isNeutral()) {
                return false;
            }
            Paintbrush.leftClick(level, pos, player, offhand, false);
            return true;
        }
        return applyFirst(level, pos, player, entity, offhand.copyWithCount(1));
    }

    /**
     * Puts one item like {@code skin} into the first slot of a block, taking it from the player (sprint 18). Returns
     * false if it is not allowed there or the player has none.
     */
    public static boolean applyFirst(
            Level level, BlockPos pos, Player player, CopycatBlockEntity entity, ItemStack skin) {
        SkinSlot first = entity.slots().get(0);
        if (!SkinRules.isAllowed(skin, first.kind())) {
            return false;
        }
        if (!player.getAbilities().instabuild && !player.isCreative() && !take(player, skin)) {
            return false;
        }
        entity.setSkin(first.id(), entity.skin(first.id()).withItem(skin.copyWithCount(1)));
        playSound(level, pos, skin);
        return true;
    }

    /**
     * Takes one item like {@code like} from the player (decision O2): from the main inventory first, from its last
     * slot to its first (the hotbar comes last), then from the off hand. Returns false if there is none.
     */
    public static boolean take(Player player, ItemStack like) {
        var inventory = player.getInventory();
        for (int i = 35; i >= 0; i--) {
            ItemStack stack = inventory.getItem(i);
            if (!stack.isEmpty() && ItemStack.isSameItemSameComponents(stack, like)) {
                stack.shrink(1);
                return true;
            }
        }
        ItemStack offhand = player.getOffhandItem();
        if (!offhand.isEmpty() && ItemStack.isSameItemSameComponents(offhand, like)) {
            offhand.shrink(1);
            return true;
        }
        return false;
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
