/*
 * Decompiled with CFR 0.152.
 */
package xyz.rodeldev.miniboardgames.games;

import xyz.rodeldev.miniboardgames.games.InventoryGame;
import xyz.rodeldev.miniboardgames.games.map.MapGame;

public enum GameType {
    INVENTORY(InventoryGame.class),
    MAP(MapGame.class);

    private Class<?> clazz;

    private GameType(Class<?> clazz) {
        this.clazz = clazz;
    }

    public Class<?> getClassAPI() {
        return this.clazz;
    }
}

