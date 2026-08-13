/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.DyeColor
 *  org.bukkit.inventory.ItemStack
 */
package xyz.rodeldev.miniboardgames.games.defaultgames.uno;

import org.bukkit.DyeColor;
import org.bukkit.inventory.ItemStack;
import xyz.rodeldev.miniboardgames.games.defaultgames.uno.UNOCardType;

public interface UNOCard {
    public DyeColor getColor();

    public UNOCardType getType();

    public int getNumber();

    public ItemStack getItemStack();
}

