/*
 * Decompiled with CFR 0.152.
 */
package xyz.rodeldev.miniboardgames.games.map.prefabs;

import java.util.SplittableRandom;
import xyz.rodeldev.miniboardgames.games.map.GameObject;
import xyz.rodeldev.miniboardgames.games.map.MapGame;

public class ScreenShake
extends GameObject {
    long spawn;
    long d;

    public ScreenShake(long l) {
        this.d = l;
        this.spawn = System.currentTimeMillis();
    }

    @Override
    public void draw(MapGame mapGame) {
        mapGame.moveScreen(new SplittableRandom().nextInt(3) - 1, new SplittableRandom().nextInt(3) - 1);
        if (System.currentTimeMillis() - this.spawn > this.d) {
            mapGame.gameObject.remove(this);
        }
    }

    @Override
    public int getWidth() {
        return 0;
    }

    @Override
    public int getHeight() {
        return 0;
    }

    @Override
    public int getLayer() {
        return Integer.MAX_VALUE;
    }
}

