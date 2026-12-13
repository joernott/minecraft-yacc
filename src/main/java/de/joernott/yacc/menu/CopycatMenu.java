package de.joernott.yacc.menu;

import de.joernott.yacc.blockentity.CopycatBlockEntity;
import de.joernott.yacc.content.YaccMenus;
import de.joernott.yacc.core.skin.SkinSlot;
import de.joernott.yacc.platform.Platform;
import de.joernott.yacc.skin.SkinActions;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/**
 * The dialog of a yacc block (shift-right-click with an empty hand): one slot per skin, the rotation of the block
 * and per skin the rotation and the choice of the texture.
 *
 * <p>Buttons ({@link #clickMenuButton}): 0 turns the block; {@code 1 + 2·i} turns the texture of skin {@code i};
 * {@code 2 + 2·i} switches between the side and the top texture of skin {@code i}; {@link #BUTTON_LINK} switches
 * the link (sprint 17).
 */
public class CopycatMenu extends AbstractContainerMenu {
    public static final int BUTTON_ROTATE_BLOCK = 0;
    /** Switches the link: the first skin covers all faces (sprint 17). */
    public static final int BUTTON_LINK = 100;
    /** Changes the hinge style of the door (sprint 19). */
    public static final int BUTTON_HINGE_STYLE = 101;
    /** Switches the anchor of roof blocks (sprint 21). */
    public static final int BUTTON_ANCHOR = 102;
    /** Switches a weather vane to the next figure (sprint 22). */
    public static final int BUTTON_FIGURE = 103;

    /** True if the block of the state can have an anchor (roof blocks, sprint 21). */
    public static boolean hasAnchor(net.minecraft.world.level.block.state.BlockState state) {
        return state.hasProperty(de.joernott.yacc.block.RoofBlock.ANCHOR)
                && !(state.getBlock() instanceof de.joernott.yacc.block.RoofBlock roof && !roof.supportsAnchor());
    }
    /** Position of the first skin slot in the dialog. */
    public static final int SLOTS_Y = 58;

    public static final int INVENTORY_Y = 114;

    private final Container container;
    private final BlockPos pos;
    private final List<SkinSlot> skinSlots;

    /** Opens the dialog of the yacc block at {@code pos}. */
    public static void open(ServerPlayer player, BlockPos pos) {
        if (!(player.level().getBlockEntity(pos) instanceof CopycatBlockEntity entity)) {
            return;
        }
        CompoundTag data = new CompoundTag();
        data.putLong("pos", pos.asLong());
        Platform.INSTANCE.openMenu(
                player,
                new SimpleMenuProvider(
                        (id, inventory, p) -> new CopycatMenu(id, inventory, entity, pos),
                        entity.getBlockState().getBlock().getName()),
                data);
    }

    /** The client side, created from the data sent by {@link #open}. */
    public static CopycatMenu client(int id, Inventory inventory, CompoundTag data) {
        BlockPos pos = BlockPos.of(de.joernott.yacc.compat.Nbt.longValue(data, "pos"));
        if (inventory.player.level().getBlockEntity(pos) instanceof CopycatBlockEntity entity) {
            return new CopycatMenu(id, inventory, entity, pos);
        }
        return new CopycatMenu(id, inventory, new SimpleContainer(0), pos, List.of());
    }

    private CopycatMenu(int id, Inventory inventory, CopycatBlockEntity entity, BlockPos pos) {
        this(id, inventory, entity, pos, entity.slots());
    }

    private CopycatMenu(int id, Inventory inventory, Container container, BlockPos pos, List<SkinSlot> skinSlots) {
        super(YaccMenus.COPYCAT.get(), id);
        this.container = container;
        this.pos = pos;
        this.skinSlots = List.copyOf(skinSlots);
        int spacing = slotSpacing(skinSlots.size());
        int left = 88 - (spacing * skinSlots.size()) / 2 + (spacing - 18) / 2;
        for (int i = 0; i < skinSlots.size(); i++) {
            SkinSlot skinSlot = skinSlots.get(i);
            addSlot(new Slot(container, i, left + i * spacing + 1, SLOTS_Y + 1) {
                @Override
                public boolean mayPlace(ItemStack stack) {
                    return container.canPlaceItem(getContainerSlot(), stack);
                }

                /** Greyed out while the first skin covers all faces (sprint 17). */
                @Override
                public boolean isActive() {
                    return !(container instanceof CopycatBlockEntity entity && entity.inactive(getContainerSlot()));
                }

                @Override
                public int getMaxStackSize() {
                    return 1;
                }

                @Override
                public String toString() {
                    return skinSlot.id();
                }
            });
        }
        for (int row = 0; row < 3; row++) {
            for (int column = 0; column < 9; column++) {
                addSlot(new Slot(inventory, column + row * 9 + 9, 8 + column * 18, INVENTORY_Y + row * 18));
            }
        }
        for (int column = 0; column < 9; column++) {
            addSlot(new Slot(inventory, column, 8 + column * 18, INVENTORY_Y + 58));
        }
    }

    /** Horizontal distance between the skin slots: wider when there are few, up to seven fit (sprint 17). */
    public static int slotSpacing(int count) {
        return count <= 4 ? 40 : 24;
    }

    public List<SkinSlot> skinSlots() {
        return skinSlots;
    }

    public BlockPos pos() {
        return pos;
    }

    /** The block entity on this side, or null if the block is gone. */
    public CopycatBlockEntity entity() {
        return container instanceof CopycatBlockEntity entity ? entity : null;
    }

    @Override
    public boolean clickMenuButton(Player player, int id) {
        CopycatBlockEntity entity = entity();
        if (entity == null || !stillValid(player)) {
            return false;
        }
        if (id == BUTTON_ROTATE_BLOCK) {
            return SkinActions.rotateBlock(player.level(), pos, player);
        }
        if (id == BUTTON_FIGURE) {
            if (!(entity.getBlockState().getBlock() instanceof de.joernott.yacc.block.WeatherVaneBlock)) {
                return false;
            }
            if (!player.level().isClientSide()) {
                de.joernott.yacc.block.WeatherVaneBlock.nextFigure(
                        player.level(), pos, de.joernott.yacc.content.YaccBlocks.weatherVanes());
            }
            return true;
        }
        if (id == BUTTON_ANCHOR) {
            var state = entity.getBlockState();
            if (!hasAnchor(state)) {
                return false;
            }
            if (!player.level().isClientSide()) {
                player.level().setBlock(pos, state.cycle(de.joernott.yacc.block.RoofBlock.ANCHOR), net.minecraft.world.level.block.Block.UPDATE_ALL);
            }
            return true;
        }
        if (id == BUTTON_HINGE_STYLE) {
            var state = entity.getBlockState();
            if (!(state.getBlock() instanceof de.joernott.yacc.block.DoorBlock)) {
                return false;
            }
            if (!player.level().isClientSide()) {
                de.joernott.yacc.block.DoorBlock.setHingeStyle(
                        player.level(), pos, de.joernott.yacc.block.DoorBlock.hingeStyle(player.level(), pos).next());
            }
            return true;
        }
        if (id == BUTTON_LINK) {
            if (!player.level().isClientSide()) {
                entity.setLinked(!entity.linked(), player);
            }
            return true;
        }
        int index = (id - 1) / 2;
        if (index < 0 || index >= skinSlots.size()) {
            return false;
        }
        String slot = skinSlots.get(index).id();
        if (!player.level().isClientSide()) {
            entity.setSkin(slot, (id - 1) % 2 == 0 ? entity.skin(slot).rotated() : entity.skin(slot).toggled());
        }
        return true;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = slots.get(index);
        if (!slot.hasItem()) {
            return ItemStack.EMPTY;
        }
        ItemStack stack = slot.getItem();
        ItemStack original = stack.copy();
        int skins = skinSlots.size();
        if (index < skins) {
            if (!moveItemStackTo(stack, skins, slots.size(), true)) {
                return ItemStack.EMPTY;
            }
        } else {
            boolean moved = false;
            for (int i = 0; i < skins && !stack.isEmpty(); i++) {
                Slot target = slots.get(i);
                if (!target.hasItem() && target.mayPlace(stack)) {
                    target.setByPlayer(stack.split(1));
                    moved = true;
                    break;
                }
            }
            if (!moved) {
                return ItemStack.EMPTY;
            }
        }
        if (stack.isEmpty()) {
            slot.setByPlayer(ItemStack.EMPTY);
        } else {
            slot.setChanged();
        }
        return original;
    }

    @Override
    public boolean stillValid(Player player) {
        return container.stillValid(player);
    }

    /** The translated name of a skin slot. */
    public static Component slotName(SkinSlot slot) {
        return Component.translatable("yacc.slot." + slot.id());
    }
}
