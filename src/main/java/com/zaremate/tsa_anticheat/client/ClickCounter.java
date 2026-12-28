package com.zaremate.tsa_anticheat.client;

import com.zaremate.tsa_anticheat.ClickReportPayload;
import com.zaremate.tsa_anticheat.TsaAnticheat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/** Counts mouse presses, including clicks in air, and reports them at most once a second. */
@EventBusSubscriber(modid = TsaAnticheat.MOD_ID, value = Dist.CLIENT)
public final class ClickCounter {
    private static int left;
    private static int right;
    private static ClientPacketListener session;
    private static long started;

    private ClickCounter() {}

    @SubscribeEvent
    public static void onMouse(InputEvent.MouseButton.Pre event) {
        // 1 = press; clicks in menus are ignored
        if (session == null || session != Minecraft.getInstance().getConnection()) return;
        if (event.getAction() != 1 || Minecraft.getInstance().screen != null) return;
        if (event.getButton() == 0) left++;
        else if (event.getButton() == 1) right++;
    }

    @SubscribeEvent
    public static void onTick(ClientTickEvent.Post event) {
        var minecraft = Minecraft.getInstance();
        var connection = minecraft.getConnection();
        if (minecraft.player == null || minecraft.hasSingleplayerServer()) connection = null;
        long now = System.nanoTime();
        if (connection != session) {
            session = connection;
            reset(now);
        }
        if (session == null) return;
        long elapsed = now - started;
        if (elapsed < 1_000_000_000L) return;
        // Discard stale windows after a long freeze.
        if (elapsed <= 5_000_000_000L) {
            PacketDistributor.sendToServer(new ClickReportPayload(left, right, (int) (elapsed / 1_000_000L)));
        }
        reset(now);
    }

    private static void reset(long now) {
        started = now;
        left = right = 0;
    }
}
