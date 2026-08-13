/*
 * Decompiled with CFR 0.152.
 */
package xyz.rodeldev.miniboardgames.games.map.defaultgames.thisisxmas;

import xyz.rodeldev.miniboardgames.games.map.GameObject;
import xyz.rodeldev.miniboardgames.games.map.MapGame;
import xyz.rodeldev.miniboardgames.games.map.defaultgames.thisisxmas.ThisIsXmas;

public class Chimeney
extends GameObject {
    boolean up = true;
    boolean dde = false;
    long state = 0L;
    boolean triggered = false;

    public Chimeney() {
        ThisIsXmas.setupAssets();
        this.image = ThisIsXmas.assets.get(3);
    }

    @Override
    public void draw(MapGame mapGame) {
        ThisIsXmas thisIsXmas = (ThisIsXmas)mapGame;
        if (!this.dde) {
            this.y = this.up ? --this.y : ++this.y;
        }
        if (this.y > 130) {
            thisIsXmas.gameObject.remove(this);
        }
        if (this.state == 0L) {
            if (this.y < 110) {
                this.dde = true;
                this.state = System.currentTimeMillis();
            }
        } else if (System.currentTimeMillis() - this.state > 3000L && !this.triggered && this.dde) {
            this.dde = false;
            this.up = false;
            this.triggered = true;
            thisIsXmas.incrementStat(thisIsXmas.player.getUniqueId(), "kidsWithoutGifs", 1);
        }
        thisIsXmas.drawImage(this.x, this.y, this.image);
    }
}

