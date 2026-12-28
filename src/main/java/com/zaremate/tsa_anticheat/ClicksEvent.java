package com.zaremate.tsa_anticheat;

import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.Event;

/** Posted on the server for each client click report. Server scripts (KubeJS) listen for it. */
public class ClicksEvent extends Event {
    private final Player player;
    private final int left;
    private final int right;
    private final int elapsedMillis;

    public ClicksEvent(Player player, int left, int right, int elapsedMillis) {
        this.player = player;
        this.left = left;
        this.right = right;
        this.elapsedMillis = elapsedMillis;
    }

    public Player getPlayer() { return player; }
    public int getLeft() { return left; }
    public int getRight() { return right; }
    public int getElapsedMillis() { return elapsedMillis; }
    public double getLeftCps() { return left * 1000.0 / elapsedMillis; }
    public double getRightCps() { return right * 1000.0 / elapsedMillis; }
}
