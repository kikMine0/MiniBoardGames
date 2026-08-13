/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.map.MapRenderer
 */
package xyz.rodeldev.miniboardgames.games.map.multiplayer;

import java.util.HashMap;
import java.util.UUID;
import java.util.function.BiConsumer;
import org.bukkit.map.MapRenderer;
import xyz.rodeldev.miniboardgames.games.map.multiplayer.MultiplayerMapPlayer;

public class MultiplayerMap {
    public HashMap<UUID, MultiplayerMapPlayer> players = new HashMap();

    public MapRenderer getPlayerRenderer(UUID uUID) {
        return this.players.get(uUID);
    }

    public void selector(UUID uUID, BiConsumer<UUID, MultiplayerMapPlayer> biConsumer) {
        if (uUID != null) {
            biConsumer.accept(uUID, this.players.get(uUID));
        } else {
            this.players.forEach(biConsumer);
        }
    }

    public void drawPixel(UUID uUID2, int n, int n2, byte by) {
        this.selector(uUID2, (uUID, multiplayerMapPlayer) -> multiplayerMapPlayer.setPixel(n, n2, by));
    }

    public void drawPixelAll(int n, int n2, byte by) {
        this.drawPixel(null, n, n2, by);
    }
}

