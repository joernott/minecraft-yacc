package de.joernott.yacc.blockentity;

import de.joernott.yacc.content.YaccBlockEntities;
import de.joernott.yacc.core.filter.FilterSettings;
import de.joernott.yacc.filter.FilterEntities;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import de.joernott.yacc.compat.Nbt;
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
        ownerName = de.joernott.yacc.compat.Compat.name(player.getGameProfile());
        setChanged();
    }

    /** Only the owner and operators may change the settings (task 13.5); a block without owner, anybody. */
    public boolean mayEdit(Player player) {
        return owner == null || owner.equals(player.getUUID()) || de.joernott.yacc.compat.Compat.isOperator(player);
    }

    @Override
    protected void save(CompoundTag tag, HolderLookup.Provider registries) {
        super.save(tag, registries);
        tag.put("filter", FilterEntities.save(settings));
        if (owner != null) {
            Nbt.putUuid(tag, "owner", owner);
            tag.putString("ownerName", ownerName);
        }
    }

    @Override
    protected void load(CompoundTag tag, HolderLookup.Provider registries) {
        settings = tag.contains("filter")
                ? FilterEntities.load(Nbt.compound(tag, "filter"))
                : FilterSettings.DEFAULT;
        owner = Nbt.hasUuid(tag, "owner") ? Nbt.uuid(tag, "owner") : null;
        ownerName = Nbt.string(tag, "ownerName");
        super.load(tag, registries);
    }
}
