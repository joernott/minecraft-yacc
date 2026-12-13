package de.joernott.yacc.blockentity;

import de.joernott.yacc.Yacc;
import de.joernott.yacc.block.CopycatBlock;
import de.joernott.yacc.content.YaccBlockEntities;
import de.joernott.yacc.core.config.YaccConfig;
import de.joernott.yacc.core.skin.SkinSlot;
import de.joernott.yacc.platform.Platform;
import de.joernott.yacc.skin.Skin;
import de.joernott.yacc.skin.SkinRules;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The skins of a yacc block, one per {@link SkinSlot} of the block. It is also the container of the dialog: one
 * container slot per skin slot, in the order of {@link CopycatBlock#slots()}.
 *
 * <p>Since sprint 17 every face and part has its own slot. While the block is <em>linked</em> (the default for new
 * blocks), the skin of the first slot is shown on all faces except glass; the other slots hold nothing. Blocks of
 * 0.5.0 load unlinked, with slots that <em>follow</em> another slot: they show its skin until they get their own.
 * {@link #skin} is the stored skin of a slot (with its item), {@link #shown} the one its faces show.
 */
public class CopycatBlockEntity extends BlockEntity implements Container {
    private final Map<String, Skin> skins = new HashMap<>();
    /** True while the first skin covers all faces (sprint 17); new blocks are linked. */
    private boolean linked = true;
    /** Slots that show the skin of another slot until they get their own (blocks of 0.5.0). */
    private final Map<String, String> follow = new HashMap<>();

    public CopycatBlockEntity(BlockPos pos, BlockState state) {
        this(YaccBlockEntities.COPYCAT.get(), pos, state);
    }

    protected CopycatBlockEntity(
            net.minecraft.world.level.block.entity.BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    /** The slots of the block. */
    public List<SkinSlot> slots() {
        return getBlockState().getBlock() instanceof CopycatBlock block ? block.slots() : List.of();
    }

    /** The stored skin of a slot, with its item. */
    public Skin skin(String slot) {
        return skins.getOrDefault(slot, Skin.EMPTY);
    }

    /** The skin that the faces of a slot show: the first skin while linked, else its own or the one it follows. */
    public Skin shown(String slot) {
        String target = target(slot);
        Skin own = skin(target);
        if (own.isEmpty() && follow.containsKey(target)) {
            return skin(follow.get(target));
        }
        return own;
    }

    /** The shown skins of all slots that show one (see {@link #shown}). */
    public Map<String, Skin> skins() {
        Map<String, Skin> result = new HashMap<>();
        for (SkinSlot slot : slots()) {
            Skin skin = shown(slot.id());
            if (!skin.isEmpty()) {
                result.put(slot.id(), skin);
            }
        }
        return result;
    }

    /** True while the first skin covers all faces. */
    public boolean linked() {
        return linked;
    }

    /**
     * The slot that a click on the faces of a slot changes: the first slot while linked (except glass and hinges),
     * else the slot itself.
     */
    public String target(String slot) {
        List<SkinSlot> slots = slots();
        if (!linked || slots.isEmpty() || isGlass(slot)) {
            return slot;
        }
        return slots.get(0).id();
    }

    /** True if the slot is greyed out in the dialog: a slot other than the first while linked, except glass. */
    public boolean inactive(int index) {
        List<SkinSlot> slots = slots();
        return linked && index > 0 && index < slots.size() && !isGlass(slots.get(index).id());
    }

    /** Glass and hinges keep their own skins while the block is linked (sprint 19). */
    private boolean isGlass(String slot) {
        return slots().stream().anyMatch(s -> s.id().equals(slot) && s.kind().independent());
    }

    /** Replaces the skin of a slot and updates clients, rendering and light. */
    public void setSkin(String slot, Skin skin) {
        if (skin.isEmpty() && skin.rotation() == 0 && !skin.alternate()) {
            skins.remove(slot);
        } else {
            skins.put(slot, skin);
            if (!skin.isEmpty()) {
                // A slot with a skin of its own follows no other slot any more
                follow.remove(slot);
            }
        }
        changed();
    }

    /**
     * Switches the link (decision S3). On: the items of the other slots (except glass) go back to the player, or drop
     * if there is no player; the first skin covers all faces. Off: the other slots start empty.
     */
    public void setLinked(boolean on, @org.jetbrains.annotations.Nullable Player player) {
        if (on == linked) {
            return;
        }
        if (on) {
            List<SkinSlot> slots = slots();
            for (int i = 1; i < slots.size(); i++) {
                String id = slots.get(i).id();
                if (isGlass(id)) {
                    continue;
                }
                ItemStack item = skin(id).item();
                skins.remove(id);
                if (!item.isEmpty()) {
                    if (player != null) {
                        de.joernott.yacc.compat.Compat.giveBack(player, item);
                    } else if (level != null) {
                        net.minecraft.world.Containers.dropItemStack(
                                level, worldPosition.getX(), worldPosition.getY(), worldPosition.getZ(), item);
                    }
                }
            }
            follow.clear();
        }
        linked = on;
        changed();
    }

    /**
     * All skins of the block with the link and the followed slots, as they are stored (doors move their blocks with
     * it, sprint 17).
     */
    public record SkinState(Map<String, Skin> skins, boolean linked, Map<String, String> follow) {
        public SkinState {
            skins = Map.copyOf(skins);
            follow = Map.copyOf(follow);
        }
    }

    /** The stored skins of the block (see {@link SkinState}). */
    public SkinState skinState() {
        return new SkinState(skins, linked, follow);
    }

    /** Replaces all skins, e.g. of a block that was moved (a turned door), and updates clients, rendering and light. */
    public void replaceSkins(SkinState state) {
        skins.clear();
        skins.putAll(state.skins());
        linked = state.linked();
        follow.clear();
        follow.putAll(state.follow());
        changed();
    }

    /** The light level of the brightest skin, or 0 if {@code lightFromSkins} is off. */
    public int skinLight() {
        if (!Yacc.config().get(YaccConfig.LIGHT_FROM_SKINS)) {
            return 0;
        }
        int light = 0;
        for (Skin skin : skins.values()) {
            BlockState state = skin.blockState();
            if (state != null) {
                light = Math.max(light, state.getLightEmission());
            }
        }
        return light;
    }

    protected void changed() {
        setChanged();
        if (level != null) {
            Platform.INSTANCE.setDynamicLight(level, worldPosition, skinLight());
            updateClear();
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_ALL);
            if (level.isClientSide()) {
                Platform.INSTANCE.refreshModel(this);
            }
        }
    }

    /** Drops the items of the skins at the block. */
    public void dropSkins() {
        if (level != null) {
            for (int i = 0; i < getContainerSize(); i++) {
                net.minecraft.world.Containers.dropItemStack(
                        level, worldPosition.getX(), worldPosition.getY(), worldPosition.getZ(), getItem(i));
            }
        }
    }

    //? if >=1.21.5 {
    /*@Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        super.preRemoveSideEffects(pos, state);
        if (state.getBlock() instanceof CopycatBlock block && block.dropsSkins(state)) {
            dropSkins();
        }
    }
    *///?}

    //? if neoforge {
    @Override
    public void onLoad() {
        super.onLoad();
        loaded();
    }
    //?}

    /**
     * Called when the block entity is added to a loaded level: on NeoForge by {@code onLoad}, on Fabric by the event
     * of the block entity lifecycle.
     */
    public void loaded() {
        if (level != null) {
            Platform.INSTANCE.setDynamicLight(level, worldPosition, skinLight());
            checkClear();
            if (outdated() && !level.isClientSide() && getBlockState().getBlock() instanceof de.joernott.yacc.block.TopRoofBlock) {
                // The cap takes its form from the roofs around it again (task 36.3), not while chunks are loading
                level.scheduleTick(worldPosition, getBlockState().getBlock(), 1);
            }
        }
    }

    /** The format of the saved block: 1 since 0.7.0, 0 for blocks of older versions. */
    private static final int FORMAT = 1;

    private int format = FORMAT;

    /** True if the block was saved by an older version whose block states have changed since. */
    public boolean outdated() {
        return format < FORMAT;
    }

    /** Makes the block one of an older version, as if it had been loaded from an old world (for tests). */
    public void outdate() {
        format = 0;
    }

    /** The block was brought up to date. */
    public void setCurrent() {
        format = FORMAT;
        setChanged();
    }

    /**
     * Sets {@link CopycatBlock#CLEAR} on the next tick if it doesn't match the skins: blocks from older versions, and
     * blocks whose skins came with {@code /setblock}. Not at once, because chunks are loading.
     */
    private void checkClear() {
        if (level != null
                && !level.isClientSide()
                && getBlockState().hasProperty(CopycatBlock.CLEAR)
                && clear() != getBlockState().getValue(CopycatBlock.CLEAR)) {
            level.scheduleTick(worldPosition, getBlockState().getBlock(), 1);
        }
    }

    /** True if the block with its skins hides nothing behind it ({@link CopycatBlock#CLEAR}). */
    public boolean clear() {
        return !(getBlockState().getBlock() instanceof CopycatBlock block) || block.isClear(skins(), skinLight());
    }

    /** Sets {@link CopycatBlock#CLEAR} from the skins (server only); the clients get the new state. */
    public void updateClear() {
        BlockState state = getBlockState();
        if (level == null || level.isClientSide() || !state.hasProperty(CopycatBlock.CLEAR)) {
            return;
        }
        boolean clear = clear();
        if (state.getValue(CopycatBlock.CLEAR) != clear) {
            // Without shape updates: the shapes of the neighbours don't depend on it, and doors move blocks with it
            level.setBlock(worldPosition, state.setValue(CopycatBlock.CLEAR, clear), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
        }
    }

    //? if >=1.21.6 {
    /*@Override
    protected void saveAdditional(net.minecraft.world.level.storage.ValueOutput output) {
        super.saveAdditional(output);
        CompoundTag tag = new CompoundTag();
        save(tag, level != null ? level.registryAccess() : net.minecraft.core.RegistryAccess.EMPTY);
        output.store(de.joernott.yacc.compat.Persist.ALL, tag);
    }

    @Override
    protected void loadAdditional(net.minecraft.world.level.storage.ValueInput input) {
        super.loadAdditional(input);
        load(input.read(de.joernott.yacc.compat.Persist.ALL).orElseGet(CompoundTag::new), input.lookup());
    }
    *///?} else {
    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        save(tag, registries);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        load(tag, registries);
    }
    //?}

    /** Writes the data of the block entity into the tag (the same format on all Minecraft versions). */
    protected void save(CompoundTag tag, HolderLookup.Provider registries) {
        CompoundTag skinsTag = new CompoundTag();
        skins.forEach((slot, skin) -> skinsTag.put(slot, skin.save(registries)));
        tag.put("skins", skinsTag);
        // Saved since sprint 17; blocks without it are of 0.5.0 or older (see load)
        tag.putBoolean("linked", linked);
        tag.putInt("format", format);
        if (!follow.isEmpty()) {
            CompoundTag followTag = new CompoundTag();
            follow.forEach(followTag::putString);
            tag.put("follow", followTag);
        }
    }

    /** Reads the data of the block entity from the tag: from the world, and on clients from the server. */
    protected void load(CompoundTag tag, HolderLookup.Provider registries) {
        skins.clear();
        follow.clear();
        CompoundTag skinsTag = de.joernott.yacc.compat.Nbt.compound(tag, "skins");
        boolean legacy = !tag.contains("linked");
        format = tag.contains("format") ? de.joernott.yacc.compat.Nbt.integer(tag, "format") : 0;
        Map<String, String> renamed = legacy && getBlockState().getBlock() instanceof CopycatBlock block
                ? block.legacySlots()
                : Map.of();
        for (String slot : de.joernott.yacc.compat.Nbt.keys(skinsTag)) {
            skins.put(
                    renamed.getOrDefault(slot, slot),
                    Skin.load(de.joernott.yacc.compat.Nbt.compound(skinsTag, slot), registries));
        }
        if (legacy) {
            // A block of 0.5.0 or older (decision S5): unlinked, the new slots show the skins of the old ones
            linked = false;
            if (getBlockState().getBlock() instanceof CopycatBlock block) {
                follow.putAll(block.legacyFollows());
            }
        } else {
            linked = de.joernott.yacc.compat.Nbt.bool(tag, "linked");
            CompoundTag followTag = de.joernott.yacc.compat.Nbt.compound(tag, "follow");
            for (String slot : de.joernott.yacc.compat.Nbt.keys(followTag)) {
                follow.put(slot, de.joernott.yacc.compat.Nbt.string(followTag, slot));
            }
        }
        if (level != null && level.isClientSide()) {
            Platform.INSTANCE.refreshModel(this);
        }
        if (level != null) {
            // The data of a block entity that is already in the level: on clients, and blocks set with /setblock
            Platform.INSTANCE.setDynamicLight(level, worldPosition, skinLight());
        }
        checkClear();
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveWithoutMetadata(registries);
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    /** True while the static model is hidden, because a block entity renderer draws the block (doors). */
    protected boolean modelHidden() {
        return false;
    }

    /** What the model of the block needs: the skins, and whether it is hidden. */
    public RenderData renderData(boolean hidden) {
        return new RenderData(Map.copyOf(skins()), hidden);
    }

    /**
     * The data of the model of a yacc block (Fabric: render data of the block entity).
     *
     * @param hidden true while a block entity renderer draws the block instead (a door while it swings, task 11.4)
     */
    public record RenderData(Map<String, Skin> skins, boolean hidden) {
        public static final RenderData EMPTY = new RenderData(Map.of(), false);
    }

    //? if fabric {
    /*@Override
    public Object getRenderData() {
        return renderData(modelHidden());
    }
    *///?}

    //? if neoforge {
    @Override
    public net.neoforged.neoforge.client.model.data.ModelData getModelData() {
        return modelData(modelHidden());
    }

    /** The model data with the skins; {@code hidden} hides the model (a door while it swings, task 11.4). */
    public net.neoforged.neoforge.client.model.data.ModelData modelData(boolean hidden) {
        return net.neoforged.neoforge.client.model.data.ModelData.builder()
                .with(SKINS, Map.copyOf(skins()))
                .with(HIDDEN, hidden)
                .build();
    }

    /** The skins in the model data, read by the model of the block. */
    public static final net.neoforged.neoforge.client.model.data.ModelProperty<Map<String, Skin>> SKINS =
            new net.neoforged.neoforge.client.model.data.ModelProperty<>();

    /** True while the static model is hidden, because a block entity renderer draws the block. */
    public static final net.neoforged.neoforge.client.model.data.ModelProperty<Boolean> HIDDEN =
            new net.neoforged.neoforge.client.model.data.ModelProperty<>();
    //?}

    // The container of the dialog

    @Override
    public int getContainerSize() {
        return slots().size();
    }

    @Override
    public boolean isEmpty() {
        return skins.values().stream().allMatch(Skin::isEmpty);
    }

    @Override
    public ItemStack getItem(int index) {
        List<SkinSlot> slots = slots();
        return index < slots.size() ? skin(slots.get(index).id()).item() : ItemStack.EMPTY;
    }

    @Override
    public ItemStack removeItem(int index, int count) {
        ItemStack item = getItem(index);
        if (item.isEmpty() || count <= 0) {
            return ItemStack.EMPTY;
        }
        setItem(index, ItemStack.EMPTY);
        return item;
    }

    @Override
    public ItemStack removeItemNoUpdate(int index) {
        return removeItem(index, 1);
    }

    @Override
    public void setItem(int index, ItemStack stack) {
        List<SkinSlot> slots = slots();
        if (index < slots.size()) {
            String id = slots.get(index).id();
            setSkin(id, skin(id).withItem(stack));
        }
    }

    @Override
    public int getMaxStackSize() {
        return 1;
    }

    @Override
    public boolean canPlaceItem(int index, ItemStack stack) {
        List<SkinSlot> slots = slots();
        return index < slots.size() && !inactive(index) && SkinRules.isAllowed(stack, slots.get(index).kind());
    }

    @Override
    public boolean stillValid(Player player) {
        return Container.stillValidBlockEntity(this, player);
    }

    @Override
    public void clearContent() {
        skins.clear();
        changed();
    }
}
