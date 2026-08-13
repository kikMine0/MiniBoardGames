/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.Bukkit
 *  org.bukkit.Material
 *  org.bukkit.command.CommandSender
 *  org.bukkit.entity.Player
 *  org.bukkit.event.inventory.InventoryClickEvent
 *  org.bukkit.inventory.ItemStack
 *  org.bukkit.inventory.meta.SkullMeta
 */
package xyz.rodeldev.miniboardgames.menus;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.SkullMeta;
import xyz.rodeldev.miniboardgames.MBG;
import xyz.rodeldev.miniboardgames.configuration.ConfigurationManager;
import xyz.rodeldev.miniboardgames.games.MBGGame;
import xyz.rodeldev.miniboardgames.manager.GameManager;
import xyz.rodeldev.miniboardgames.menulib.InventoryMenu;
import xyz.rodeldev.miniboardgames.menus.BetMenu;
import xyz.rodeldev.miniboardgames.menus.GameRequest;
import xyz.rodeldev.miniboardgames.menus.MenuGame;
import xyz.rodeldev.miniboardgames.utils.Helper;
import xyz.rodeldev.miniboardgames.utils.MaterialFallback;
import xyz.rodeldev.miniboardgames.utils.Messenger;
import xyz.rodeldev.miniboardgames.utils.SoundHelper;

public class MenuPlayers
extends InventoryMenu {
    public MBGGame game;
    List<UUID> playersToInvite = new ArrayList<UUID>();
    public int rounds = 1;
    public int betting = -1;

    public MenuPlayers(MBGGame mBGGame) {
        this.game = mBGGame;
    }

    @Override
    public void onSelectItem(InventoryClickEvent inventoryClickEvent) {
        ItemStack itemStack = inventoryClickEvent.getCurrentItem();
        if (inventoryClickEvent.getSlot() == 52) {
            SoundHelper.UI_BUTTON_CLICK.play(this.ownerPlayer, 1.0f, 1.0f);
            this.setupItems();
        } else if (inventoryClickEvent.getSlot() == 49 && ConfigurationManager.getConfigNode("mbg.bet.enabled", Boolean.class).booleanValue() && MBG.econ != null) {
            BetMenu betMenu = new BetMenu(this.betting);
            betMenu.game = this.game;
            betMenu.rounds = this.rounds;
            betMenu.playersToInvite = this.playersToInvite;
            betMenu.reference = this;
            betMenu.initialize(this.ownerPlayer);
        } else if (inventoryClickEvent.getSlot() == 46) {
            ArrayList<UUID> arrayList = new ArrayList<UUID>();
            arrayList.add(this.owner);
            int n = 0;
            while (n < this.playersToInvite.size()) {
                UUID uUID = this.playersToInvite.get(n);
                Player player2 = Bukkit.getPlayer((UUID)uUID);
                if (player2 == null) {
                    Messenger.sendMessage((CommandSender)this.ownerPlayer, Helper.format(ConfigurationManager.getConfigNode("mbg.invite.offline", String.class), "{player}: "));
                    SoundHelper.ENTITY_VILLAGER_NO.play(this.ownerPlayer, 1.0f, 1.0f);
                    this.playersToInvite.remove(uUID);
                    this.setupItems();
                } else if (MenuGame.hasRequest(uUID) != null || GameManager.checkPlayerInGame(uUID) != null) {
                    Messenger.sendMessage((CommandSender)this.ownerPlayer, Helper.format(ConfigurationManager.getConfigNode("mbg.invite.ingame", String.class), "{player}:" + player2.getDisplayName()));
                    SoundHelper.ENTITY_VILLAGER_NO.play(this.ownerPlayer, 1.0f, 1.0f);
                    this.playersToInvite.remove(uUID);
                    this.setupItems();
                } else {
                    SoundHelper.ENTITY_VILLAGER_YES.play(this.ownerPlayer, 1.0f, 1.0f);
                    arrayList.add(uUID);
                }
                ++n;
            }
            if (arrayList.size() < this.game.getMinPlayers()) {
                Messenger.sendMessage((CommandSender)this.ownerPlayer, Helper.format(ConfigurationManager.getConfigNode("mbg.invite.moreplayers", String.class), "{players}:" + this.game.getMinPlayers(), "{invite}:" + (this.game.getMinPlayers() - arrayList.size())));
            } else if (arrayList.size() > this.game.getMaxPlayers()) {
                Messenger.sendMessage((CommandSender)this.ownerPlayer, Helper.format(ConfigurationManager.getConfigNode("mbg.invite.lessplayers", String.class), "{players}:" + this.game.getMaxPlayers(), "{invite}:" + (arrayList.size() - this.game.getMaxPlayers())));
            } else {
                this.close();
                new GameRequest(this.owner, this.game, arrayList, this.rounds, this.betting);
            }
        } else if (itemStack.getType() == MaterialFallback.PLAYER_HEAD.material()) {
            String string = ((SkullMeta)itemStack.getItemMeta()).getOwner();
            List list = Bukkit.getOnlinePlayers().stream().filter(player -> player.getName().equals(string)).collect(Collectors.toList());
            if (list.isEmpty()) {
                SoundHelper.ENTITY_VILLAGER_NO.play(this.ownerPlayer, 1.0f, 1.0f);
                Messenger.sendMessage((CommandSender)this.ownerPlayer, ConfigurationManager.getConfigNode("mbg.invite.offline", String.class));
                this.setupItems();
            } else if (GameRequest.hasCooldown(this.ownerPlayer.getUniqueId(), ((Player)list.get(0)).getUniqueId())) {
                Messenger.sendMessage((CommandSender)this.ownerPlayer, Helper.format(ConfigurationManager.getConfigNode("mbg.invite.cooldown", String.class), "{player}:" + ((Player)list.get(0)).getDisplayName()));
                SoundHelper.ENTITY_VILLAGER_NO.play(this.ownerPlayer, 1.0f, 1.0f);
                this.setupItems();
            } else {
                this.playersToInvite.add(((Player)list.get(0)).getUniqueId());
                this.setupItems();
                SoundHelper.ENTITY_VILLAGER_YES.play(this.ownerPlayer, 1.0f, 1.0f);
            }
        }
    }

    @Override
    public String getTitle() {
        return ConfigurationManager.getConfigNode("mbg.invite.selectfriends", String.class);
    }

    @Override
    public void initialize(Player player) {
        super.initialize(player);
    }

    @Override
    public void setupItems() {
        ItemStack itemStack;
        String[] stringArray;
        int n = 0;
        while (n < this.playersToInvite.size()) {
            UUID uUID = this.playersToInvite.get(n);
            if (Bukkit.getPlayer(uUID) == null) {
                this.playersToInvite.remove(n);
            }
            ++n;
        }
        this.items = Bukkit.getOnlinePlayers().stream().filter(player -> !this.playersToInvite.contains(player.getUniqueId()) && !player.getUniqueId().equals(this.ownerPlayer.getUniqueId()) && GameManager.checkPlayerInGame(player.getUniqueId()) == null && this.ownerPlayer.canSee(player) && (ConfigurationManager.getConfigNode("mbg.allplayersneedpermission", Boolean.class) == false || player.hasPermission("mbg.game." + this.game.getProgramName()))).sorted(new Comparator<Player>(){

            @Override
            public int compare(Player player, Player player2) {
                return player.getName().compareTo(player2.getName());
            }
        }).map(player -> Helper.headizer(player.getUniqueId(), MaterialFallback.PLAYER_HEAD.createItem(0, 1, player.getDisplayName()))).collect(Collectors.toList());
        super.setupItems();
        ItemStack itemStack2 = Helper.createItem(Material.IRON_BLOCK, 0, 1, ConfigurationManager.getConfigNode("mbg.invite.sendrequest", String.class));
        stringArray = this.playersToInvite.stream().map(uUID -> Bukkit.getPlayer((UUID)uUID).getDisplayName()).collect(Collectors.toList()).toArray(new String[0]);
        if (stringArray.length == 0) {
            Helper.addItemLore(itemStack2, ConfigurationManager.getConfigNode(this.game.getMinPlayers() == 1 ? "mbg.invite.playsingle" : "mbg.invite.noplayers", String.class));
        } else {
            Helper.addItemLore(itemStack2, stringArray);
        }
        this.inventory.setItem(46, itemStack2);
        if (!this.game.isSingle() && MBG.econ != null && ConfigurationManager.getConfigNode("mbg.bet.enabled", Boolean.class).booleanValue()) {
            itemStack = Helper.createItem(Material.GOLD_NUGGET, 0, 1, ConfigurationManager.getConfigNode("mbg.bet.menu", String.class));
            this.inventory.setItem(49, itemStack);
        }
        itemStack = Helper.createItem(Material.MAGMA_CREAM, 0, 1, ConfigurationManager.getConfigNode("mbg.invite.refresh", String.class));
        this.inventory.setItem(52, itemStack);
    }
}

