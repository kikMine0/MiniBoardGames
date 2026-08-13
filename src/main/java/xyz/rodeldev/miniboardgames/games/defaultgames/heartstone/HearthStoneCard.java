/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.ChatColor
 *  org.bukkit.inventory.ItemStack
 */
package xyz.rodeldev.miniboardgames.games.defaultgames.heartstone;

import org.bukkit.ChatColor;
import org.bukkit.inventory.ItemStack;
import xyz.rodeldev.miniboardgames.games.defaultgames.heartstone.HearthStoneCards;
import xyz.rodeldev.miniboardgames.utils.SoundHelper;

public abstract class HearthStoneCard {
    public abstract int getMana();

    public abstract int getDamage();

    public abstract int getHeal();

    public abstract String getName();

    public abstract ItemStack getCard();

    public abstract SoundHelper getSound();

    public String dbName() {
        return HearthStoneCards.getDBName(this.getName());
    }

    public String getRawName() {
        return ChatColor.stripColor((String)ChatColor.translateAlternateColorCodes((char)'&', (String)this.getName().replace(" ", "_").toLowerCase()));
    }
}

