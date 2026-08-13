/*
 * Decompiled with CFR 0.152.
 */
package xyz.rodeldev.miniboardgames.games.map.defaultgames.flappybird;

import xyz.rodeldev.miniboardgames.games.map.GameObject;
import xyz.rodeldev.miniboardgames.games.map.MapGame;
import xyz.rodeldev.miniboardgames.games.map.defaultgames.flappybird.FlappyBird;
import xyz.rodeldev.miniboardgames.utils.SoundHelper;

public class Tube
extends GameObject {
    public int assetID = 1;
    boolean count = false;
    FlappyBird fp;
    boolean reverse = false;
    private static byte[] renderedImage = null;
    private static byte[] renderedImageReverse = null;
    private static int imageWidth;
    private static int imageHeight;

    public Tube(boolean bl) {
        this.reverse = bl;
    }

    @Override
    public void initialize(MapGame mapGame) {
        this.fp = (FlappyBird)mapGame;
        this.image = this.fp.getAsset(this.assetID);
        if (renderedImage == null) {
            byte[] byArray = mapGame.renderImage(this.image);
            byte[] byArray2 = mapGame.renderImage(this.fp.getAsset(2));
            renderedImage = byArray;
            renderedImageReverse = byArray2;
            imageWidth = this.image.getWidth(null);
            imageHeight = this.image.getHeight(null);
        }
    }

    @Override
    public void draw(MapGame mapGame) {
        --this.x;
        if (this.x < -30) {
            mapGame.gameObject.remove(this);
        }
        if (mapGame.gameObject.get(0).isTouching(this) && this.fp.bird.interact) {
            this.fp.bird.die(mapGame);
            mapGame.playSoundAll(SoundHelper.BLOCK_ANVIL_LAND, 1.0f, 1.0f);
        }
        if (this.x == mapGame.gameObject.get((int)0).x && !this.count && !this.reverse) {
            ++this.fp.points;
            this.count = true;
            mapGame.playSoundAll(SoundHelper.BLOCK_NOTE_PLING, 1.0f, 1.0f);
        }
        mapGame.drawImage(this.x, this.y, this.reverse ? renderedImageReverse : renderedImage, imageWidth, imageHeight);
    }

    public Tube setAssetID(int n) {
        this.assetID = n;
        return this;
    }
}

