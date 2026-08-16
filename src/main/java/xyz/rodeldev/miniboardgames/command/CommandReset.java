/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.Bukkit
 *  org.bukkit.OfflinePlayer
 */
package xyz.rodeldev.miniboardgames.command;

import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import xyz.rodeldev.miniboardgames.MBG;
import xyz.rodeldev.miniboardgames.command.MBGCommand;
import xyz.rodeldev.miniboardgames.configuration.ConfigurationManager;
import xyz.rodeldev.miniboardgames.games.MBGGame;
import xyz.rodeldev.miniboardgames.utils.Helper;
import xyz.rodeldev.miniboardgames.utils.Messenger;

public class CommandReset
extends MBGCommand {
    @Override
    public boolean onCommand(String[] stringArray) {
        if (stringArray.length >= 2) {
            OfflinePlayer offlinePlayer = Bukkit.getOfflinePlayer((String)stringArray[0]);
            if (!offlinePlayer.hasPlayedBefore()) {
                Messenger.sendMessage(this.sender, Helper.format(ConfigurationManager.getConfigNode("mbg.notfound", String.class), "{string}:" + stringArray[0]));
                return true;
            }
            MBGGame mBGGame = Helper.findGameFromDisplay(stringArray[1]);
            if (mBGGame == null) {
                Messenger.sendMessage(this.sender, Helper.format(ConfigurationManager.getConfigNode("mbg.invite.invalidgame", String.class), "{game}:" + stringArray[1]));
                return true;
            }
            MBG.getDataBaseManager().query("DELETE FROM `" + mBGGame.getDBName() + "` WHERE `player` = '" + offlinePlayer.getUniqueId() + "'");
            Messenger.sendMessage(this.sender, Helper.format(ConfigurationManager.getMessageNode("command.reset.success", String.class), "{player}:" + offlinePlayer.getName(), "{game}:" + mBGGame.getDisplayName()));
            return true;
        }
        return false;
    }

    @Override
    public String getPermission() {
        return "reset";
    }

    @Override
    public String getConfigNode() {
        return "reset";
    }

    @Override
    public boolean isPlayersOnly() {
        return false;
    }
}

