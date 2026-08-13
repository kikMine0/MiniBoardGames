/*
 * Decompiled with CFR 0.152.
 */
package xyz.rodeldev.miniboardgames.games.defaultgames.uno;

public enum UNOCardType {
    NUMBER,
    WILDCARD,
    WILDDRAW4,
    DRAW2,
    SKIP,
    REVERSE;


    public boolean isWildCard() {
        return this == WILDCARD || this == WILDDRAW4;
    }
}

