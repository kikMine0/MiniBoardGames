/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.DyeColor
 *  org.bukkit.block.banner.Pattern
 *  org.bukkit.block.banner.PatternType
 *  org.bukkit.inventory.ItemFlag
 *  org.bukkit.inventory.ItemStack
 *  org.bukkit.inventory.meta.BannerMeta
 *  org.bukkit.inventory.meta.ItemMeta
 */
package xyz.rodeldev.miniboardgames.utils;

import java.util.HashMap;
import java.util.LinkedList;
import org.bukkit.DyeColor;
import org.bukkit.block.banner.Pattern;
import org.bukkit.block.banner.PatternType;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.BannerMeta;
import org.bukkit.inventory.meta.ItemMeta;
import xyz.rodeldev.miniboardgames.utils.Helper;

public class BannerBuilder {
    public static ItemStack build(DyeColor dyeColor, Pattern ... patternArray) {
        ItemStack itemStack = new ItemStack(Helper.getMaterialFallback2(dyeColor.name() + "_BANNER", "WHITE_BANNER"), 1);
        BannerMeta bannerMeta = (BannerMeta)itemStack.getItemMeta();
        for (Pattern pattern : patternArray) {
            bannerMeta.addPattern(pattern);
        }
        bannerMeta.addItemFlags(new ItemFlag[]{ItemFlag.HIDE_ADDITIONAL_TOOLTIP});
        itemStack.setItemMeta((ItemMeta)bannerMeta);
        return itemStack;
    }

    public static int convertDyeColor(DyeColor dyeColor) {
        return 0;
    }

    public static ItemStack buildCharacter(String string, DyeColor dyeColor, DyeColor dyeColor2) {
        HashMap<Character, ItemStack> hashMap = new HashMap<Character, ItemStack>();
        hashMap.put(Character.valueOf('A'), BannerBuilder.build(dyeColor2, new Pattern(dyeColor, PatternType.HALF_HORIZONTAL), new Pattern(dyeColor, PatternType.STRIPE_BOTTOM), new Pattern(dyeColor2, PatternType.STRIPE_RIGHT), new Pattern(dyeColor2, PatternType.STRIPE_LEFT), new Pattern(dyeColor2, PatternType.STRIPE_TOP), new Pattern(dyeColor, PatternType.BORDER)));
        hashMap.put(Character.valueOf('B'), BannerBuilder.build(dyeColor2, new Pattern(dyeColor, PatternType.STRIPE_CENTER), new Pattern(dyeColor2, PatternType.STRIPE_BOTTOM), new Pattern(dyeColor2, PatternType.STRIPE_TOP), new Pattern(dyeColor2, PatternType.STRIPE_MIDDLE), new Pattern(dyeColor, PatternType.BORDER)));
        hashMap.put(Character.valueOf('C'), BannerBuilder.build(dyeColor, new Pattern(dyeColor2, PatternType.STRIPE_LEFT), new Pattern(dyeColor2, PatternType.STRIPE_TOP), new Pattern(dyeColor2, PatternType.STRIPE_BOTTOM), new Pattern(dyeColor, PatternType.BORDER)));
        hashMap.put(Character.valueOf('D'), BannerBuilder.build(dyeColor, new Pattern(dyeColor2, PatternType.STRIPE_LEFT), new Pattern(dyeColor2, PatternType.STRIPE_BOTTOM), new Pattern(dyeColor, PatternType.DIAGONAL_UP_RIGHT), new Pattern(dyeColor2, PatternType.STRIPE_DOWNRIGHT), new Pattern(dyeColor, PatternType.BORDER)));
        hashMap.put(Character.valueOf('E'), BannerBuilder.build(dyeColor, new Pattern(dyeColor2, PatternType.STRIPE_MIDDLE), new Pattern(dyeColor, PatternType.STRIPE_RIGHT), new Pattern(dyeColor2, PatternType.STRIPE_LEFT), new Pattern(dyeColor2, PatternType.STRIPE_BOTTOM), new Pattern(dyeColor2, PatternType.STRIPE_TOP), new Pattern(dyeColor, PatternType.BORDER)));
        hashMap.put(Character.valueOf('F'), BannerBuilder.build(dyeColor, new Pattern(dyeColor2, PatternType.STRIPE_MIDDLE), new Pattern(dyeColor, PatternType.STRIPE_RIGHT), new Pattern(dyeColor2, PatternType.STRIPE_LEFT), new Pattern(dyeColor2, PatternType.STRIPE_TOP), new Pattern(dyeColor, PatternType.BORDER)));
        hashMap.put(Character.valueOf('G'), BannerBuilder.build(dyeColor, new Pattern(dyeColor2, PatternType.STRIPE_RIGHT), new Pattern(dyeColor, PatternType.HALF_HORIZONTAL), new Pattern(dyeColor2, PatternType.STRIPE_BOTTOM), new Pattern(dyeColor2, PatternType.STRIPE_LEFT), new Pattern(dyeColor2, PatternType.STRIPE_TOP), new Pattern(dyeColor, PatternType.BORDER)));
        hashMap.put(Character.valueOf('H'), BannerBuilder.build(dyeColor, new Pattern(dyeColor2, PatternType.STRIPE_MIDDLE), new Pattern(dyeColor2, PatternType.STRIPE_RIGHT), new Pattern(dyeColor2, PatternType.STRIPE_LEFT), new Pattern(dyeColor, PatternType.BORDER)));
        hashMap.put(Character.valueOf('I'), BannerBuilder.build(dyeColor, new Pattern(dyeColor2, PatternType.STRIPE_TOP), new Pattern(dyeColor2, PatternType.STRIPE_BOTTOM), new Pattern(dyeColor2, PatternType.STRIPE_CENTER), new Pattern(dyeColor, PatternType.BORDER)));
        hashMap.put(Character.valueOf('J'), BannerBuilder.build(dyeColor, new Pattern(dyeColor2, PatternType.STRIPE_LEFT), new Pattern(dyeColor, PatternType.HALF_HORIZONTAL), new Pattern(dyeColor2, PatternType.STRIPE_BOTTOM), new Pattern(dyeColor2, PatternType.STRIPE_RIGHT), new Pattern(dyeColor, PatternType.BORDER)));
        hashMap.put(Character.valueOf('K'), BannerBuilder.build(dyeColor, new Pattern(dyeColor2, PatternType.STRIPE_LEFT), new Pattern(dyeColor2, PatternType.STRIPE_LEFT), new Pattern(dyeColor2, PatternType.STRIPE_MIDDLE), new Pattern(dyeColor, PatternType.HALF_VERTICAL_RIGHT), new Pattern(dyeColor2, PatternType.CROSS), new Pattern(dyeColor, PatternType.BORDER)));
        hashMap.put(Character.valueOf('L'), BannerBuilder.build(dyeColor, new Pattern(dyeColor2, PatternType.STRIPE_LEFT), new Pattern(dyeColor2, PatternType.STRIPE_BOTTOM), new Pattern(dyeColor, PatternType.BORDER)));
        hashMap.put(Character.valueOf('M'), BannerBuilder.build(dyeColor, new Pattern(dyeColor2, PatternType.TRIANGLE_TOP), new Pattern(dyeColor, PatternType.TRIANGLES_TOP), new Pattern(dyeColor2, PatternType.STRIPE_LEFT), new Pattern(dyeColor2, PatternType.STRIPE_RIGHT), new Pattern(dyeColor, PatternType.BORDER)));
        hashMap.put(Character.valueOf('N'), BannerBuilder.build(dyeColor, new Pattern(dyeColor2, PatternType.STRIPE_LEFT), new Pattern(dyeColor, PatternType.DIAGONAL_UP_RIGHT), new Pattern(dyeColor2, PatternType.STRIPE_DOWNRIGHT), new Pattern(dyeColor2, PatternType.STRIPE_RIGHT), new Pattern(dyeColor, PatternType.BORDER)));
        hashMap.put(Character.valueOf('O'), BannerBuilder.build(dyeColor, new Pattern(dyeColor2, PatternType.STRIPE_LEFT), new Pattern(dyeColor2, PatternType.STRIPE_RIGHT), new Pattern(dyeColor2, PatternType.STRIPE_TOP), new Pattern(dyeColor2, PatternType.STRIPE_BOTTOM), new Pattern(dyeColor, PatternType.BORDER)));
        hashMap.put(Character.valueOf('P'), BannerBuilder.build(dyeColor2, new Pattern(dyeColor, PatternType.HALF_HORIZONTAL), new Pattern(dyeColor2, PatternType.STRIPE_RIGHT), new Pattern(dyeColor, PatternType.STRIPE_BOTTOM), new Pattern(dyeColor2, PatternType.STRIPE_LEFT), new Pattern(dyeColor2, PatternType.STRIPE_TOP), new Pattern(dyeColor, PatternType.BORDER)));
        hashMap.put(Character.valueOf('Q'), BannerBuilder.build(dyeColor, new Pattern(dyeColor2, PatternType.STRIPE_LEFT), new Pattern(dyeColor2, PatternType.STRIPE_TOP), new Pattern(dyeColor2, PatternType.STRIPE_RIGHT), new Pattern(dyeColor2, PatternType.STRIPE_BOTTOM), new Pattern(dyeColor, PatternType.BORDER), new Pattern(dyeColor2, PatternType.SQUARE_BOTTOM_RIGHT)));
        hashMap.put(Character.valueOf('R'), BannerBuilder.build(dyeColor, new Pattern(dyeColor2, PatternType.CROSS), new Pattern(dyeColor, PatternType.HALF_VERTICAL), new Pattern(dyeColor2, PatternType.HALF_HORIZONTAL), new Pattern(dyeColor2, PatternType.STRIPE_MIDDLE), new Pattern(dyeColor2, PatternType.STRIPE_LEFT), new Pattern(dyeColor, PatternType.BORDER)));
        hashMap.put(Character.valueOf('S'), BannerBuilder.build(dyeColor, new Pattern(dyeColor2, PatternType.STRIPE_BOTTOM), new Pattern(dyeColor2, PatternType.STRIPE_TOP), new Pattern(dyeColor2, PatternType.STRIPE_DOWNRIGHT), new Pattern(dyeColor, PatternType.BORDER)));
        hashMap.put(Character.valueOf('T'), BannerBuilder.build(dyeColor, new Pattern(dyeColor2, PatternType.STRIPE_TOP), new Pattern(dyeColor2, PatternType.STRIPE_CENTER), new Pattern(dyeColor, PatternType.BORDER)));
        hashMap.put(Character.valueOf('U'), BannerBuilder.build(dyeColor, new Pattern(dyeColor2, PatternType.STRIPE_LEFT), new Pattern(dyeColor2, PatternType.STRIPE_BOTTOM), new Pattern(dyeColor2, PatternType.STRIPE_RIGHT), new Pattern(dyeColor, PatternType.BORDER)));
        hashMap.put(Character.valueOf('V'), BannerBuilder.build(dyeColor, new Pattern(dyeColor2, PatternType.STRIPE_LEFT), new Pattern(dyeColor, PatternType.TRIANGLE_BOTTOM), new Pattern(dyeColor2, PatternType.STRIPE_DOWNLEFT), new Pattern(dyeColor, PatternType.BORDER)));
        hashMap.put(Character.valueOf('W'), BannerBuilder.build(dyeColor, new Pattern(dyeColor2, PatternType.TRIANGLE_BOTTOM), new Pattern(dyeColor, PatternType.TRIANGLES_BOTTOM), new Pattern(dyeColor2, PatternType.STRIPE_RIGHT), new Pattern(dyeColor2, PatternType.STRIPE_LEFT), new Pattern(dyeColor, PatternType.BORDER)));
        hashMap.put(Character.valueOf('X'), BannerBuilder.build(dyeColor, new Pattern(dyeColor2, PatternType.STRIPE_TOP), new Pattern(dyeColor2, PatternType.STRIPE_BOTTOM), new Pattern(dyeColor, PatternType.STRIPE_CENTER), new Pattern(dyeColor2, PatternType.CROSS), new Pattern(dyeColor, PatternType.BORDER)));
        hashMap.put(Character.valueOf('Y'), BannerBuilder.build(dyeColor, new Pattern(dyeColor2, PatternType.CROSS), new Pattern(dyeColor, PatternType.HALF_VERTICAL_RIGHT), new Pattern(dyeColor2, PatternType.STRIPE_DOWNLEFT), new Pattern(dyeColor, PatternType.BORDER)));
        hashMap.put(Character.valueOf('Z'), BannerBuilder.build(dyeColor, new Pattern(dyeColor2, PatternType.STRIPE_TOP), new Pattern(dyeColor2, PatternType.STRIPE_BOTTOM), new Pattern(dyeColor2, PatternType.STRIPE_DOWNLEFT), new Pattern(dyeColor, PatternType.BORDER)));
        hashMap.put(Character.valueOf('1'), BannerBuilder.build(dyeColor, new Pattern(dyeColor2, PatternType.SQUARE_TOP_LEFT), new Pattern(dyeColor, PatternType.BORDER), new Pattern(dyeColor2, PatternType.STRIPE_CENTER), new Pattern(dyeColor, PatternType.BORDER)));
        hashMap.put(Character.valueOf('2'), BannerBuilder.build(dyeColor, new Pattern(dyeColor2, PatternType.STRIPE_TOP), new Pattern(dyeColor, PatternType.RHOMBUS), new Pattern(dyeColor2, PatternType.STRIPE_DOWNLEFT), new Pattern(dyeColor2, PatternType.STRIPE_BOTTOM), new Pattern(dyeColor, PatternType.BORDER)));
        hashMap.put(Character.valueOf('3'), BannerBuilder.build(dyeColor, new Pattern(dyeColor2, PatternType.STRIPE_MIDDLE), new Pattern(dyeColor, PatternType.STRIPE_LEFT), new Pattern(dyeColor2, PatternType.STRIPE_BOTTOM), new Pattern(dyeColor2, PatternType.STRIPE_TOP), new Pattern(dyeColor2, PatternType.STRIPE_RIGHT), new Pattern(dyeColor, PatternType.BORDER)));
        hashMap.put(Character.valueOf('4'), BannerBuilder.build(dyeColor, new Pattern(dyeColor, PatternType.HALF_HORIZONTAL), new Pattern(dyeColor2, PatternType.STRIPE_LEFT), new Pattern(dyeColor, PatternType.STRIPE_BOTTOM), new Pattern(dyeColor2, PatternType.STRIPE_RIGHT), new Pattern(dyeColor2, PatternType.STRIPE_MIDDLE), new Pattern(dyeColor, PatternType.BORDER)));
        hashMap.put(Character.valueOf('5'), BannerBuilder.build(dyeColor, new Pattern(dyeColor2, PatternType.STRIPE_BOTTOM), new Pattern(dyeColor2, PatternType.STRIPE_DOWNRIGHT), new Pattern(dyeColor, PatternType.CURLY_BORDER), new Pattern(dyeColor2, PatternType.SQUARE_BOTTOM_LEFT), new Pattern(dyeColor2, PatternType.STRIPE_TOP), new Pattern(dyeColor, PatternType.BORDER)));
        hashMap.put(Character.valueOf('6'), BannerBuilder.build(dyeColor, new Pattern(dyeColor2, PatternType.STRIPE_RIGHT), new Pattern(dyeColor, PatternType.HALF_HORIZONTAL), new Pattern(dyeColor2, PatternType.STRIPE_BOTTOM), new Pattern(dyeColor2, PatternType.STRIPE_MIDDLE), new Pattern(dyeColor2, PatternType.STRIPE_LEFT), new Pattern(dyeColor2, PatternType.STRIPE_TOP), new Pattern(dyeColor, PatternType.BORDER)));
        hashMap.put(Character.valueOf('7'), BannerBuilder.build(dyeColor, new Pattern(dyeColor2, PatternType.STRIPE_TOP), new Pattern(dyeColor, PatternType.DIAGONAL_RIGHT), new Pattern(dyeColor2, PatternType.STRIPE_DOWNLEFT), new Pattern(dyeColor, PatternType.BORDER)));
        hashMap.put(Character.valueOf('8'), BannerBuilder.build(dyeColor, new Pattern(dyeColor2, PatternType.STRIPE_RIGHT), new Pattern(dyeColor2, PatternType.STRIPE_LEFT), new Pattern(dyeColor2, PatternType.STRIPE_BOTTOM), new Pattern(dyeColor2, PatternType.STRIPE_TOP), new Pattern(dyeColor2, PatternType.STRIPE_MIDDLE), new Pattern(dyeColor, PatternType.BORDER)));
        hashMap.put(Character.valueOf('9'), BannerBuilder.build(dyeColor, new Pattern(dyeColor2, PatternType.STRIPE_LEFT), new Pattern(dyeColor, PatternType.HALF_HORIZONTAL_BOTTOM), new Pattern(dyeColor2, PatternType.STRIPE_MIDDLE), new Pattern(dyeColor2, PatternType.STRIPE_TOP), new Pattern(dyeColor2, PatternType.STRIPE_RIGHT), new Pattern(dyeColor, PatternType.BORDER)));
        hashMap.put(Character.valueOf('0'), BannerBuilder.build(dyeColor, new Pattern(dyeColor2, PatternType.STRIPE_RIGHT), new Pattern(dyeColor2, PatternType.STRIPE_LEFT), new Pattern(dyeColor2, PatternType.STRIPE_BOTTOM), new Pattern(dyeColor2, PatternType.STRIPE_TOP), new Pattern(dyeColor2, PatternType.STRIPE_DOWNLEFT), new Pattern(dyeColor, PatternType.BORDER)));
        hashMap.put(Character.valueOf('?'), BannerBuilder.build(dyeColor, new Pattern(dyeColor2, PatternType.STRIPE_RIGHT), new Pattern(dyeColor, PatternType.HALF_HORIZONTAL_BOTTOM), new Pattern(dyeColor2, PatternType.STRIPE_TOP), new Pattern(dyeColor2, PatternType.STRIPE_MIDDLE), new Pattern(dyeColor2, PatternType.SQUARE_BOTTOM_LEFT), new Pattern(dyeColor, PatternType.BORDER)));
        hashMap.put(Character.valueOf('-'), BannerBuilder.build(dyeColor, new Pattern(dyeColor2, PatternType.STRIPE_MIDDLE), new Pattern(dyeColor, PatternType.BORDER)));
        hashMap.put(Character.valueOf('+'), BannerBuilder.build(dyeColor, new Pattern(dyeColor2, PatternType.STRIPE_CENTER), new Pattern(dyeColor2, PatternType.STRIPE_MIDDLE), new Pattern(dyeColor, PatternType.BORDER)));
        hashMap.put(Character.valueOf('!'), BannerBuilder.build(dyeColor, new Pattern(dyeColor2, PatternType.STRIPE_BOTTOM), new Pattern(dyeColor2, PatternType.HALF_HORIZONTAL), new Pattern(dyeColor, PatternType.STRIPE_RIGHT), new Pattern(dyeColor, PatternType.STRIPE_LEFT), new Pattern(dyeColor, PatternType.BORDER)));
        hashMap.put(Character.valueOf('='), BannerBuilder.build(dyeColor, new Pattern(dyeColor2, PatternType.HALF_HORIZONTAL_BOTTOM), new Pattern(dyeColor, PatternType.STRIPE_BOTTOM), new Pattern(dyeColor2, PatternType.HALF_HORIZONTAL), new Pattern(dyeColor, PatternType.STRIPE_TOP), new Pattern(dyeColor, PatternType.STRIPE_MIDDLE), new Pattern(dyeColor, PatternType.BORDER)));
        hashMap.put(Character.valueOf('_'), BannerBuilder.build(dyeColor, new Pattern(dyeColor2, PatternType.STRIPE_BOTTOM), new Pattern(dyeColor, PatternType.BORDER)));
        return (ItemStack)hashMap.get(Character.valueOf(string.toUpperCase().charAt(0)));
    }

    public static LinkedList<ItemStack> buildString(String string, DyeColor dyeColor, DyeColor dyeColor2) {
        LinkedList<ItemStack> linkedList = new LinkedList<ItemStack>();
        for (char c : string.toCharArray()) {
            if (c == ' ') {
                linkedList.add(BannerBuilder.build(dyeColor, new Pattern[0]));
                continue;
            }
            linkedList.add(BannerBuilder.buildCharacter(String.valueOf(c), dyeColor, dyeColor2));
        }
        return linkedList;
    }
}

