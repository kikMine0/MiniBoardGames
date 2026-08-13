/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.Bukkit
 */
package xyz.rodeldev.miniboardgames.command;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import org.bukkit.Bukkit;
import xyz.rodeldev.miniboardgames.MBG;
import xyz.rodeldev.miniboardgames.command.MBGCommand;
import xyz.rodeldev.miniboardgames.configuration.ConfigurationManager;
import xyz.rodeldev.miniboardgames.games.MBGGame;
import xyz.rodeldev.miniboardgames.utils.Helper;
import xyz.rodeldev.miniboardgames.utils.Messenger;

public class CommandStats
extends MBGCommand {
    @Override
    public boolean onCommand(String[] stringArray) {
        UUID uUID = this.player.getUniqueId();
        if (stringArray.length == 2) {
            if (Bukkit.getOfflinePlayer((String)stringArray[1]).hasPlayedBefore()) {
                uUID = Bukkit.getOfflinePlayer((String)stringArray[1]).getUniqueId();
            } else {
                Messenger.sendMessage(this.sender, Helper.format(ConfigurationManager.getConfigNode("mbg.notfound", String.class), "{string}:" + stringArray[1]));
                return true;
            }
        }
        if (stringArray.length == 1 || stringArray.length == 2) {
            MBGGame mBGGame = Helper.findGameFromDisplay(stringArray[0]);
            if (mBGGame != null) {
                try {
                    ResultSet resultSet = MBG.getDataBaseManager().query("SELECT * FROM `" + mBGGame.getDBName() + "` WHERE `player`='" + uUID.toString() + "'");
                    if (uUID.equals(this.player.getUniqueId())) {
                        Messenger.sendMessage(this.sender, Helper.format(ConfigurationManager.getConfigNode("mbg.stats.check.your", String.class), "{game}:" + mBGGame.getDisplayName()));
                    } else {
                        String string = Bukkit.getPlayer((UUID)uUID) != null ? Bukkit.getPlayer((UUID)uUID).getDisplayName() : Bukkit.getOfflinePlayer((UUID)uUID).getName();
                        Messenger.sendMessage(this.sender, Helper.format(ConfigurationManager.getConfigNode("mbg.stats.check.player", String.class), "{player}:" + string, "{game}:" + mBGGame.getDisplayName()));
                    }
                    int n = 0;
                    while (resultSet.next()) {
                        ++n;
                        LinkedHashMap<String, String> linkedHashMap = new LinkedHashMap<String, String>();
                        linkedHashMap.put("timesPlayed", "INT(10)");
                        for (Map.Entry<String, String> entry : mBGGame.registerDBStats(linkedHashMap).entrySet()) {
                            String string = resultSet.getString(entry.getKey());
                            Messenger.sendMessage(this.sender, "&a" + ConfigurationManager.getConfigNode("mbg.database.columns." + entry.getKey(), String.class) + ": " + (string == null ? "0" : (entry.getKey().equals("record") && mBGGame.isRecordTime() ? (double)Integer.parseInt(string) / 1000.0 + "s" : string)));
                        }
                    }
                    if (n == 0) {
                        Messenger.sendMessage(this.sender, Helper.format(ConfigurationManager.getConfigNode("mbg.stats.nostat", String.class), "{game}:" + mBGGame.getDisplayName()));
                    }
                }
                catch (SQLException sQLException) {
                    sQLException.printStackTrace();
                }
            } else {
                Messenger.sendMessage(this.sender, Helper.format(ConfigurationManager.getConfigNode("mbg.invite.invalidgame", String.class), "{game}:" + stringArray[0]));
            }
            return true;
        }
        return false;
    }

    @Override
    public String getPermission() {
        return "stats";
    }

    @Override
    public String getConfigNode() {
        return "stats";
    }

    @Override
    public boolean isPlayersOnly() {
        return false;
    }
}

