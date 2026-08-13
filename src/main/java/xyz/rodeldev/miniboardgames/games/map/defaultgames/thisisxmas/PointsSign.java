/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.map.MapFont
 *  org.bukkit.map.MinecraftFont
 */
package xyz.rodeldev.miniboardgames.games.map.defaultgames.thisisxmas;

import java.awt.Color;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.SplittableRandom;
import org.bukkit.map.MapFont;
import org.bukkit.map.MinecraftFont;
import xyz.rodeldev.miniboardgames.games.map.GameObject;
import xyz.rodeldev.miniboardgames.games.map.MapGame;

public class PointsSign
extends GameObject {
    public String text = "";
    public List<Color> transitions = new ArrayList<Color>();
    private int index = 0;

    public PointsSign(String string) {
        this(string, Color.WHITE);
    }

    public PointsSign(String string, Color ... colorArray) {
        this.text = string;
        this.transitions = Arrays.asList(colorArray);
    }

    @Override
    public void draw(MapGame mapGame) {
        byte by = mapGame.getDrawColor();
        mapGame.setDrawColor(this.transitions.get(this.index));
        this.index = this.index == this.transitions.size() - 1 ? 0 : this.index + 1;
        mapGame.drawText(this.x, this.y, (MapFont)MinecraftFont.Font, this.text, true);
        this.y -= 3;
        if (this.x + this.getWidth() >= 128) {
            this.x = mapGame.getSize() - this.getWidth() - 10;
        }
        if (this.x <= 0) {
            this.x = 10;
        }
        this.x += new SplittableRandom().nextInt(3) - 1;
        if (this.y < 0) {
            mapGame.gameObject.remove(this);
        }
        mapGame.setDrawColor(by);
    }

    @Override
    public int getWidth() {
        return MapGame.getFontWidth(this.text) + 1;
    }

    @Override
    public int getHeight() {
        return MinecraftFont.Font.getHeight();
    }
}

