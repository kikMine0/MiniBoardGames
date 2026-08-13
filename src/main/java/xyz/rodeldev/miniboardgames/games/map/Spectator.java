/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.entity.Player
 *  org.bukkit.map.MapCanvas
 *  org.bukkit.map.MapRenderer
 *  org.bukkit.map.MapView
 */
package xyz.rodeldev.miniboardgames.games.map;

import org.bukkit.entity.Player;
import org.bukkit.map.MapCanvas;
import org.bukkit.map.MapRenderer;
import org.bukkit.map.MapView;
import xyz.rodeldev.miniboardgames.games.map.MapGame;

public class Spectator
extends MapRenderer {
    public MapView map;
    public MapCanvas canvas;
    public Player player;
    public MapGame game;

    public Spectator(MapGame mapGame) {
        this.game = mapGame;
    }

    public void render(MapView mapView, MapCanvas mapCanvas, Player player) {
        this.player = player;
        this.canvas = mapCanvas;
        this.map = mapView;
    }
}

