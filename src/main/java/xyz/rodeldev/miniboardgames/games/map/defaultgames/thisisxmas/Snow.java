/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.map.MapPalette
 */
package xyz.rodeldev.miniboardgames.games.map.defaultgames.thisisxmas;

import java.awt.Color;
import java.util.SplittableRandom;
import org.bukkit.map.MapPalette;
import xyz.rodeldev.miniboardgames.games.map.GameObject;
import xyz.rodeldev.miniboardgames.games.map.MapGame;

public class Snow
extends GameObject {
    double ratio = 0.0;
    long spawn = System.currentTimeMillis();

    @Override
    public void draw(MapGame mapGame) {
        Color color;
        Color color2;
        block7: {
            block6: {
                color2 = Color.WHITE;
                color = MapPalette.getColor((byte)mapGame.canvas.getPixel(this.x, this.y));
                if (mapGame.canvas.getPixel(this.x, this.y + 1) == MapGame.matchColor(Color.BLUE.darker().darker())) break block6;
                if (mapGame.canvas.getPixel(this.x, this.y - 1) == MapGame.matchColor(Color.BLUE.darker().darker())) break block7;
            }
            ++this.y;
            this.x += new SplittableRandom().nextInt(3) - 1;
        }
        if (this.y == 0) {
            ++this.y;
        }
        byte by = mapGame.getDrawColor();
        if (System.currentTimeMillis() - this.spawn > 10000L) {
            this.ratio += 0.1;
            this.ratio = Math.min(this.ratio, 1.0);
        }
        int n = 255;
        int n2 = 255;
        int n3 = 255;
        n = (int)Math.abs(this.ratio * (double)color.getRed() + (1.0 - this.ratio) * (double)color2.getRed());
        n2 = (int)Math.abs(this.ratio * (double)color.getGreen() + (1.0 - this.ratio) * (double)color2.getGreen());
        n3 = (int)Math.abs(this.ratio * (double)color.getBlue() + (1.0 - this.ratio) * (double)color2.getBlue());
        mapGame.setDrawColor(new Color(n, n2, n3));
        mapGame.drawPixel(this.x, this.y);
        mapGame.setDrawColor(by);
        if (this.ratio == 1.0) {
            mapGame.gameObject.remove(this);
        }
    }

    @Override
    public int getWidth() {
        return 1;
    }

    @Override
    public int getHeight() {
        return 1;
    }

    @Override
    public int getLayer() {
        return 2;
    }
}

