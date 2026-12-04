package de.joernott.yacc.elevator;

import de.joernott.yacc.Yacc;
import de.joernott.yacc.platform.Platform;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/**
 * The client noticed that its player started to jump ({@code up}) or to crouch on the elevator at {@code elevator}
 * (sprint 28, decision E2). The server checks it and moves the player ({@link ElevatorTravel}).
 */
public record ElevatorPayload(net.minecraft.core.BlockPos elevator, boolean up) implements CustomPacketPayload {
    public static final Type<ElevatorPayload> TYPE = new Type<>(Yacc.id("elevator"));

    public static final StreamCodec<RegistryFriendlyByteBuf, ElevatorPayload> CODEC =
            StreamCodec.composite(
                    net.minecraft.core.BlockPos.STREAM_CODEC,
                    ElevatorPayload::elevator,
                    ByteBufCodecs.BOOL,
                    ElevatorPayload::up,
                    ElevatorPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void register() {
        Platform.INSTANCE.registerServerbound(
                TYPE, CODEC, (payload, player) -> ElevatorTravel.travel(player, payload.up(), payload.elevator()));
    }
}
