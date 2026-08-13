/*
 * Decompiled with CFR 0.152.
 */
package xyz.rodeldev.miniboardgames.ataripack.pong;

import java.util.SplittableRandom;
import xyz.rodeldev.miniboardgames.ataripack.pong.Paddle;
import xyz.rodeldev.miniboardgames.ataripack.pong.PongGame;
import xyz.rodeldev.miniboardgames.games.map.GameObject;
import xyz.rodeldev.miniboardgames.games.map.MapGame;
import xyz.rodeldev.miniboardgames.utils.SoundHelper;

public class Ball
extends GameObject {
    private static SplittableRandom rand = new SplittableRandom();
    public double xdir = 0.0;
    public double ydir = 0.0;

    @Override
    public void draw(MapGame mapGame) {
        Paddle paddle;
        Paddle paddle2;
        if (((PongGame)mapGame).gameover) {
            return;
        }
        this.y = (int)((double)this.y + this.ydir);
        this.x = (int)((double)this.x + this.xdir);
        if (this.y <= 2 || this.y >= 128 - this.getWidth()) {
            this.ydir = -this.ydir;
            mapGame.incrementStat(mapGame.player.getUniqueId(), "pongs", 1);
            mapGame.playSoundAll(SoundHelper.BLOCK_NOTE_PLING, 1.0f, 1.0f);
        }
        if ((paddle2 = mapGame.getGameObjectAs(0, Paddle.class)).isTouching(this)) {
            this.xdir = -this.xdir;
            mapGame.incrementStat(mapGame.player.getUniqueId(), "pongs", 1);
            mapGame.playSoundAll(SoundHelper.BLOCK_NOTE_PLING, 1.0f, 1.0f);
        }
        if ((paddle = mapGame.getGameObjectAs(1, Paddle.class)).isTouching(this)) {
            this.xdir = -this.xdir;
            mapGame.incrementStat(mapGame.player.getUniqueId(), "pongs", 1);
            mapGame.playSoundAll(SoundHelper.BLOCK_NOTE_PLING, 1.0f, 1.0f);
        }
        if (this.x > 128) {
            ++((PongGame)mapGame).botPoints;
            this.reset(mapGame);
        } else if (this.x < -this.getWidth()) {
            ++((PongGame)mapGame).playerPoints;
            this.reset(mapGame);
        }
        mapGame.drawRectangle(this.x, this.y, this.x + this.getWidth(), this.y + this.getHeight(), true);
    }

    public static int rand() {
        return rand.nextBoolean() ? -2 : 2;
    }

    public void reset(MapGame mapGame) {
        this.x = mapGame.getSize() / 2;
        this.y = mapGame.getSize() / 2;
        this.xdir = Ball.rand();
        this.ydir = Ball.rand();
        mapGame.playSoundAll(SoundHelper.BLOCK_NOTE_PLING, 1.0f, 1.0f);
        ((PongGame)mapGame).reset();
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

