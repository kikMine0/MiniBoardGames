/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.Bukkit
 *  org.bukkit.Material
 *  org.bukkit.command.CommandSender
 *  org.bukkit.entity.Player
 */
package xyz.rodeldev.miniboardgames.command;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import xyz.rodeldev.miniboardgames.command.MBGCommand;
import xyz.rodeldev.miniboardgames.configuration.ConfigurationManager;
import xyz.rodeldev.miniboardgames.games.InventoryGame;
import xyz.rodeldev.miniboardgames.games.MBGGame;
import xyz.rodeldev.miniboardgames.games.map.MapGame;
import xyz.rodeldev.miniboardgames.games.map.Spectator;
import xyz.rodeldev.miniboardgames.manager.GameManager;
import xyz.rodeldev.miniboardgames.utils.Helper;
import xyz.rodeldev.miniboardgames.utils.Messenger;

public class CommandSpectate
extends MBGCommand {
    @Override
    public boolean onCommand(String[] stringArray) {
        if (stringArray.length == 1) {
            Player player = Bukkit.getPlayer((String)stringArray[0]);
            if (player != null) {
                MBGGame mBGGame = GameManager.checkPlayerInGame(player.getUniqueId());
                if (mBGGame != null) {
                    if (mBGGame instanceof InventoryGame) {
                        this.player.openInventory(((InventoryGame)mBGGame).getClientInventory(player.getUniqueId()));
                    } else if (mBGGame instanceof MapGame) {
                        if (this.player.getInventory().getItemInMainHand() == null || this.player.getInventory().getItemInMainHand().getType() == Material.AIR && player.getInventory().getItemInMainHand() != null && player.getInventory().getItemInMainHand().getType() == Material.FILLED_MAP) {
                            this.player.getInventory().setItemInMainHand(Helper.addLore(Helper.createMap(this.player, new Spectator((MapGame)mBGGame)), ConfigurationManager.getConfigNode("mbg.map.game", String.class)));
                            ((MapGame)mBGGame).spectators.add(this.player.getUniqueId());
                        } else {
                            Messenger.sendMessage((CommandSender)this.player, ConfigurationManager.getConfigNode("mbg.map.empty", String.class));
                        }
                    }
                    Messenger.sendMessage((CommandSender)player, Helper.format(ConfigurationManager.getConfigNode("mbg.startspectateother", String.class), "{player}:" + this.player.getDisplayName()));
                    Messenger.sendMessage((CommandSender)this.player, Helper.format(ConfigurationManager.getConfigNode("mbg.startspectate", String.class), "{player}:" + player.getDisplayName()));
                } else {
                    Messenger.sendMessage((CommandSender)this.player, ConfigurationManager.getConfigNode("mbg.spectate.notplayer", String.class));
                }
            } else {
                Messenger.sendMessage((CommandSender)this.player, ConfigurationManager.getConfigNode("mbg.spectate.notplayer", String.class));
            }
        }
        return true;
    }

    @Override
    public String getPermission() {
        return "spectate";
    }

    @Override
    public boolean isPlayersOnly() {
        return true;
    }

    @Override
    public String getConfigNode() {
        return "spectate";
    }
}

