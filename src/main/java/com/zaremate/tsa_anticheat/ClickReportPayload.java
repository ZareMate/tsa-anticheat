package com.zaremate.tsa_anticheat;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Mouse presses counted by the client during one measurement window. */
@EventBusSubscriber(modid = TsaAnticheat.MOD_ID)
public record ClickReportPayload(int left, int right, int elapsedMillis) implements CustomPacketPayload {
    public static final Type<ClickReportPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(TsaAnticheat.MOD_ID, "clicks"));

    public static final StreamCodec<ByteBuf, ClickReportPayload> STREAM_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.VAR_INT,
                    ClickReportPayload::left,
                    ByteBufCodecs.VAR_INT,
                    ClickReportPayload::right,
                    ByteBufCodecs.VAR_INT,
                    ClickReportPayload::elapsedMillis,
                    ClickReportPayload::new
            );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    // The default registrar and logout event both run on the server thread.
    private static final Map<UUID, ClickReportLimiter> LIMITERS = new HashMap<>();

    @SubscribeEvent
    public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) LIMITERS.remove(player.getUUID());
    }

    public static void handle(ClickReportPayload payload, IPayloadContext context) {
        if (!(context.player() instanceof ServerPlayer player) || !player.server.isDedicatedServer()) return;
        var limiter = LIMITERS.computeIfAbsent(player.getUUID(), id -> new ClickReportLimiter());
        if (limiter.accept(payload.left, payload.right, payload.elapsedMillis, System.nanoTime())) {
            NeoForge.EVENT_BUS.post(new ClicksEvent(player, payload.left, payload.right, payload.elapsedMillis));
        }
    }
}
