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
import xyz.rodeldev.miniboardgames.menus.GameRequest;
import xyz.rodeldev.miniboardgames.menus.MenuGame;
import xyz.rodeldev.miniboardgames.utils.Messenger;

public class CommandAccept
extends MBGCommand {
    @Override
    public boolean onCommand(String[] stringArray) {
        GameRequest gameRequest = MenuGame.hasRequest(this.player.getUniqueId());
        if (gameRequest != null) {
            if (gameRequest.players.get(this.player.getUniqueId()) != GameRequest.RequestStatus.WAITING) {
                Messenger.sendMessage((CommandSender)this.player, ConfigurationManager.getConfigNode("mbg.invite.alreadyaccept", String.class));
            } else {
                if (gameRequest.betting != -1 && !MBG.econ.has((OfflinePlayer)this.player, (double)gameRequest.betting)) {
                    Messenger.sendMessage((CommandSender)this.player, ConfigurationManager.getConfigNode("mbg.cost.nomoney", String.class));
                    return true;
                }
                gameRequest.setPlayer(this.player.getUniqueId(), GameRequest.RequestStatus.ACCEPTED, new String[0]);
            }
        } else {
            Messenger.sendMessage((CommandSender)this.player, ConfigurationManager.getConfigNode("mbg.invite.donthave", String.class));
        }
        return true;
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
        return "accept";
    }
}

