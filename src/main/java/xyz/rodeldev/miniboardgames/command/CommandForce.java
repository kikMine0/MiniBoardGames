/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.Bukkit
 *  org.bukkit.entity.Player
 */
package xyz.rodeldev.miniboardgames.command;

import java.util.ArrayList;
import java.util.UUID;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import xyz.rodeldev.miniboardgames.MBG;
import xyz.rodeldev.miniboardgames.command.MBGCommand;
import xyz.rodeldev.miniboardgames.configuration.ConfigurationManager;
import xyz.rodeldev.miniboardgames.games.MBGGame;
import xyz.rodeldev.miniboardgames.manager.GameManager;
import xyz.rodeldev.miniboardgames.utils.Helper;
import xyz.rodeldev.miniboardgames.utils.Messenger;

public class CommandForce
extends MBGCommand {
    @Override
    public boolean onCommand(String[] stringArray) {
        if (stringArray.length >= 2) {
            MBGGame mBGGame = Helper.findGameFromDisplay(stringArray[0]);
            ArrayList<UUID> arrayList = new ArrayList<UUID>();
            if (mBGGame != null) {
                int n = 0;
                for (String string : stringArray) {
                    if (n != 0 && Bukkit.getPlayer((String)string) != null && !arrayList.contains(Bukkit.getPlayer((String)string).getUniqueId())) {
                        if (Bukkit.getPlayer((String)string) == null) {
                            Messenger.sendMessage(this.sender, Helper.format(ConfigurationManager.getConfigNode("mbg.invite.error", String.class), "{player}:" + string));
                        } else if (GameManager.checkPlayerInGame(Bukkit.getPlayer((String)string).getUniqueId()) != null) {
                            Messenger.sendMessage(this.sender, Helper.format(ConfigurationManager.getConfigNode("mbg.invite.ingame", String.class), "{player}:" + string));
                        } else {
                            arrayList.add(Bukkit.getPlayer((String)string).getUniqueId());
                        }
                    }
                    ++n;
                }
                if (arrayList.size() < mBGGame.getMinPlayers()) {
                    Messenger.sendMessage(this.sender, Helper.format(ConfigurationManager.getConfigNode("mbg.invite.moreplayers", String.class), "{players}:" + mBGGame.getMinPlayers(), "{invite}:" + (mBGGame.getMinPlayers() - arrayList.size())));
                } else if (arrayList.size() > mBGGame.getMaxPlayers()) {
                    Messenger.sendMessage(this.sender, Helper.format(ConfigurationManager.getConfigNode("mbg.invite.lessplayers", String.class), "{players}:" + mBGGame.getMinPlayers(), "{invite}:" + (arrayList.size() - mBGGame.getMaxPlayers())));
                } else {
                    ArrayList arrayList2 = new ArrayList();
                    for (UUID uUID : arrayList) {
                        arrayList2.add(Bukkit.getPlayer((UUID)uUID));
                    }
                    MBG.initializeGame(mBGGame.getName(), arrayList2, ((Player)arrayList2.get(0)).getUniqueId(), -1, 1);
                }
                return true;
            }
            Messenger.sendMessage(this.sender, Helper.format(ConfigurationManager.getConfigNode("mbg.invite.invalidgame", String.class), "{game}:" + stringArray[0]));
        }
        return false;
    }

    @Override
    public String getPermission() {
        return "force";
    }

    @Override
    public boolean isPlayersOnly() {
        return false;
    }

    @Override
    public String getConfigNode() {
        return "force";
    }
}

