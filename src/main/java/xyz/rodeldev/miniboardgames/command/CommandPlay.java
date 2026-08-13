/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.entity.Player
 */
package xyz.rodeldev.miniboardgames.command;

import java.util.Arrays;
import java.util.function.Consumer;
import org.bukkit.entity.Player;
import xyz.rodeldev.miniboardgames.MBG;
import xyz.rodeldev.miniboardgames.command.MBGCommand;
import xyz.rodeldev.miniboardgames.configuration.ConfigurationManager;
import xyz.rodeldev.miniboardgames.games.MBGGame;
import xyz.rodeldev.miniboardgames.manager.GameManager;
import xyz.rodeldev.miniboardgames.menus.MenuGame;
import xyz.rodeldev.miniboardgames.menus.MenuPlayers;
import xyz.rodeldev.miniboardgames.menus.PayMenu;
import xyz.rodeldev.miniboardgames.utils.Helper;
import xyz.rodeldev.miniboardgames.utils.Messenger;

public class CommandPlay
extends MBGCommand {
    @Override
    public boolean onCommand(String[] stringArray) {
        int n = ConfigurationManager.getConfigNode("mbg.maxActiveGames", Integer.class);
        if (n != -1 && MBG.getInstance().mapGames.size() + MBG.getInstance().games.size() > n) {
            Messenger.sendMessage(this.sender, ConfigurationManager.getConfigNode("mbg.maxActiveGamesMessage", String.class));
            return true;
        }
        if (this.sender.hasPermission("mbg.cantplay") && !this.sender.hasPermission("mbg.canplay")) {
            Messenger.sendMessage(this.sender, ConfigurationManager.getConfigNode("mbg.nopermission", String.class));
        }
        if (GameManager.checkPlayerInGame(this.player.getUniqueId()) != null) {
            Messenger.sendMessage(this.sender, ConfigurationManager.getConfigNode("mbg.youareingame", String.class));
            return true;
        }
        if (stringArray.length == 0) {
            new MenuGame().initialize(this.player);
        }
        if (stringArray.length == 1) {
            this.initGame(this.player, 1, stringArray[0]);
        }
        if (stringArray.length == 2) {
            if (Helper.isNumeric(stringArray[1])) {
                this.initGame(this.player, Integer.parseInt(stringArray[1]), stringArray[0]);
            } else {
                Messenger.sendMessage(this.sender, Helper.format(ConfigurationManager.getConfigNode("mbg.mustnumber", String.class), "{string}:" + stringArray[1]));
            }
        }
        if (stringArray.length > 2) {
            this.help();
        }
        return true;
    }

    public void initGame(final Player player, final int n, String string) {
        final MBGGame mBGGame = Helper.findGameFromDisplay(string);
        if (mBGGame == null) {
            Messenger.sendMessage(this.sender, Helper.format(ConfigurationManager.getConfigNode("mbg.invite.invalidgame", String.class), "{game}:" + string));
            return;
        }
        if (!Helper.checkGamePermission(player, mBGGame)) {
            return;
        }
        double d = ConfigurationManager.getGameNode(mBGGame.getProgramName(), "cost", Double.class);
        if (d == 0.0) {
            if (mBGGame.isSingle()) {
                MBG.initializeGame(mBGGame.getProgramName(), Arrays.asList(player), player.getUniqueId(), -1, n);
            } else {
                MenuPlayers menuPlayers = new MenuPlayers(mBGGame);
                menuPlayers.rounds = n;
                menuPlayers.initialize(player);
            }
        } else {
            PayMenu payMenu = new PayMenu(d, n);
            payMenu.initialize(player);
            payMenu.waitResponse(new Consumer<Integer>(){

                @Override
                public void accept(Integer n2) {
                    if (n2 == 1) {
                        MenuPlayers menuPlayers = new MenuPlayers(mBGGame);
                        menuPlayers.rounds = n;
                        menuPlayers.initialize(player);
                    }
                }
            });
        }
    }

    @Override
    public String getPermission() {
        return "E";
    }

    @Override
    public boolean isPlayersOnly() {
        return true;
    }

    @Override
    public String getConfigNode() {
        return "play";
    }
}

