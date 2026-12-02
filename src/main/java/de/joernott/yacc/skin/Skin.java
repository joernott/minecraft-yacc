package de.joernott.yacc.skin;

import net.minecraft.core.HolderLookup;
import de.joernott.yacc.compat.Nbt;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The content of a skin slot: the block item, the rotation of its texture in quarter turns and whether the
 * alternate texture of the skin block is shown (top instead of side, see {@code TexturedFace}).
 */
public record Skin(ItemStack item, int rotation, boolean alternate) {
    public static final Skin EMPTY = new Skin(ItemStack.EMPTY, 0, false);

    public Skin {
        item = item.copyWithCount(item.isEmpty() ? 0 : 1);
        rotation = Math.floorMod(rotation, 4);
    }

    public boolean isEmpty() {
        return item.isEmpty();
    }

    /**
     * The block of the skin, or {@code null} for an empty slot. For a door, the alternate texture is the upper half
     * of the door (task 12.2).
     */
    public BlockState blockState() {
        if (!(item.getItem() instanceof BlockItem blockItem)) {
            return null;
        }
        BlockState state = blockItem.getBlock().defaultBlockState();
        if (isDoor() && alternate) {
            state = state.setValue(
                    net.minecraft.world.level.block.DoorBlock.HALF,
                    net.minecraft.world.level.block.state.properties.DoubleBlockHalf.UPPER);
        }
        return state;
    }

    /** True if the skin is a vanilla-style door: its alternate texture is the upper half instead of the top. */
    public boolean isDoor() {
        return item.getItem() instanceof BlockItem blockItem
                && blockItem.getBlock() instanceof net.minecraft.world.level.block.DoorBlock;
    }

    /**
     * The next texture when the player rotates it: the next quarter turn; doors cycle through the four rotations of
     * the lower and then of the upper half (task 12.2).
     */
    public Skin next() {
        if (isDoor() && rotation == 3) {
            return new Skin(item, 0, !alternate);
        }
        return rotated();
    }

    public Block block() {
        BlockState state = blockState();
        return state == null ? null : state.getBlock();
    }

    public Skin withItem(ItemStack newItem) {
        return new Skin(newItem, newItem.isEmpty() ? 0 : rotation, newItem.isEmpty() ? false : alternate);
    }

    public Skin rotated() {
        return new Skin(item, rotation + 1, alternate);
    }

    public Skin toggled() {
        return new Skin(item, rotation, !alternate);
    }

    public CompoundTag save(HolderLookup.Provider registries) {
        CompoundTag tag = new CompoundTag();
        if (!item.isEmpty()) {
            tag.put("item", de.joernott.yacc.compat.Persist.saveItem(item, registries));
        }
        tag.putInt("rotation", rotation);
        tag.putBoolean("alternate", alternate);
        return tag;
    }

    public static Skin load(CompoundTag tag, HolderLookup.Provider registries) {
        ItemStack item = tag.contains("item")
                ? de.joernott.yacc.compat.Persist.loadItem(tag.get("item"), registries).orElse(ItemStack.EMPTY)
                : ItemStack.EMPTY;
        return new Skin(item, Nbt.integer(tag, "rotation"), Nbt.bool(tag, "alternate"));
    }
}
