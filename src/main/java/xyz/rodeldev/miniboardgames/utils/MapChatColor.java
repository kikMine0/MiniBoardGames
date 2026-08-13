/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.ChatColor
 */
package xyz.rodeldev.miniboardgames.utils;

import org.bukkit.ChatColor;

public enum MapChatColor {
    BLACK(ChatColor.BLACK, 0),
    DARK_BLUE(ChatColor.DARK_BLUE, 50),
    DARK_GREEN(ChatColor.DARK_GREEN, 110),
    DARK_AQUA(ChatColor.DARK_AQUA, 127),
    DARK_RED(ChatColor.DARK_RED, 19),
    DARK_PURPLE(ChatColor.DARK_PURPLE, 66),
    GOLD(ChatColor.GOLD, 75),
    DARK_GRAY(ChatColor.DARK_GRAY, 86),
    BLUE(ChatColor.BLUE, 102),
    GREEN(ChatColor.GREEN, 78),
    AQUA(ChatColor.AQUA, 126),
    RED(ChatColor.RED, 18),
    LIGHT_PURPLE(ChatColor.LIGHT_PURPLE, 82),
    YELLOW(ChatColor.YELLOW, 122),
    WHITE(ChatColor.WHITE, 58);

    private ChatColor parent;
    private int mapValue;

    private MapChatColor(ChatColor chatColor, int n2) {
        this.parent = chatColor;
        this.mapValue = n2;
    }

    public ChatColor getParent() {
        return this.parent;
    }

    public int getMapValue() {
        return this.mapValue;
    }

    public static String replaceColorCode(String string) {
        char[] cArray = string.toCharArray();
        String string2 = "";
        for (int i = 0; i < cArray.length; ++i) {
            if (cArray[i] == '&' && "0123456789AaBbCcDdEeFfKkLlMmNnOoRr".indexOf(cArray[i + 1]) > -1) {
                char c = Character.toLowerCase(cArray[i + 1]);
                string2 = string2 + '\u00a7';
                if (c == 'r' || c == 'l' || c == 'm' || c == 'n' || c == 'o') {
                    string2 = string2 + c;
                    continue;
                }
                MapChatColor mapChatColor = MapChatColor.getColorFromReplacer(Character.toLowerCase(cArray[i + 1]));
                if (mapChatColor == null) continue;
                string2 = string2 + mapChatColor.getMapValue() + ";";
                continue;
            }
            if (i == 0 && cArray[i] != '&') {
                string2 = string2 + cArray[i];
            }
            if (i - 1 == -1 || cArray[i - 1] == '&') continue;
            string2 = string2 + cArray[i];
        }
        return string2;
    }

    public static MapChatColor getColorFromReplacer(char c) {
        for (MapChatColor mapChatColor : MapChatColor.values()) {
            if (mapChatColor.getParent().getChar() != c) continue;
            return mapChatColor;
        }
        return null;
    }
}

