/*
 * Decompiled with CFR 0.152.
 */
package xyz.rodeldev.miniboardgames.games.map;

import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;
import xyz.rodeldev.miniboardgames.games.map.MapGame;

public class AssetsControl {
    private List<BufferedImage> assets = new ArrayList<BufferedImage>();

    public int addAsset(MapGame mapGame, BufferedImage bufferedImage) {
        this.assets.add(bufferedImage);
        return this.assets.size() - 1;
    }

    public List<BufferedImage> getAssets() {
        return this.assets;
    }

    public static BufferedImage cutAtlas(BufferedImage bufferedImage, int n, int n2, int n3, int n4) {
        return bufferedImage.getSubimage(n, n2, n3, n4);
    }
}

