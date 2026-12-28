package com.zaremate.tsa_anticheat.client;

import com.zaremate.tsa_anticheat.ClickReportPayload;
import com.zaremate.tsa_anticheat.TsaAnticheat;
import net.minecraft.client.Minecraft;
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
    private static int ticks;

    private ClickCounter() {}

    @SubscribeEvent
    public static void onMouse(InputEvent.MouseButton.Pre event) {
        // 1 = press; clicks in menus are ignored
        if (event.getAction() != 1 || Minecraft.getInstance().screen != null) return;
        if (event.getButton() == 0) left++;
        else if (event.getButton() == 1) right++;
    }

    @SubscribeEvent
    public static void onTick(ClientTickEvent.Post event) {
        if (++ticks < 20) return;
        ticks = 0;
        var minecraft = Minecraft.getInstance();
        var connection = minecraft.getConnection();
        if ((left > 0 || right > 0) && connection != null && !minecraft.hasSingleplayerServer()
                && connection.hasChannel(ClickReportPayload.TYPE)) {
            PacketDistributor.sendToServer(new ClickReportPayload(left, right));
        }
        left = 0;
        right = 0;
    }
}
