/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.ChatColor
 *  org.bukkit.command.Command
 *  org.bukkit.command.CommandExecutor
 *  org.bukkit.command.CommandSender
 *  org.bukkit.command.TabCompleter
 *  org.bukkit.entity.Player
 */
package xyz.rodeldev.miniboardgames.command;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import xyz.rodeldev.miniboardgames.MBG;
import xyz.rodeldev.miniboardgames.command.CommandAccept;
import xyz.rodeldev.miniboardgames.command.CommandCancel;
import xyz.rodeldev.miniboardgames.command.CommandDebug;
import xyz.rodeldev.miniboardgames.command.CommandForce;
import xyz.rodeldev.miniboardgames.command.CommandList;
import xyz.rodeldev.miniboardgames.command.CommandPlay;
import xyz.rodeldev.miniboardgames.command.CommandPlayMoney;
import xyz.rodeldev.miniboardgames.command.CommandReload;
import xyz.rodeldev.miniboardgames.command.CommandReset;
import xyz.rodeldev.miniboardgames.command.CommandSpectate;
import xyz.rodeldev.miniboardgames.command.CommandStats;
import xyz.rodeldev.miniboardgames.command.CommandTop;
import xyz.rodeldev.miniboardgames.command.MBGCommand;
import xyz.rodeldev.miniboardgames.configuration.ConfigurationManager;
import xyz.rodeldev.miniboardgames.games.MBGGame;
import xyz.rodeldev.miniboardgames.utils.Helper;
import xyz.rodeldev.miniboardgames.utils.Messenger;

public class MBGCommands
implements CommandExecutor,
TabCompleter {
    private HashMap<String, MBGCommand> commands = new HashMap();
    private static final String CMD = "miniboardgames";

    public MBGCommands() {
        this.commands.put(ConfigurationManager.getConfigNode("mbg.command.list.cmd", String.class), new CommandList());
        this.commands.put(ConfigurationManager.getConfigNode("mbg.command.reload.cmd", String.class), new CommandReload());
        this.commands.put(ConfigurationManager.getConfigNode("mbg.command.accept.cmd", String.class), new CommandAccept());
        this.commands.put(ConfigurationManager.getConfigNode("mbg.command.cancel.cmd", String.class), new CommandCancel());
        this.commands.put(ConfigurationManager.getConfigNode("mbg.command.force.cmd", String.class), new CommandForce());
        this.commands.put(ConfigurationManager.getConfigNode("mbg.command.play.cmd", String.class), new CommandPlay());
        this.commands.put(ConfigurationManager.getConfigNode("mbg.command.spectate.cmd", String.class), new CommandSpectate());
        this.commands.put(ConfigurationManager.getConfigNode("mbg.command.stats.cmd", String.class), new CommandStats());
        this.commands.put(ConfigurationManager.getConfigNode("mbg.command.top.cmd", String.class), new CommandTop());
        this.commands.put(ConfigurationManager.getConfigNode("mbg.command.debug.cmd", String.class), new CommandDebug());
        this.commands.put(ConfigurationManager.getConfigNode("mbg.command.reset.cmd", String.class), new CommandReset());
        this.commands.put(ConfigurationManager.getConfigNode("mbg.command.playmoney.cmd", String.class), new CommandPlayMoney());
    }

    public List<String> onTabComplete(CommandSender commandSender, Command command, String string, String[] stringArray) {
        if (command.getName().equals(CMD)) {
            List<String> list = new ArrayList<String>();
            if (stringArray.length == 1) {
                List<String> list2;
                list = list2 = Helper.smartTabCompleter(this.commands.entrySet().stream().filter(entry -> ((MBGCommand)entry.getValue()).isAvailable()).map(entry -> (String)entry.getKey()).collect(Collectors.toList()), stringArray[stringArray.length - 1]);
            } else if (stringArray.length == 2) {
                if (stringArray[0].equalsIgnoreCase(ConfigurationManager.getConfigNode("mbg.command.top.cmd", String.class)) || stringArray[0].equalsIgnoreCase(ConfigurationManager.getConfigNode("mbg.command.stats.cmd", String.class)) || stringArray[0].equalsIgnoreCase(ConfigurationManager.getConfigNode("mbg.command.force.cmd", String.class))) {
                    ArrayList<String> arrayList = new ArrayList<String>();
                    for (Map.Entry<String, MBGGame> entry2 : MBG.getInstance().getAllGamesHM().entrySet()) {
                        arrayList.add(ChatColor.stripColor((String)ChatColor.translateAlternateColorCodes((char)'&', (String)ConfigurationManager.getGameNode(entry2.getValue().getProgramName(), "displayName", String.class))));
                    }
                    arrayList.add(ConfigurationManager.getConfigNode("mbg.database.columns.timesPlayed", String.class).replace(" ", "_"));
                    List<String> list3 = Helper.smartTabCompleter(arrayList, stringArray[stringArray.length - 1]);
                    list = list3;
                }
            } else if (stringArray.length == 3) {
                LinkedHashMap<String, String> object;
                List<String> list4;
                MBGGame object2;
                if (stringArray[0].equalsIgnoreCase(ConfigurationManager.getConfigNode("mbg.command.reset.cmd", String.class)) || stringArray[0].equalsIgnoreCase(ConfigurationManager.getConfigNode("mbg.command.debug.cmd", String.class))) {
                    List<String> completions = new ArrayList<String>();
                    for (Map.Entry<String, MBGGame> gameEntry : MBG.getInstance().getAllGamesHM().entrySet()) {
                        completions.add(ChatColor.stripColor((String)ChatColor.translateAlternateColorCodes((char)'&', (String)ConfigurationManager.getGameNode(gameEntry.getValue().getProgramName(), "displayName", String.class))));
                    }
                    completions.add(ConfigurationManager.getConfigNode("mbg.database.columns.timesPlayed", String.class).replace(" ", "_"));
                    list = Helper.smartTabCompleter(completions, stringArray[stringArray.length - 1]);
                }
                if (stringArray[0].equalsIgnoreCase(ConfigurationManager.getConfigNode("mbg.command.top.cmd", String.class)) && (object2 = (MBGGame)Helper.findGameFromDisplay(stringArray[1])) != null) {
                    list4 = new ArrayList<String>();
                    object = new LinkedHashMap<String, String>();
                    object.put("timesPlayed", "INT(10)");
                    for (Map.Entry<String, String> entry3 : object2.registerDBStats(object).entrySet()) {
                        list4.add(ConfigurationManager.getConfigNode("mbg.database.columns." + entry3.getKey(), String.class).replace(" ", "_"));
                    }
                    list = list4 = Helper.smartTabCompleter(list4, stringArray[stringArray.length - 1]);
                }
            }
            return list.isEmpty() ? null : list;
        }
        return null;
    }

    public boolean onCommand(CommandSender commandSender, Command command, String string, String[] stringArray) {
        if (command.getName().equals(CMD)) {
            if (stringArray.length != 0 && this.commands.containsKey(stringArray[0])) {
                MBGCommand mBGCommand = this.commands.get(stringArray[0]);
                if (!mBGCommand.isAvailable()) {
                    return true;
                }
                if (mBGCommand.getPermission().equalsIgnoreCase("E") || MBGCommand.testPermission(commandSender, "miniboardgames." + mBGCommand.getPermission())) {
                    ArrayList<String> arrayList = new ArrayList<String>();
                    boolean bl = false;
                    for (String string2 : stringArray) {
                        if (bl) {
                            arrayList.add(string2);
                        }
                        bl = true;
                    }
                    MBGCommand mBGCommand2 = mBGCommand;
                    mBGCommand2.label = string;
                    mBGCommand2.subcommand = stringArray[0];
                    mBGCommand2.setSender(commandSender);
                    if (mBGCommand2.isPlayersOnly() && !(commandSender instanceof Player)) {
                        Messenger.sendMessage(commandSender, ConfigurationManager.getMessageNode("command.playersonly", String.class));
                        return true;
                    }
                    int n = mBGCommand2.onCommand(arrayList.toArray(new String[0])) ? 1 : 0;
                    if (n == 0) {
                        Messenger.sendMessage(commandSender, "&a/" + string + " " + stringArray[0] + " " + ConfigurationManager.getConfigNode("mbg.command." + mBGCommand.getConfigNode() + ".help", String.class));
                    }
                }
            } else {
                this.help(commandSender, string);
            }
        }
        return true;
    }

    public MBGCommand getCommandClass(String string) {
        return this.commands.containsKey(string) ? this.commands.get(string) : null;
    }

    public boolean help(CommandSender commandSender, String string) {
        if (commandSender.hasPermission("miniboardgames.help")) {
            Messenger.sendMessage(commandSender, Helper.format(ConfigurationManager.getMessageNode("command.version", String.class), "{version}:" + MBG.getInstance().getDescription().getVersion()));
            Messenger.sendMessage(commandSender, ConfigurationManager.getMessageNode("command.credit", String.class));
            for (Map.Entry<String, MBGCommand> entry : this.commands.entrySet()) {
                if (!entry.getValue().isAvailable() || !commandSender.hasPermission("miniboardgames." + entry.getValue().getPermission())) continue;
                Messenger.sendMessage(commandSender, "&a/" + string + " " + entry.getKey() + " " + ConfigurationManager.getConfigNode("mbg.command." + entry.getValue().getConfigNode() + ".help", String.class));
            }
            return true;
        }
        return false;
    }
}

