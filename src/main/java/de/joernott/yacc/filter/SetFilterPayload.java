package de.joernott.yacc.filter;

import de.joernott.yacc.Yacc;
import de.joernott.yacc.blockentity.FilterBlockEntity;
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
 */
public record SetFilterPayload(BlockPos pos, CompoundTag settings) implements CustomPacketPayload {
    public static final Type<SetFilterPayload> TYPE = new Type<>(Yacc.id("set_filter"));

    public static final StreamCodec<RegistryFriendlyByteBuf, SetFilterPayload> CODEC = StreamCodec.composite(
            BlockPos.STREAM_CODEC,
            SetFilterPayload::pos,
            ByteBufCodecs.COMPOUND_TAG,
            SetFilterPayload::settings,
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
        var level = player.serverLevel();
        if (!level.isLoaded(payload.pos())
                || player.distanceToSqr(Vec3.atCenterOf(payload.pos())) > MAX_DISTANCE_SQUARED
                || !(level.getBlockEntity(payload.pos()) instanceof FilterBlockEntity filter)) {
            return;
        }
        if (!filter.mayEdit(player)) {
            player.displayClientMessage(Component.translatable("yacc.filter.not_owner", filter.ownerName()), true);
            return;
        }
        filter.setSettings(FilterEntities.load(payload.settings()));
    }
}
