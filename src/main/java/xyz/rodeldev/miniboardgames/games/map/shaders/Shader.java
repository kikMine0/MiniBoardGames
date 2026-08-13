/*
 * Decompiled with CFR 0.152.
 */
package xyz.rodeldev.miniboardgames.games.map.shaders;

import java.awt.Color;
import java.awt.image.BufferedImage;
import xyz.rodeldev.miniboardgames.games.map.MapGame;

public interface Shader {
    public Color main(int var1, int var2, Color var3, MapGame var4);

    public static BufferedImage applyToImage(BufferedImage image, MapGame game, Shader shader) {
        int width = image.getWidth();
        int height = image.getHeight();
        BufferedImage newImage = new BufferedImage(width, height, image.getType());
        for (int i = 0; i < width; ++i) {
            for (int j = 0; j < height; ++j) {
                int color = image.getRGB(i, j);
                newImage.setRGB(i, j, shader.main(i, j, new Color(color), game).getRGB());
            }
        }
        return null;
    }
}

