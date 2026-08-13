/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.ChatColor
 *  org.bukkit.command.CommandSender
 */
package xyz.rodeldev.miniboardgames.utils;

import org.bukkit.ChatColor;
import org.bukkit.command.CommandSender;
import xyz.rodeldev.miniboardgames.configuration.ConfigurationManager;
import xyz.rodeldev.miniboardgames.utils.Helper;

public class Messenger {
    private static String header = "&c[&2Mini&4Board&3Games&c]";

    public static void sendMessage(CommandSender commandSender, String string) {
        if (commandSender == null) {
            return;
        }
        if (!string.equals("")) {
            commandSender.sendMessage(ChatColor.translateAlternateColorCodes((char)'&', (String)(header + " &a" + string)));
        }
    }

    public static boolean checkNumber(CommandSender commandSender, String string) {
        if (!Helper.isNumeric(string)) {
            Messenger.sendMessage(commandSender, Helper.format(ConfigurationManager.getConfigNode("mbg.mustnumber", String.class), "{string}:" + string));
            return false;
        }
        return true;
    }

    public static String getHeader() {
        return header;
    }

    static {
        header = ConfigurationManager.getConfigNode("mbg.header", String.class);
    }
}

