/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.command.CommandSender
 *  org.bukkit.entity.Player
 */
package xyz.rodeldev.miniboardgames.command;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import xyz.rodeldev.miniboardgames.MBG;
import xyz.rodeldev.miniboardgames.configuration.ConfigurationManager;
import xyz.rodeldev.miniboardgames.utils.Messenger;

public abstract class MBGCommand {
    public Player player;
    public CommandSender sender;
    public MBG pl = MBG.getInstance();
    protected String label;
    protected String subcommand;

    public void setSender(CommandSender commandSender) {
        if (commandSender instanceof Player) {
            this.player = (Player)commandSender;
        }
        this.sender = commandSender;
    }

    public boolean isAvailable() {
        return true;
    }

    public abstract boolean onCommand(String[] var1);

    public abstract String getPermission();

    public abstract String getConfigNode();

    public abstract boolean isPlayersOnly();

    public void help() {
        Messenger.sendMessage(this.sender, "&c/" + this.label + " " + this.subcommand + " " + ConfigurationManager.getConfigNode("mbg.command." + this.getConfigNode() + ".help", String.class));
    }

    public static boolean testPermission(CommandSender commandSender, String string) {
        Messenger.sendMessage(commandSender, commandSender.hasPermission(string) ? "" : ConfigurationManager.getConfigNode("mbg.nopermission", String.class).toString());
        return commandSender.hasPermission(string);
    }
}

