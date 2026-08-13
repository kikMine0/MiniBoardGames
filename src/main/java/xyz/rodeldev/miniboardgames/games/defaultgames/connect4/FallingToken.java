/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.inventory.ItemStack
 */
package xyz.rodeldev.miniboardgames.games.defaultgames.connect4;

import org.bukkit.inventory.ItemStack;
import xyz.rodeldev.miniboardgames.games.defaultgames.connect4.Connect4;

public class FallingToken {
    ItemStack stack;
    int x = 0;
    int y = 0;

    public boolean draw(Connect4 connect4, boolean bl) {
        if (this.y >= 5 || !connect4.getNewCover().equals((Object)connect4.getItem(connect4.getTurn(), connect4.getSlot(this.x, this.y + 1)))) {
            connect4.sendToAllClients(this.stack, connect4.getSlot(this.x, this.y));
            return false;
        }
        if (bl) {
            connect4.sendToAllClients(connect4.getNewCover(), connect4.getSlot(this.x, this.y));
            ++this.y;
        }
        connect4.sendToAllClients(this.stack, connect4.getSlot(this.x, this.y));
        return true;
    }
}

