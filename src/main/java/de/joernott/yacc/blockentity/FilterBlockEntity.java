package de.joernott.yacc.blockentity;

import de.joernott.yacc.content.YaccBlockEntities;
import de.joernott.yacc.core.filter.FilterSettings;
import de.joernott.yacc.filter.FilterEntities;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The block entity of filter blocks (sprint 13): the skin, the filter settings and the owner. The settings go to the
 * clients with every update, so that they predict the movement of players through the block (task 13.4).
 */
public class FilterBlockEntity extends CopycatBlockEntity {
    private FilterSettings settings = FilterSettings.DEFAULT;
    private UUID owner;
    private String ownerName = "";

    public FilterBlockEntity(BlockPos pos, BlockState state) {
        super(YaccBlockEntities.FILTER.get(), pos, state);
    }

    public FilterSettings settings() {
        return settings;
    }

    /** Replaces the settings and sends them to the clients. */
    public void setSettings(FilterSettings newSettings) {
        settings = newSettings;
        changed();
    }

    /** The player who placed the block, or null. */
    public UUID owner() {
        return owner;
    }

    public String ownerName() {
        return ownerName;
    }

    public void setOwner(Player player) {
        owner = player.getUUID();
        ownerName = player.getGameProfile().getName();
        setChanged();
    }

    /** Only the owner and operators may change the settings (task 13.5); a block without owner, anybody. */
    public boolean mayEdit(Player player) {
        return owner == null || owner.equals(player.getUUID()) || player.hasPermissions(2);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("filter", FilterEntities.save(settings));
        if (owner != null) {
            tag.putUUID("owner", owner);
            tag.putString("ownerName", ownerName);
        }
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        settings = tag.contains("filter") ? FilterEntities.load(tag.getCompound("filter")) : FilterSettings.DEFAULT;
        owner = tag.hasUUID("owner") ? tag.getUUID("owner") : null;
        ownerName = tag.getString("ownerName");
        super.loadAdditional(tag, registries);
    }
}
