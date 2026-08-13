/*
 * Decompiled with CFR 0.152.
 */
package xyz.rodeldev.miniboardgames.games.map.defaultgames.flappybird;

import xyz.rodeldev.miniboardgames.games.map.GameObject;
import xyz.rodeldev.miniboardgames.games.map.MapGame;
import xyz.rodeldev.miniboardgames.games.map.defaultgames.flappybird.Bird;

public class Floor
extends GameObject {
    boolean spawn = false;
    boolean touch = false;
    private static byte[] renderedImage = null;
    private static int imgWidth;
    private static int imgHeight;

    @Override
    public void initialize(MapGame mapGame) {
        this.image = mapGame.getAsset(17);
        if (renderedImage == null) {
            renderedImage = mapGame.renderImage(this.image);
            imgWidth = this.image.getWidth();
            imgHeight = this.image.getHeight();
        }
    }

    @Override
    public void draw(MapGame mapGame) {
        --this.x;
        if (this.x <= 0 - this.image.getWidth()) {
            mapGame.gameObject.remove(this);
        }
        if (this.x + this.image.getWidth() <= 128 && !this.spawn) {
            mapGame.createInstance(this.x + this.image.getWidth(), this.y, new Floor());
            this.spawn = true;
        }
        if (mapGame.gameObject.get(0).isTouching(this) && !this.touch) {
            this.touch = true;
            ((Bird)mapGame.gameObject.get(0)).die(mapGame);
        }
        mapGame.drawImage(this.x, this.y, renderedImage, imgWidth, imgHeight);
    }

    @Override
    public int getLayer() {
        return 5;
    }
}

