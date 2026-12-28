package com.zaremate.tsa_anticheat;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Mouse presses counted by the client during the last second. */
public record ClickReportPayload(int left, int right) implements CustomPacketPayload {
    public static final Type<ClickReportPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(TsaAnticheat.MOD_ID, "clicks"));

    public static final StreamCodec<ByteBuf, ClickReportPayload> STREAM_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.VAR_INT,
                    ClickReportPayload::left,
                    ByteBufCodecs.VAR_INT,
                    ClickReportPayload::right,
                    ClickReportPayload::new
            );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(ClickReportPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer player && player.server.isDedicatedServer()) {
                NeoForge.EVENT_BUS.post(new ClicksEvent(player, payload.left(), payload.right()));
            }
        });
    }
}
