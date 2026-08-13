/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.DyeColor
 *  org.bukkit.block.banner.Pattern
 *  org.bukkit.block.banner.PatternType
 *  org.bukkit.inventory.ItemStack
 */
package xyz.rodeldev.miniboardgames.games.defaultgames.ata;

import java.util.LinkedList;
import org.bukkit.DyeColor;
import org.bukkit.block.banner.Pattern;
import org.bukkit.block.banner.PatternType;
import org.bukkit.inventory.ItemStack;
import xyz.rodeldev.miniboardgames.utils.BannerBuilder;
import xyz.rodeldev.miniboardgames.utils.Helper;

public abstract class ApplesToApplesCard {
    public abstract String cardName();

    public abstract String[] cardLores();

    public static ApplesToApplesCard buildCard(final String string, final String ... stringArray) {
        return new ApplesToApplesCard(){

            @Override
            public String cardName() {
                return string;
            }

            @Override
            public String[] cardLores() {
                return stringArray;
            }
        };
    }

    public ItemStack getItem(Apple apple) {
        ItemStack itemStack;
        String string = "&4";
        if (apple == Apple.RED) {
            itemStack = BannerBuilder.build(DyeColor.RED, new Pattern(DyeColor.YELLOW, PatternType.CIRCLE), new Pattern(DyeColor.WHITE, PatternType.BORDER));
        } else {
            itemStack = BannerBuilder.build(DyeColor.LIME, new Pattern(DyeColor.GREEN, PatternType.CIRCLE), new Pattern(DyeColor.WHITE, PatternType.BORDER));
            string = "&2";
        }
        Helper.setItemName(itemStack, string + this.cardName());
        LinkedList<String> linkedList = new LinkedList<String>();
        for (String string2 : this.cardLores()) {
            linkedList.add((string == "&2" ? "&a" : "&c") + string2);
        }
        Helper.setItemLore(itemStack, linkedList.toArray(new String[0]));
        return itemStack;
    }

    public static enum Apple {
        RED,
        GREEN;

    }
}

