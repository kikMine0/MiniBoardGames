/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.map.MapPalette
 */
package xyz.rodeldev.miniboardgames.games.map.prefabs;

import java.awt.Image;
import java.awt.image.BufferedImage;
import java.util.SplittableRandom;
import org.bukkit.map.MapPalette;
import xyz.rodeldev.miniboardgames.games.map.GameObject;
import xyz.rodeldev.miniboardgames.games.map.MapGame;

public class PixelFX
extends GameObject {
    public byte color;

    @Override
    public void draw(MapGame mapGame) {
        byte by = mapGame.getDrawColor();
        mapGame.setDrawColor(this.color);
        mapGame.drawPixel(this.x, this.y);
        mapGame.setDrawColor(by);
        this.x += new SplittableRandom().nextInt(3) - 1;
        ++this.y;
        if (this.y > 128) {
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

    public static void destroyImage(int n, int n2, BufferedImage bufferedImage, MapGame mapGame) {
        byte[] byArray = MapPalette.imageToBytes((Image)bufferedImage);
        int n3 = bufferedImage.getWidth();
        int n4 = bufferedImage.getHeight();
        byte by = mapGame.getDrawColor();
        for (int i = 0; i < n3; ++i) {
            for (int j = 0; j < n4; ++j) {
                mapGame.setDrawColor(byArray[j * n3 + i]);
                if (mapGame.getDrawColor() == 0) continue;
                PixelFX pixelFX = new PixelFX();
                pixelFX.color = mapGame.getDrawColor();
                mapGame.createInstance(n + i, n2 + j, pixelFX);
            }
        }
        mapGame.setDrawColor(by);
    }
}

