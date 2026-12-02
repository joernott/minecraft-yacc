package de.joernott.yacc.filter;

import de.joernott.yacc.Yacc;
import de.joernott.yacc.blockentity.FilterBlockEntity;
import de.joernott.yacc.core.filter.FilterSettings;
import de.joernott.yacc.platform.Platform;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;

/**
 * The dialog of a filter block saves its settings (task 13.5). The server only accepts them from the owner or an
 * operator who is near the block.
 *
 * @param pos the filter block
 * @param settings the new settings ({@link FilterEntities#save})
 * @param connected true to give all filter blocks connected to this one the settings (task 13.10)
 */
public record SetFilterPayload(BlockPos pos, CompoundTag settings, boolean connected) implements CustomPacketPayload {
    public static final Type<SetFilterPayload> TYPE = new Type<>(Yacc.id("set_filter"));

    public static final StreamCodec<RegistryFriendlyByteBuf, SetFilterPayload> CODEC = StreamCodec.composite(
            BlockPos.STREAM_CODEC,
            SetFilterPayload::pos,
            ByteBufCodecs.COMPOUND_TAG,
            SetFilterPayload::settings,
            ByteBufCodecs.BOOL,
            SetFilterPayload::connected,
            SetFilterPayload::new);

    /** The furthest a player may be from the block to change it, squared (as for menus). */
    private static final double MAX_DISTANCE_SQUARED = 64;

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void register() {
        Platform.INSTANCE.registerServerbound(TYPE, CODEC, SetFilterPayload::handle);
    }

    private static void handle(SetFilterPayload payload, ServerPlayer player) {
        var level = de.joernott.yacc.compat.Compat.level(player);
        if (!level.isLoaded(payload.pos())
                || player.distanceToSqr(Vec3.atCenterOf(payload.pos())) > MAX_DISTANCE_SQUARED) {
            return;
        }
        apply(level, payload.pos(), FilterEntities.load(payload.settings()), payload.connected(), player);
    }

    /**
     * Gives the filter block at {@code pos} the settings, and with {@code connected} also all filter blocks connected
     * to it (sharing a face, directly or through others) that the player may change.
     *
     * @return the number of blocks changed
     */
    public static int apply(
            net.minecraft.world.level.Level level, BlockPos pos, FilterSettings settings, boolean connected,
            net.minecraft.world.entity.player.Player player) {
        if (!(level.getBlockEntity(pos) instanceof FilterBlockEntity filter)) {
            return 0;
        }
        if (!filter.mayEdit(player)) {
            de.joernott.yacc.compat.Compat.message(player, Component.translatable("yacc.filter.not_owner", filter.ownerName()), true);
            return 0;
        }
        filter.setSettings(settings);
        if (!connected) {
            return 1;
        }
        int changed = 1;
        for (BlockPos other : de.joernott.yacc.block.FilterBlock.connected(level, pos)) {
            if (!other.equals(pos)
                    && level.getBlockEntity(other) instanceof FilterBlockEntity entity
                    && entity.mayEdit(player)) {
                entity.setSettings(settings);
                changed++;
            }
        }
        return changed;
    }
}
