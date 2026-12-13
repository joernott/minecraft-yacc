package de.joernott.yacc.skin;

import de.joernott.yacc.Yacc;
import de.joernott.yacc.block.CopycatBlock;
import de.joernott.yacc.blockentity.CopycatBlockEntity;
import de.joernott.yacc.compat.Compat;
import de.joernott.yacc.compat.Nbt;
import de.joernott.yacc.core.config.YaccConfig;
import de.joernott.yacc.core.skin.Brush;
import de.joernott.yacc.core.skin.SkinSlot;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.DyedItemColor;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The paintbrush (sprint 24, concept review 0.7): picks up the camouflage of a block and paints it onto others. The
 * brush keeps its content ({@link Brush}) in the custom data of the item, shows the color of its first skin on the
 * bristles (dyed color) and lists its skins in the lore.
 */
public final class Paintbrush {
    private static final String KEY = "yacc_brush";
    private static final int WHITE = 0xFFFFFF;

    private Paintbrush() {}

    /** True if the stack is a paintbrush. */
    public static boolean is(ItemStack stack) {
        return !stack.isEmpty() && stack.is(de.joernott.yacc.content.YaccItems.PAINTBRUSH.get());
    }

    // --- the content of the item

    /** The content of a brush; neutral if it has none. */
    public static Brush<Skin> read(ItemStack stack, HolderLookup.Provider registries) {
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        if (data == null) {
            return Brush.neutral();
        }
        CompoundTag tag = Nbt.compound(data.copyTag(), KEY);
        String order = Nbt.string(tag, "slots");
        if (order.isEmpty()) {
            return Brush.neutral();
        }
        CompoundTag skinTags = Nbt.compound(tag, "skins");
        Map<String, Skin> skins = new LinkedHashMap<>();
        for (String slot : order.split(",")) {
            skins.put(slot, Skin.load(Nbt.compound(skinTags, slot), registries));
        }
        return new Brush<>(skins, Nbt.bool(tag, "linked"));
    }

    /** Stores the content in the brush, with the color of the bristles and the list of skins. */
    public static void write(ItemStack stack, Brush<Skin> brush, HolderLookup.Provider registries, int color) {
        if (brush.isNeutral()) {
            stack.remove(DataComponents.CUSTOM_DATA);
            stack.remove(DataComponents.DYED_COLOR);
            stack.remove(DataComponents.LORE);
            return;
        }
        CompoundTag skinTags = new CompoundTag();
        brush.skins().forEach((slot, skin) -> skinTags.put(slot, skin.save(registries)));
        CompoundTag tag = new CompoundTag();
        tag.putString("slots", String.join(",", brush.skins().keySet()));
        tag.put("skins", skinTags);
        tag.putBoolean("linked", brush.linked());
        CompoundTag root = new CompoundTag();
        root.put(KEY, tag);
        stack.set(DataComponents.CUSTOM_DATA, CustomData.of(root));
        //? if >=1.21.5 {
        /*stack.set(DataComponents.DYED_COLOR, new DyedItemColor(color));
        stack.set(
                DataComponents.TOOLTIP_DISPLAY,
                net.minecraft.world.item.component.TooltipDisplay.DEFAULT.withHidden(DataComponents.DYED_COLOR, true));
        *///?} else {
        stack.set(DataComponents.DYED_COLOR, new DyedItemColor(color, false));
        //?}
        stack.set(DataComponents.LORE, new ItemLore(lore(brush)));
    }

    /** The lines of the tooltip: the skin of every slot, and whether the brush is linked. */
    private static List<Component> lore(Brush<Skin> brush) {
        List<Component> lines = new ArrayList<>();
        brush.skins().forEach((slot, skin) -> {
            Component name = skin.isEmpty()
                    ? Component.translatable("yacc.brush.empty")
                    : skin.item().getHoverName();
            Component line = slot.equals(Brush.ANY)
                    ? name.copy()
                    : Component.translatable("yacc.slot." + slot).append(": ").append(name);
            lines.add(line.copy().withStyle(style -> style.withItalic(false).withColor(ChatFormatting.GRAY)));
        });
        lines.add(Component.translatable(brush.linked() ? "yacc.brush.linked" : "yacc.brush.unlinked")
                .withStyle(style -> style.withItalic(false).withColor(ChatFormatting.DARK_GRAY)));
        return lines;
    }

    /** The color of the bristles: the map color of the first skin, white for none. */
    private static int color(Brush<Skin> brush, Level level, BlockPos pos) {
        BlockState state = brush.first().map(Skin::blockState).orElse(null);
        if (state == null) {
            return WHITE;
        }
        int color = state.getMapColor(level, pos).col;
        return color == 0 ? WHITE : color;
    }

    // --- picking up

    /**
     * Right-click on a block (B1, B4, B5): loads the camouflage of a yacc block, or the clicked block as the skin of
     * all faces (eyedropper). Returns false if the block can't be picked up; the click is then used normally.
     */
    public static boolean pickUp(Level level, BlockPos pos, Player player, ItemStack stack) {
        Brush<Skin> brush;
        if (level.getBlockEntity(pos) instanceof CopycatBlockEntity entity) {
            brush = Brush.pickUp(entity.slots(), entity::shown, entity.linked(), Skin::isEmpty);
        } else if (CreateCopycats.is(level, pos)) {
            brush = CreateCopycats.pickUp(level, pos);
        } else {
            ItemStack item = eyedropper(level.getBlockState(pos));
            if (item.isEmpty()) {
                return false;
            }
            brush = Brush.of(new Skin(item, 0, false));
        }
        if (!level.isClientSide()) {
            write(stack, brush, level.registryAccess(), color(brush, level, pos));
            level.playSound(null, pos, SoundEvents.BRUSH_GENERIC, SoundSource.PLAYERS, 0.8f, 1.4f);
            Compat.message(
                    player,
                    Component.translatable(brush.isNeutral() ? "yacc.brush.reset" : "yacc.brush.picked"),
                    true);
        }
        return true;
    }

    /** The item of a block that can be a skin of some slot, or empty. */
    private static ItemStack eyedropper(BlockState state) {
        if (state.isAir() || !(state.getBlock().asItem() instanceof BlockItem)) {
            return ItemStack.EMPTY;
        }
        ItemStack item = new ItemStack(state.getBlock().asItem());
        for (SkinSlot.Kind kind : SkinSlot.Kind.values()) {
            if (SkinRules.isAllowed(item, kind)) {
                return item;
            }
        }
        return ItemStack.EMPTY;
    }

    /** Shift-right-click (I2): the brush becomes neutral. */
    public static void reset(Level level, Player player, ItemStack stack) {
        if (!level.isClientSide()) {
            write(stack, Brush.neutral(), level.registryAccess(), WHITE);
            level.playSound(null, player.blockPosition(), SoundEvents.WOOL_PLACE, SoundSource.PLAYERS, 0.6f, 1.2f);
            Compat.message(player, Component.translatable("yacc.brush.reset"), true);
        }
    }

    // --- painting

    /**
     * Left-click on a yacc block, on the server (P1–P4, P6): paints it, or while sneaking it and the connected blocks
     * of the same kind.
     */
    public static void leftClick(Level level, BlockPos pos, Player player, ItemStack stack) {
        leftClick(level, pos, player, stack, player.isShiftKeyDown());
    }

    /**
     * Paints the block, and with {@code fill} the connected blocks of its kind. The fill only paints blocks without
     * any skin and passes the others, also the clicked one, so that a skinned roof is not reskinned by accident
     * (sprint 35, decisions K3–K5); the clean brush still cleans all of them.
     */
    public static void leftClick(Level level, BlockPos pos, Player player, ItemStack stack, boolean fill) {
        Brush<Skin> brush = read(stack, level.registryAccess());
        List<BlockPos> targets = fill ? connected(level, pos) : List.of(pos);
        if (fill && !brush.isNeutral()) {
            targets = targets.stream().filter(target -> !skinned(level, target)).toList();
            if (targets.isEmpty()) {
                Compat.message(player, Component.translatable("yacc.brush.all_skinned"), true);
                return;
            }
        }
        Map<String, Integer> missing = new LinkedHashMap<>();
        Map<String, Component> names = new HashMap<>();
        for (BlockPos target : targets) {
            for (ItemStack item : paint(level, target, player, brush)) {
                String key = item.getItem().toString();
                missing.merge(key, item.getCount(), Integer::sum);
                names.putIfAbsent(key, item.getHoverName());
            }
        }
        if (!missing.isEmpty()) {
            Component list = Component.empty();
            boolean first = true;
            for (var entry : missing.entrySet()) {
                if (!first) {
                    list = list.copy().append(", ");
                }
                list = list.copy().append(entry.getValue() + " × ").append(names.get(entry.getKey()));
                first = false;
            }
            Compat.message(player, Component.translatable("yacc.brush.missing", list), true);
        } else if (fill) {
            Compat.message(player, Component.translatable("yacc.brush.painted", targets.size()), true);
        }
    }

    /**
     * Paints one block with the brush (B2, P2–P4, P7): takes the new skins from the player and gives the replaced
     * ones back; in creative mode neither. Returns the items that were missing (one stack per missing skin).
     */
    public static List<ItemStack> paint(Level level, BlockPos pos, Player player, Brush<Skin> brush) {
        if (!(level.getBlockEntity(pos) instanceof CopycatBlockEntity entity)) {
            return CreateCopycats.paint(level, pos, player, brush);
        }
        List<SkinSlot> slots = entity.slots();
        Map<String, Skin> wanted = brush.paint(
                slots,
                entity::skin,
                Skin.EMPTY,
                (slot, skin) -> skin.isEmpty() || SkinRules.isAllowed(skin.item(), slot.kind()));
        boolean free = player.getAbilities().instabuild || player.isCreative();
        // The skins that leave the block; new skins are taken from them first, so that swapping skins costs nothing
        List<ItemStack> pool = new ArrayList<>();
        Map<String, Skin> result = new LinkedHashMap<>();
        List<String> toPay = new ArrayList<>();
        for (SkinSlot slot : slots) {
            Skin old = entity.skin(slot.id());
            Skin skin = wanted.get(slot.id());
            if (ItemStack.isSameItemSameComponents(old.item(), skin.item())) {
                result.put(slot.id(), new Skin(old.item(), skin.rotation(), skin.alternate()));
                continue;
            }
            if (!old.isEmpty()) {
                pool.add(old.item());
            }
            result.put(slot.id(), skin);
            if (!skin.isEmpty()) {
                toPay.add(slot.id());
            }
        }
        List<ItemStack> missing = new ArrayList<>();
        for (String id : toPay) {
            Skin skin = result.get(id);
            if (free || takeFromPool(pool, skin.item()) || SkinActions.take(player, skin.item())) {
                continue;
            }
            missing.add(skin.item().copyWithCount(1));
            // The slot keeps its skin, if it is still there
            Skin old = entity.skin(id);
            result.put(id, removeFromPool(pool, old.item()) ? old : Skin.EMPTY);
        }
        Map<String, Skin> stored = new HashMap<>();
        result.forEach((id, skin) -> {
            if (!skin.isEmpty() || skin.rotation() != 0 || skin.alternate()) {
                stored.put(id, skin);
            }
        });
        boolean changed = !sameSkins(entity, stored) || entity.linked() != brush.paintsLinked();
        if (changed) {
            entity.replaceSkins(new CopycatBlockEntity.SkinState(stored, brush.paintsLinked(), Map.of()));
            effects(level, pos, brush);
        }
        if (!free) {
            pool.forEach(item -> Compat.giveBack(player, item));
        }
        return missing;
    }

    private static boolean sameSkins(CopycatBlockEntity entity, Map<String, Skin> stored) {
        Map<String, Skin> now = entity.skinState().skins();
        if (now.size() != stored.size()) {
            return false;
        }
        for (var entry : stored.entrySet()) {
            Skin other = now.get(entry.getKey());
            if (other == null
                    || !ItemStack.isSameItemSameComponents(other.item(), entry.getValue().item())
                    || other.rotation() != entry.getValue().rotation()
                    || other.alternate() != entry.getValue().alternate()) {
                return false;
            }
        }
        return true;
    }

    private static boolean takeFromPool(List<ItemStack> pool, ItemStack like) {
        for (int i = 0; i < pool.size(); i++) {
            if (ItemStack.isSameItemSameComponents(pool.get(i), like)) {
                pool.remove(i);
                return true;
            }
        }
        return false;
    }

    private static boolean removeFromPool(List<ItemStack> pool, ItemStack item) {
        for (int i = 0; i < pool.size(); i++) {
            if (pool.get(i) == item) {
                pool.remove(i);
                return true;
            }
        }
        return false;
    }

    /** The brushing sound and particles of the first skin (P7). */
    static void effects(Level level, BlockPos pos, Brush<Skin> brush) {
        level.playSound(null, pos, SoundEvents.BRUSH_GENERIC, SoundSource.BLOCKS, 0.8f, 1.0f);
        if (level instanceof ServerLevel server) {
            BlockState state = brush.first().map(Skin::blockState).orElse(null);
            if (state == null) {
                state = Blocks.SNOW_BLOCK.defaultBlockState();
            }
            server.sendParticles(
                    new BlockParticleOption(ParticleTypes.BLOCK, state),
                    pos.getX() + 0.5,
                    pos.getY() + 0.5,
                    pos.getZ() + 0.5,
                    12,
                    0.3,
                    0.3,
                    0.3,
                    0.05);
        }
    }

    /**
     * The clicked block and the yacc blocks of the same kind connected to it face to face (P6), at most
     * {@code brushFloodLimit}, nearest first.
     */
    public static List<BlockPos> connected(Level level, BlockPos start) {
        String kind = kind(level, start);
        if (kind == null) {
            return List.of();
        }
        int limit = Yacc.config().get(YaccConfig.BRUSH_FLOOD_LIMIT);
        List<BlockPos> found = new ArrayList<>();
        Set<BlockPos> seen = new HashSet<>();
        ArrayDeque<BlockPos> queue = new ArrayDeque<>();
        queue.add(start);
        seen.add(start);
        while (!queue.isEmpty() && found.size() < limit) {
            BlockPos pos = queue.poll();
            found.add(pos);
            for (Direction direction : Direction.values()) {
                BlockPos next = pos.relative(direction);
                if (seen.add(next)
                        && level.isLoaded(next)
                        && kind.equals(kind(level, next))) {
                    queue.add(next);
                }
            }
        }
        return found;
    }

    /** True if the block has a skin: a yacc block with any skin, or a copycat of Create with a material. */
    public static boolean skinned(Level level, BlockPos pos) {
        if (level.getBlockEntity(pos) instanceof CopycatBlockEntity entity) {
            return !entity.isEmpty();
        }
        return CreateCopycats.is(level, pos) && !CreateCopycats.pickUp(level, pos).isNeutral();
    }

    /** The kind of a copycat for filling (P6): the kind of a yacc block, Create's copycats, or null for others. */
    private static String kind(Level level, BlockPos pos) {
        if (level.getBlockState(pos).getBlock() instanceof CopycatBlock block) {
            return block.brushKind();
        }
        return CreateCopycats.is(level, pos) ? CreateCopycats.KIND : null;
    }
}
