/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.entity.Player
 *  org.bukkit.map.MapCanvas
 *  org.bukkit.map.MapRenderer
 *  org.bukkit.map.MapView
 */
package xyz.rodeldev.miniboardgames.games.map.multiplayer;

import org.bukkit.entity.Player;
import org.bukkit.map.MapCanvas;
import org.bukkit.map.MapRenderer;
import org.bukkit.map.MapView;

public class MultiplayerMapPlayer
extends MapRenderer {
    public MapCanvas canvas;
    public MapView map;
    public Player player;

    public void render(MapView mapView, MapCanvas mapCanvas, Player player) {
        this.canvas = mapCanvas;
        this.map = mapView;
        this.player = player;
    }

    public void setPixel(int n, int n2, byte by) {
        this.canvas.setPixel(n, n2, by);
    }
}

