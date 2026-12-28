package com.zaremate.tsa_anticheat;

import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.Event;

/** Posted on the server for each client click report. Server scripts (KubeJS) listen for it. */
public class ClicksEvent extends Event {
    private final Player player;
    private final int left;
    private final int right;

    public ClicksEvent(Player player, int left, int right) {
        this.player = player;
        this.left = left;
        this.right = right;
    }

    public Player getPlayer() { return player; }
    public int getLeft() { return left; }
    public int getRight() { return right; }
}
