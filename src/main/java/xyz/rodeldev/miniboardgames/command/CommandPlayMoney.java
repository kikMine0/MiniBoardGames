/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.OfflinePlayer
 *  org.bukkit.command.CommandSender
 */
package xyz.rodeldev.miniboardgames.command;

import org.bukkit.OfflinePlayer;
import org.bukkit.command.CommandSender;
import xyz.rodeldev.miniboardgames.MBG;
import xyz.rodeldev.miniboardgames.command.MBGCommand;
import xyz.rodeldev.miniboardgames.configuration.ConfigurationManager;
import xyz.rodeldev.miniboardgames.games.MBGGame;
import xyz.rodeldev.miniboardgames.menus.MenuGame;
import xyz.rodeldev.miniboardgames.menus.MenuPlayers;
import xyz.rodeldev.miniboardgames.utils.Helper;
import xyz.rodeldev.miniboardgames.utils.Messenger;

public class CommandPlayMoney
extends MBGCommand {
    @Override
    public boolean onCommand(String[] stringArray) {
        if (stringArray.length >= 1) {
            if (Messenger.checkNumber(this.sender, stringArray[0])) {
                int n = 0;
                n = Integer.parseInt(stringArray[0]);
                if (MBG.econ.has((OfflinePlayer)this.player, (double)n)) {
                    int n2 = ConfigurationManager.getConfigNode("mbg.bet.maximum", Integer.class);
                    if (n2 != -1 && n > n2) {
                        Messenger.sendMessage(this.sender, Helper.format(ConfigurationManager.getConfigNode("mbg.bet.maximum_reached", String.class), "{amount}:" + n2));
                        return true;
                    }
                    if (stringArray.length >= 2) {
                        MBGGame mBGGame = Helper.findGameFromDisplay(stringArray[1]);
                        if (mBGGame == null) {
                            Messenger.sendMessage(this.sender, Helper.format(ConfigurationManager.getConfigNode("mbg.invite.invalidgame", String.class), "{game}:" + stringArray[1]));
                            return true;
                        }
                        MenuPlayers menuPlayers = new MenuPlayers(mBGGame);
                        menuPlayers.betting = n;
                        menuPlayers.initialize(this.player);
                    } else {
                        MenuGame menuGame = new MenuGame();
                        menuGame.betting = n;
                        menuGame.initialize(this.player);
                    }
                } else {
                    Messenger.sendMessage((CommandSender)this.player, ConfigurationManager.getConfigNode("mbg.cost.nomoney", String.class));
                }
            }
        } else {
            this.help();
        }
        return true;
    }

    @Override
    public boolean isAvailable() {
        return ConfigurationManager.getConfigNode("mbg.bet.enabled", Boolean.class) != false && MBG.econ != null;
    }

    @Override
    public String getPermission() {
        return "playmoney";
    }

    @Override
    public String getConfigNode() {
        return "playmoney";
    }

    @Override
    public boolean isPlayersOnly() {
        return true;
    }
}

