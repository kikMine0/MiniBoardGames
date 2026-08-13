/*
 * Decompiled with CFR 0.152.
 */
package xyz.rodeldev.miniboardgames.games.map.defaultgames.thisisxmas;

import java.awt.image.BufferedImage;
import xyz.rodeldev.miniboardgames.games.map.GameObject;
import xyz.rodeldev.miniboardgames.games.map.MapGame;
import xyz.rodeldev.miniboardgames.games.map.defaultgames.thisisxmas.ThisIsXmas;
import xyz.rodeldev.miniboardgames.utils.ImageUtils;

public class Santa
extends GameObject {
    public Santa() {
        ThisIsXmas.setupAssets();
        this.image = ThisIsXmas.assets.get(0);
    }

    @Override
    public void draw(MapGame mapGame) {
        ThisIsXmas thisIsXmas = (ThisIsXmas)mapGame;
        BufferedImage bufferedImage = thisIsXmas.reverse ? ImageUtils.flip(this.getImage()) : this.getImage();
        this.x = Math.max(Math.min(this.x, 92), 0);
        if (thisIsXmas.die == 0L && thisIsXmas.heal != 0) {
            thisIsXmas.drawImage(this.x, this.y, bufferedImage);
        }
    }

    @Override
    public int getLayer() {
        return 1;
    }
}

