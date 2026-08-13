/*
 * Decompiled with CFR 0.152.
 */
package xyz.rodeldev.miniboardgames.games.map.defaultgames.flappybird;

import java.awt.image.BufferedImage;
import xyz.rodeldev.miniboardgames.games.map.GameObject;
import xyz.rodeldev.miniboardgames.games.map.MapGame;
import xyz.rodeldev.miniboardgames.games.map.defaultgames.flappybird.FlappyBird;
import xyz.rodeldev.miniboardgames.utils.ImageUtils;
import xyz.rodeldev.miniboardgames.utils.SoundHelper;

public class Bird
extends GameObject {
    double force = 0.0;
    public Animation animation = Animation.IDLE;
    public long au = 0L;
    public boolean interact = true;
    public double rotation = 0.0;

    @Override
    public void initialize(MapGame mapGame) {
        this.image = mapGame.getAsset(4);
    }

    @Override
    public void draw(MapGame mapGame) {
        if (!this.interact && this.y > 128) {
            ((FlappyBird)mapGame).end();
            mapGame.gameObject.remove(this);
        }
        if (this.interact && (this.y > 128 || this.y < 0)) {
            this.die(mapGame);
        }
        if (((FlappyBird)mapGame).started) {
            this.force += 0.05;
            if (Math.round(this.force) == 0L) {
                this.force = 1.0;
            }
            this.y = (int)((double)this.y + this.force);
        }
        this.rotation += 0.2;
        mapGame.drawImage(this.x, this.y, this.interact ? mapGame.getAsset(this.animation.assetID) : ImageUtils.rotate((BufferedImage)mapGame.getAsset((int)this.animation.assetID), (double)this.rotation, (int)this.x, (int)this.y).image);
        if (this.au == 0L || System.currentTimeMillis() - this.au > 500L) {
            this.au = System.currentTimeMillis();
            if (this.animation != Animation.IDLE) {
                this.updateAnimation();
            }
        }
    }

    public void updateAnimation() {
        switch (this.animation) {
            case IDLE: {
                this.animation = Animation.UP;
                break;
            }
            case UP: {
                this.animation = Animation.DOWN;
                break;
            }
            case DOWN: {
                this.animation = Animation.IDLE;
            }
        }
    }

    public void die(MapGame mapGame) {
        mapGame.playSoundAll(SoundHelper.BLOCK_ANVIL_LAND, 1.0f, 1.0f);
        this.interact = false;
    }

    @Override
    public int getLayer() {
        return 4;
    }

    static enum Animation {
        IDLE(4),
        UP(3),
        DOWN(5);

        public int assetID = 4;

        private Animation(int n2) {
            this.assetID = n2;
        }
    }
}

