/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.ChatColor
 *  org.bukkit.inventory.ItemStack
 */
package xyz.rodeldev.miniboardgames.games;

import org.bukkit.ChatColor;
import org.bukkit.inventory.ItemStack;
import xyz.rodeldev.miniboardgames.database.DataBaseManager;
import xyz.rodeldev.miniboardgames.games.GameType;

public interface GameInfo {
    public String getName();

    default public String getDBName() {
        return DataBaseManager.getTableName(this.getProgramName());
    }

    default public String getProgramName() {
        return this.getName().toLowerCase();
    }

    public int getMinPlayers();

    public int getMaxPlayers();

    public ItemStack getItemIcon();

    public ChatColor getMinigameNameColor();

    public GameType getType();

    default public boolean canBePlayedWithAI() {
        return false;
    }
}

