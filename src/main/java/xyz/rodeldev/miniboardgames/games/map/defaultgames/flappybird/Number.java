/*
 * Decompiled with CFR 0.152.
 */
package xyz.rodeldev.miniboardgames.games.map.defaultgames.flappybird;

import java.awt.Image;
import java.awt.image.BufferedImage;
import java.util.HashMap;
import xyz.rodeldev.miniboardgames.games.map.GameObject;
import xyz.rodeldev.miniboardgames.games.map.MapGame;

public class Number
extends GameObject {
    public HashMap<Character, Integer> chars = new HashMap();
    public String number = "0";
    private static byte[][] renderedNumbers = null;
    private static int[][] dimensions = null;

    @Override
    public void initialize(MapGame mapGame) {
        int n = 6;
        for (char c : new char[]{'0', '1', '2', '3', '4', '5', '6', '7', '8', '9'}) {
            this.chars.put(Character.valueOf(c), n);
            ++n;
        }
        if (renderedNumbers == null) {
            renderedNumbers = new byte[10][];
            dimensions = new int[10][2];
            for (int i = 0; i < 10; ++i) {
                BufferedImage bufferedImage = mapGame.getAsset(6 + i);
                Number.renderedNumbers[i] = mapGame.renderImage(bufferedImage);
                Number.dimensions[i] = new int[]{((Image)bufferedImage).getWidth(null), ((Image)bufferedImage).getHeight(null)};
            }
        }
    }

    @Override
    public void draw(MapGame mapGame) {
        this.x = mapGame.getSize() / 2 - this.getWidth() / 2;
        int n = 0;
        for (char c : this.number.toCharArray()) {
            int n2 = Integer.parseInt(Character.toString(c));
            mapGame.drawImage(this.x + n * 14, this.y, renderedNumbers[n2], dimensions[n2][0], dimensions[n2][1]);
            ++n;
        }
        for (int i = 0; i < this.number.toCharArray().length; ++i) {
        }
    }

    @Override
    public int getHeight() {
        return 20;
    }

    @Override
    public int getWidth() {
        return this.number.length() * 14;
    }

    @Override
    public int getLayer() {
        return 3;
    }
}

