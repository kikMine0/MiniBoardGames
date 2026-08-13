/*
 * Decompiled with CFR 0.152.
 */
package xyz.rodeldev.miniboardgames.ataripack.pong;

import xyz.rodeldev.miniboardgames.games.map.GameObject;
import xyz.rodeldev.miniboardgames.games.map.MapGame;
import xyz.rodeldev.miniboardgames.utils.Helper;

public class PongPaddle
extends GameObject {
    public float ydir = 0.0f;
    public float yy = this.y;

    @Override
    public void initialize(MapGame mapGame) {
        this.yy = this.y;
    }

    @Override
    public void draw(MapGame mapGame) {
        this.yy += this.ydir * 6.0f;
        this.yy = Helper.clamp(this.yy, 1.0f, 97.0f);
        this.y = Math.round(Helper.lerp(this.y, this.yy, 0.3f));
        mapGame.drawPixel(this.x, this.y);
        mapGame.drawRectangle(this.x, this.y, this.x + this.getWidth(), this.y + this.getHeight(), true);
    }

    public int getOriginY() {
        return this.y + this.getHeight() / 2;
    }

    @Override
    public int getWidth() {
        return 3;
    }

    @Override
    public int getHeight() {
        return 30;
    }
}

