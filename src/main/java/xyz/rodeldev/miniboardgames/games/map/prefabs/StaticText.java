/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.map.MapFont
 */
package xyz.rodeldev.miniboardgames.games.map.prefabs;

import org.bukkit.map.MapFont;
import xyz.rodeldev.miniboardgames.games.map.GameObject;
import xyz.rodeldev.miniboardgames.games.map.MapGame;

public class StaticText
extends GameObject {
    private String text;
    private MapFont font;
    private int layer = 0;

    public StaticText(String string, MapFont mapFont) {
        this.text = string;
        this.font = mapFont;
    }

    public String getText() {
        return this.text;
    }

    public void setText(String string) {
        this.text = string;
    }

    public MapFont getMapFont() {
        return this.font;
    }

    @Override
    public void draw(MapGame mapGame) {
        mapGame.drawText(this.x, this.y, this.font, this.text, false);
    }

    @Override
    public int getWidth() {
        return this.font.getWidth(this.text);
    }

    @Override
    public int getHeight() {
        return this.font.getHeight();
    }

    public void setLayer(int n) {
        this.layer = n;
    }

    @Override
    public int getLayer() {
        return this.layer;
    }
}

