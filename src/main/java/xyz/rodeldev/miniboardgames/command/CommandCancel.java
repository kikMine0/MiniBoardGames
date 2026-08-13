/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.command.CommandSender
 */
package xyz.rodeldev.miniboardgames.command;

import org.bukkit.command.CommandSender;
import xyz.rodeldev.miniboardgames.command.MBGCommand;
import xyz.rodeldev.miniboardgames.configuration.ConfigurationManager;
import xyz.rodeldev.miniboardgames.menus.GameRequest;
import xyz.rodeldev.miniboardgames.menus.MenuGame;
import xyz.rodeldev.miniboardgames.utils.Messenger;

public class CommandCancel
extends MBGCommand {
    @Override
    public boolean onCommand(String[] stringArray) {
        GameRequest gameRequest = MenuGame.hasRequest(this.player.getUniqueId());
        if (gameRequest != null && gameRequest.players.get(this.player.getUniqueId()) == GameRequest.RequestStatus.WAITING) {
            gameRequest.setPlayer(this.player.getUniqueId(), GameRequest.RequestStatus.DECLINED, new String[0]);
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
        return "cancel";
    }
}

