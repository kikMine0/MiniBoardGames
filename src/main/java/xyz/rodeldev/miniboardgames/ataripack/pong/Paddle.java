/*
 * Decompiled with CFR 0.152.
 */
package xyz.rodeldev.miniboardgames.ataripack.pong;

import xyz.rodeldev.miniboardgames.ataripack.pong.Ball;
import xyz.rodeldev.miniboardgames.games.map.GameObject;
import xyz.rodeldev.miniboardgames.games.map.MapGame;
import xyz.rodeldev.miniboardgames.utils.Helper;

public class Paddle
extends GameObject {
    boolean player = false;
    long cooldown = 0L;
    private static final int SPEED = 7;

    public Paddle(boolean bl) {
        this.player = bl;
    }

    @Override
    public void draw(MapGame mapGame) {
        if (!this.player) {
            Ball ball = mapGame.getGameObjectAs(2, Ball.class);
            if (ball.y < this.y) {
                this.goUp();
            }
            if (ball.y > this.y + this.getHeight()) {
                this.goDown();
            }
        }
        this.y = Helper.clamp(this.y, 2, mapGame.getSize() - 2 - this.getHeight());
        mapGame.drawRectangle(this.x, this.y, this.x + this.getWidth(), this.y + this.getHeight(), true);
    }

    public boolean ballInFrustrum(MapGame mapGame) {
        Ball ball = mapGame.getGameObjectAs(2, Ball.class);
        return ball.y > this.y && ball.y < this.y + this.getHeight();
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

    public void updateY(int n) {
        if (this.cooldown == 1L || System.currentTimeMillis() - this.cooldown > (long)(this.player ? 130 : 150)) {
            this.y += n;
            this.cooldown = System.currentTimeMillis();
        }
    }

    public void goUp() {
        this.updateY(-7);
    }

    public void goDown() {
        this.updateY(7);
    }
}

