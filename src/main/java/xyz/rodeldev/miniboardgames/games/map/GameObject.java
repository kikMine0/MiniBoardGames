/*
 * Decompiled with CFR 0.152.
 */
package xyz.rodeldev.miniboardgames.games.map;

import java.awt.image.BufferedImage;
import xyz.rodeldev.miniboardgames.games.map.MapGame;
import xyz.rodeldev.miniboardgames.utils.Vector2;

public abstract class GameObject {
    public BufferedImage image;
    public int x = 0;
    public int y = 0;

    public void initialize(MapGame mapGame) {
    }

    public BufferedImage getImage() {
        return this.image;
    }

    public int getWidth() {
        return this.image.getWidth();
    }

    public int getHeight() {
        return this.image.getHeight();
    }

    public int getCollisionXOffset() {
        return 0;
    }

    public int getCollisionYOffset() {
        return 0;
    }

    public void draw(MapGame mapGame) {
        mapGame.drawImage(this.x, this.y, this.getImage());
    }

    public Vector2 getCoords() {
        return Vector2.createVector(this.x, this.y);
    }

    public boolean isTouching(GameObject gameObject) {
        return this.x < gameObject.x + gameObject.getWidth() && this.x + this.getWidth() > gameObject.x && this.y < gameObject.y + gameObject.getHeight() && this.getHeight() + this.y > gameObject.y;
    }

    public int getLayer() {
        return 0;
    }
}

