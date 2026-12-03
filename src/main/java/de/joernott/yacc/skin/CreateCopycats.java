package de.joernott.yacc.skin;

import de.joernott.yacc.Yacc;
import de.joernott.yacc.core.skin.Brush;
import java.lang.reflect.Method;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The copycats of Create (and of mods built on them, like Copycats+) for the paintbrush (sprint 25, decisions C1–C3).
 * Create exists for Minecraft 1.21.1 on NeoForge only. yacc doesn't depend on it: its copycat block entity is found
 * by class name and used by reflection, so this class does nothing without Create.
 *
 * <p>A Create copycat has one material (a block state) and the item it consumed for it: picking it up gives a
 * linked brush with that item; painting sets the material to the first skin of the brush, if Create accepts it.
 */
public final class CreateCopycats {
    private static final String ENTITY = "com.simibubi.create.content.decoration.copycat.CopycatBlockEntity";
    /** The kind of all Create copycats for filling connected blocks (P6). */
    public static final String KIND = "create:copycat";

    private CreateCopycats() {}

    /** True if a Create copycat is at the position. */
    public static boolean is(Level level, BlockPos pos) {
        return entity(level, pos) != null;
    }

    private static BlockEntity entity(Level level, BlockPos pos) {
        BlockEntity entity = level.getBlockEntity(pos);
        if (entity == null) {
            return null;
        }
        for (Class<?> type = entity.getClass(); type != null; type = type.getSuperclass()) {
            if (type.getName().equals(ENTITY)) {
                return entity;
            }
        }
        return null;
    }

    /** The brush picked up from a Create copycat: its material for all faces, or neutral without one. */
    public static Brush<Skin> pickUp(Level level, BlockPos pos) {
        BlockEntity entity = entity(level, pos);
        try {
            if (entity == null || !(boolean) call(entity, "hasCustomMaterial")) {
                return Brush.neutral();
            }
            ItemStack item = (ItemStack) call(entity, "getConsumedItem");
            if (item.isEmpty()) {
                item = new ItemStack(((BlockState) call(entity, "getMaterial")).getBlock().asItem());
            }
            return item.isEmpty() ? Brush.neutral() : Brush.of(new Skin(item, 0, false));
        } catch (ReflectiveOperationException | RuntimeException e) {
            Yacc.LOGGER.warn("Can't read the Create copycat at {}", pos, e);
            return Brush.neutral();
        }
    }

    /**
     * Paints a Create copycat with the first skin of the brush (C2), or removes its material with a neutral brush.
     * The item is taken from the player and the old one given back, except in creative mode. Returns the missing
     * items.
     */
    public static List<ItemStack> paint(Level level, BlockPos pos, Player player, Brush<Skin> brush) {
        BlockEntity entity = entity(level, pos);
        if (entity == null) {
            return List.of();
        }
        boolean free = player.getAbilities().instabuild || player.isCreative();
        try {
            ItemStack old = (ItemStack) call(entity, "getConsumedItem");
            ItemStack item = brush.first().map(Skin::item).orElse(ItemStack.EMPTY);
            if (item.isEmpty()) {
                if (!(boolean) call(entity, "hasCustomMaterial")) {
                    return List.of();
                }
                BlockState base = copycatBase(level, pos);
                if (base == null) {
                    return List.of();
                }
                set(entity, base, ItemStack.EMPTY);
            } else {
                if (ItemStack.isSameItemSameComponents(old, item)) {
                    return List.of();
                }
                Method accepted = level.getBlockState(pos)
                        .getBlock()
                        .getClass()
                        .getMethod("getAcceptedBlockState", Level.class, BlockPos.class, ItemStack.class, Direction.class);
                BlockState material = (BlockState) accepted.invoke(
                        level.getBlockState(pos).getBlock(), level, pos, item.copyWithCount(1), Direction.UP);
                if (material == null) {
                    // Create doesn't take this block as material
                    return List.of();
                }
                if (!free && !SkinActions.take(player, item)) {
                    return List.of(item.copyWithCount(1));
                }
                set(entity, material, item.copyWithCount(1));
            }
            if (!free && !old.isEmpty()) {
                de.joernott.yacc.compat.Compat.giveBack(player, old);
            }
            Paintbrush.effects(level, pos, brush);
        } catch (ReflectiveOperationException | RuntimeException e) {
            Yacc.LOGGER.warn("Can't paint the Create copycat at {}", pos, e);
        }
        return List.of();
    }

    private static void set(BlockEntity entity, BlockState material, ItemStack item)
            throws ReflectiveOperationException {
        entity.getClass().getMethod("setMaterial", BlockState.class).invoke(entity, material);
        entity.getClass().getMethod("setConsumedItem", ItemStack.class).invoke(entity, item);
        entity.setChanged();
    }

    /** The material of an empty Create copycat: Create's copycat base. */
    private static BlockState copycatBase(Level level, BlockPos pos) {
        var id = net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("create", "copycat_base");
        return level.registryAccess()
                .lookupOrThrow(net.minecraft.core.registries.Registries.BLOCK)
                .get(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.BLOCK, id))
                .map(holder -> holder.value().defaultBlockState())
                .orElse(null);
    }

    private static Object call(Object target, String method) throws ReflectiveOperationException {
        return target.getClass().getMethod(method).invoke(target);
    }
}
