/*
 * Decompiled with CFR 0.152.
 */
package xyz.rodeldev.miniboardgames.ataripack.pong;

import java.util.SplittableRandom;
import xyz.rodeldev.miniboardgames.ataripack.pong.PongGame;
import xyz.rodeldev.miniboardgames.games.map.GameObject;
import xyz.rodeldev.miniboardgames.games.map.MapGame;
import xyz.rodeldev.miniboardgames.utils.SoundHelper;

public class PongBall
extends GameObject {
    public float xdir;
    public float ydir;
    public float xx;
    public float yy;
    SplittableRandom random = new SplittableRandom();

    @Override
    public void initialize(MapGame mapGame) {
        this.xx = this.x;
        this.yy = this.y;
    }

    @Override
    public void draw(MapGame mapGame) {
        float f;
        PongGame pongGame = (PongGame)mapGame;
        if (this.isTouching(pongGame.paddle1)) {
            this.xdir *= -1.0f;
            f = pongGame.paddle1.ydir;
            if (f != 0.0f) {
                this.ydir = f;
                this.yy += this.ydir;
            }
            pongGame.playSoundAll(SoundHelper.BLOCK_NOTE_PLING, 1.0f, 2.0f);
        }
        if (this.isTouching(pongGame.paddle2)) {
            this.xdir *= -1.0f;
            f = pongGame.paddle2.ydir;
            if (f != 0.0f) {
                this.ydir = f;
                this.yy += this.ydir;
            }
            pongGame.playSoundAll(SoundHelper.BLOCK_NOTE_PLING, 1.0f, 2.0f);
        }
        if (this.y <= 3 || this.y >= 121) {
            this.ydir *= -1.0f;
            this.y = (int)((float)this.y + this.ydir * 5.0f);
            pongGame.playSoundAll(SoundHelper.BLOCK_NOTE_PLING, 1.0f, 2.0f);
        }
        this.xx += this.xdir * 1.9f;
        this.yy += this.ydir * 1.9f;
        this.x = Math.round(this.xx);
        this.y = Math.round(this.yy);
        if (this.x > 128 || this.x < -5) {
            if (this.x > 128) {
                ++pongGame.botPoints;
            } else {
                ++pongGame.playerPoints;
            }
            pongGame.reset();
            this.y = 62;
            this.x = 62;
            this.yy = 62.0f;
            this.xx = 62.0f;
            this.xdir = this.random.nextBoolean() ? 1.0f : -1.0f;
            this.ydir = this.random.nextBoolean() ? 1.0f : -1.0f;
            pongGame.playSoundAll(SoundHelper.ENTITY_GENERIC_EXPLODE, 1.0f, 2.0f);
        }
        mapGame.drawRectangle(this.x, this.y, this.x + this.getWidth(), this.y + this.getHeight(), true);
    }

    @Override
    public int getWidth() {
        return 5;
    }

    @Override
    public int getHeight() {
        return this.getWidth();
    }
}

