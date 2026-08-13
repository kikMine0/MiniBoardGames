/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.md_5.bungee.api.ChatColor
 *  net.md_5.bungee.api.chat.BaseComponent
 *  net.md_5.bungee.api.chat.ClickEvent
 *  net.md_5.bungee.api.chat.ClickEvent$Action
 *  net.md_5.bungee.api.chat.TextComponent
 *  org.bukkit.Bukkit
 *  org.bukkit.command.CommandSender
 *  org.bukkit.entity.Player
 */
package xyz.rodeldev.miniboardgames.menus;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;
import net.md_5.bungee.api.ChatColor;
import net.md_5.bungee.api.chat.BaseComponent;
import net.md_5.bungee.api.chat.ClickEvent;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import xyz.rodeldev.miniboardgames.MBG;
import xyz.rodeldev.miniboardgames.configuration.ConfigurationManager;
import xyz.rodeldev.miniboardgames.games.MBGGame;
import xyz.rodeldev.miniboardgames.messages.Titles;
import xyz.rodeldev.miniboardgames.utils.Helper;
import xyz.rodeldev.miniboardgames.utils.Messenger;
import xyz.rodeldev.miniboardgames.utils.SoundHelper;
import xyz.rodeldev.miniboardgames.utils.TimerAPI;

public class GameRequest {
    public static List<GameRequest> requests = new ArrayList<GameRequest>();
    private static HashMap<String, Long> cooldown = new HashMap();
    public UUID sender;
    public MBGGame game;
    public HashMap<UUID, RequestStatus> players = new HashMap();
    public TimerAPI timer;
    public int rounds;
    public int betting = -1;

    public static boolean hasCooldown(UUID uUID, UUID uUID2) {
        String string = String.valueOf(uUID.toString()) + ":" + uUID2.toString();
        Long l = cooldown.get(string);
        if (l == null) {
            return false;
        }
        if (System.currentTimeMillis() - l > (long)ConfigurationManager.getConfigNode("mbg.invite.cancelCooldown", Integer.class).intValue() * 1000L) {
            cooldown.remove(string);
            return false;
        }
        return true;
    }

    public GameRequest(UUID uUID2, MBGGame mBGGame, List<UUID> list, int n, int n2) {
        this.sender = uUID2;
        this.game = mBGGame;
        this.rounds = n;
        this.betting = n2;
        Player player = Bukkit.getPlayer((UUID)uUID2);
        Messenger.sendMessage((CommandSender)player, Helper.format(ConfigurationManager.getConfigNode("mbg.invite.send", String.class), "{players}:" + list.stream().map(uUID -> Bukkit.getPlayer((UUID)uUID).getDisplayName()).collect(Collectors.joining("&a, &6"))));
        this.timer = new TimerAPI(ConfigurationManager.getConfigNode("mbg.invite.cancelseconds", Integer.class) * 1000);
        this.timer.start();
        this.players.put(uUID2, RequestStatus.ACCEPTED);
        for (UUID uUID3 : list) {
            if (uUID3.equals(uUID2)) continue;
            this.setPlayer(uUID3, RequestStatus.WAITING, new String[0]);
            Player player2 = Bukkit.getPlayer((UUID)uUID3);
            if (n2 != -1) {
                Messenger.sendMessage((CommandSender)player2, Helper.format(ConfigurationManager.getConfigNode("mbg.bet.confirm", String.class), "{cost}:" + n2));
                Messenger.sendMessage((CommandSender)player2, ConfigurationManager.getConfigNode("mbg.bet.note", String.class));
            }
            Messenger.sendMessage((CommandSender)player2, Helper.format(ConfigurationManager.getConfigNode("mbg.invite.receive", String.class), "{player}:" + Bukkit.getPlayer((UUID)uUID2).getDisplayName(), "{rounds}:" + n, "{game}:" + mBGGame.getDisplayName()));
            TextComponent textComponent = new TextComponent(String.valueOf(ConfigurationManager.getConfigNode("mbg.invite.clickableaccept", String.class)) + " ");
            textComponent.setColor(ChatColor.GREEN);
            textComponent.setBold(Boolean.valueOf(true));
            textComponent.setClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/mbg " + ConfigurationManager.getConfigNode("mbg.command.accept.cmd", String.class)));
            TextComponent textComponent2 = new TextComponent(ConfigurationManager.getConfigNode("mbg.invite.clickabledeny", String.class));
            textComponent2.setColor(ChatColor.RED);
            textComponent2.setBold(Boolean.valueOf(true));
            textComponent2.setClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/mbg " + ConfigurationManager.getConfigNode("mbg.command.cancel.cmd", String.class)));
            player2.spigot().sendMessage(new BaseComponent[]{textComponent, textComponent2});
            new Titles("", ConfigurationManager.getConfigNode("mbg.invite.new", String.class)).send(player2);
            SoundHelper.ENTITY_ARROW_HIT_PLAYER.play(player2, 1.0f, 0.0f);
        }
        requests.add(this);
    }

    public void update() {
        if (!this.players.containsValue((Object)RequestStatus.DECLINED) && !this.players.containsValue((Object)RequestStatus.WAITING)) {
            MBG.initializeGame(this.game.getProgramName(), this.players.keySet().stream().map(uUID -> Bukkit.getPlayer((UUID)uUID)).collect(Collectors.toList()), this.sender, this.betting, this.rounds);
            requests.remove(this);
        }
        if (!this.players.containsValue((Object)RequestStatus.ACCEPTED) && !this.players.containsValue((Object)RequestStatus.WAITING)) {
            this.messageAll(ConfigurationManager.getConfigNode("mbg.invite.canceltime", String.class));
            requests.remove(this);
        }
        if (this.timer.isFinished()) {
            this.messageAll(ConfigurationManager.getConfigNode("mbg.invite.canceltime", String.class));
            requests.remove(this);
        }
    }

    public void setPlayer(UUID uUID, RequestStatus requestStatus, String ... stringArray) {
        if (requestStatus != RequestStatus.WAITING) {
            Player player;
            if (requestStatus == RequestStatus.DECLINED) {
                requests.remove(this);
                cooldown.put(String.valueOf(this.sender.toString()) + ":" + uUID.toString(), System.currentTimeMillis());
            }
            if ((player = Bukkit.getPlayer((UUID)uUID)) != null) {
                this.messageAll(Helper.format(ConfigurationManager.getConfigNode("mbg.invite." + (requestStatus == RequestStatus.ACCEPTED ? "accept" : "deny"), String.class), "{player}:" + player.getDisplayName()));
            } else {
                this.messageAll(Helper.format(ConfigurationManager.getConfigNode("mbg.invite.logout", String.class), "{player}:" + stringArray[0]));
            }
        }
        this.players.put(uUID, requestStatus);
        this.update();
    }

    public void messageAll(String string) {
        for (Map.Entry<UUID, RequestStatus> entry : this.players.entrySet()) {
            if (entry.getValue() == RequestStatus.DECLINED) continue;
            Messenger.sendMessage((CommandSender)Bukkit.getPlayer((UUID)entry.getKey()), string);
        }
    }

    public static enum RequestStatus {
        WAITING,
        ACCEPTED,
        DECLINED;

    }
}

