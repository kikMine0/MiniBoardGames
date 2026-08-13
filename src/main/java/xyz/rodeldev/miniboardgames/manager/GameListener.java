/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.Bukkit
 *  org.bukkit.command.CommandSender
 *  org.bukkit.entity.Player
 *  org.bukkit.event.EventHandler
 *  org.bukkit.event.EventPriority
 *  org.bukkit.event.Listener
 *  org.bukkit.event.inventory.InventoryClickEvent
 *  org.bukkit.event.inventory.InventoryCloseEvent
 *  org.bukkit.event.player.AsyncPlayerChatEvent
 *  org.bukkit.event.player.PlayerChatEvent
 *  org.bukkit.event.player.PlayerCommandPreprocessEvent
 *  org.bukkit.event.player.PlayerDropItemEvent
 *  org.bukkit.event.player.PlayerInteractEvent
 *  org.bukkit.event.player.PlayerMoveEvent
 *  org.bukkit.event.player.PlayerQuitEvent
 *  org.bukkit.inventory.ItemStack
 */
package xyz.rodeldev.miniboardgames.manager;

import java.util.ArrayList;
import java.util.Date;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.player.AsyncPlayerChatEvent;
// PlayerChatEvent removed - using AsyncPlayerChatEvent instead
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.ItemStack;
import xyz.rodeldev.miniboardgames.MBG;
import xyz.rodeldev.miniboardgames.configuration.ConfigurationManager;
import xyz.rodeldev.miniboardgames.games.InventoryGame;
import xyz.rodeldev.miniboardgames.games.MBGGame;
import xyz.rodeldev.miniboardgames.games.map.MapGame;
import xyz.rodeldev.miniboardgames.games.map.MapGameManager;
import xyz.rodeldev.miniboardgames.manager.GameManager;
import xyz.rodeldev.miniboardgames.menus.GameRequest;
import xyz.rodeldev.miniboardgames.menus.MenuGame;
import xyz.rodeldev.miniboardgames.utils.Helper;
import xyz.rodeldev.miniboardgames.utils.MaterialFallback;
import xyz.rodeldev.miniboardgames.utils.Messenger;
import xyz.rodeldev.profiler.GameProfiler;

public class GameListener
implements Listener {
    @EventHandler(priority=EventPriority.MONITOR)
    public void onCommandPrepross(PlayerCommandPreprocessEvent playerCommandPreprocessEvent) {
        String[] stringArray = playerCommandPreprocessEvent.getMessage().split(" ");
        int n = stringArray.length;
        int n2 = 0;
        while (n2 < n) {
            String string = stringArray[n2];
            Player player = Bukkit.getPlayer((String)string);
            if (player != null && GameManager.checkPlayerInGame(player.getUniqueId()) != null && ConfigurationManager.getConfigNode("mbg.talkingameenabled", Boolean.class).booleanValue()) {
                Messenger.sendMessage((CommandSender)playerCommandPreprocessEvent.getPlayer(), Helper.format(ConfigurationManager.getConfigNode("mbg.talkingame", String.class), "{player}:" + player.getDisplayName()));
                return;
            }
            ++n2;
        }
    }

    @EventHandler(priority=EventPriority.MONITOR)
    public void onPlayerChatEvent(AsyncPlayerChatEvent playerChatEvent) {
        String[] stringArray = playerChatEvent.getMessage().split(" ");
        int n = stringArray.length;
        int n2 = 0;
        while (n2 < n) {
            String string = stringArray[n2];
            Player player = Bukkit.getPlayer((String)string);
            if (player != null && GameManager.checkPlayerInGame(player.getUniqueId()) != null && ConfigurationManager.getConfigNode("mbg.talkingameenabled", Boolean.class).booleanValue()) {
                Messenger.sendMessage((CommandSender)playerChatEvent.getPlayer(), Helper.format(ConfigurationManager.getConfigNode("mbg.talkingame", String.class), "{player}:" + player.getDisplayName()));
                return;
            }
            ++n2;
        }
    }

    @EventHandler(priority=EventPriority.LOWEST)
    public void onPlayerDropItemEvent(PlayerDropItemEvent playerDropItemEvent) {
        ItemStack itemStack = playerDropItemEvent.getItemDrop().getItemStack();
        if (itemStack.hasItemMeta() && itemStack.getItemMeta().hasLore() && itemStack.getItemMeta().getLore().size() > 0 && ((String)itemStack.getItemMeta().getLore().get(0)).equals(ConfigurationManager.getConfigNode("mbg.map.game", String.class))) {
            MBGGame mBGGame = GameManager.checkPlayerInGame(playerDropItemEvent.getPlayer().getUniqueId());
            if (mBGGame != null && mBGGame instanceof MapGame) {
                ((MapGame)mBGGame).endGame(false, new Player[0]);
            }
            playerDropItemEvent.getItemDrop().remove();
        }
    }

    @EventHandler
    public void onPlayerMoveEvent(PlayerMoveEvent playerMoveEvent) {
        MapGame mapGame;
        ItemStack itemStack = playerMoveEvent.getPlayer().getInventory().getItemInMainHand();
        if (itemStack != null && MaterialFallback.FILLED_MAP.compare(itemStack) && (mapGame = MapGameManager.findPlayer(playerMoveEvent.getPlayer().getUniqueId())) != null) {
            mapGame.onPlayerMoveEvent(playerMoveEvent);
        }
    }

    @EventHandler
    public void onChatEvent(AsyncPlayerChatEvent asyncPlayerChatEvent) {
        MapGame mapGame;
        ItemStack itemStack = asyncPlayerChatEvent.getPlayer().getInventory().getItemInMainHand();
        if (itemStack != null && MaterialFallback.FILLED_MAP.compare(itemStack) && (mapGame = MapGameManager.findPlayer(asyncPlayerChatEvent.getPlayer().getUniqueId())) != null) {
            mapGame.onChatEvent(asyncPlayerChatEvent);
        }
    }

    @EventHandler
    public void onPlayerInteractEvent(PlayerInteractEvent playerInteractEvent) {
        MapGame mapGame;
        ItemStack itemStack = playerInteractEvent.getPlayer().getInventory().getItemInMainHand();
        if (itemStack != null && itemStack.getType().toString().contains("MAP") && (mapGame = MapGameManager.findPlayer(playerInteractEvent.getPlayer().getUniqueId())) != null) {
            mapGame.onPlayerInteractEvent(playerInteractEvent);
        }
    }

    @EventHandler
    public void onInventoryClickEvent(InventoryClickEvent inventoryClickEvent) {
        ArrayList<String> arrayList = new ArrayList<String>();
        try {
            InventoryGame inventoryGame;
            MBGGame mBGGame = GameManager.checkPlayerInGame(inventoryClickEvent.getWhoClicked().getUniqueId());
            MBGGame mBGGame2 = GameManager.playerIsSpectating(inventoryClickEvent.getWhoClicked().getUniqueId());
            if (mBGGame2 != null) {
                inventoryClickEvent.setCancelled(true);
                return;
            }
            if (mBGGame instanceof InventoryGame && (inventoryGame = (InventoryGame)mBGGame) != null && inventoryClickEvent.getSlot() != -999) {
                inventoryClickEvent.setCancelled(true);
                if (inventoryClickEvent.getClickedInventory().equals(inventoryGame.players.get(inventoryClickEvent.getWhoClicked().getUniqueId()))) {
                    arrayList.add(inventoryGame.getName());
                    long l = System.currentTimeMillis();
                    inventoryGame.onPlayerClickOnGUI(inventoryClickEvent);
                    GameProfiler.register_action(inventoryGame.getProgramName(), "click", System.currentTimeMillis() - l);
                }
            }
        }
        catch (Exception exception) {
            MBG.getInstance().getLogger().warning("An error ocurred using a game (on click inventory event), please report it in https://www.spigotmc.org/threads/185674/ (Please send include this info) (More info:)");
            MBG.getInstance().getLogger().warning("Current version: " + MBG.getInstance().getDescription().getVersion());
            MBG.getInstance().getLogger().warning("Date error: " + new Date().toString());
            MBG.getInstance().getLogger().warning("Error creator: " + inventoryClickEvent.getWhoClicked().getName() + " (" + inventoryClickEvent.getWhoClicked().getUniqueId() + ")");
            MBG.getInstance().getLogger().warning("Game: " + GameManager.checkPlayerInGame(inventoryClickEvent.getWhoClicked().getUniqueId()));
            MBG.getInstance().getLogger().warning("Other info: 159927");
            exception.printStackTrace();
            MBG.getInstance().getLogger().warning("---- INFO END ----");
            inventoryClickEvent.setCancelled(true);
        }
        if (ConfigurationManager.getConfigNode("mbg.debugmode", Boolean.class).booleanValue()) {
            MBG.getInstance().getLogger().info(String.valueOf(inventoryClickEvent.getWhoClicked().getName()) + " click in " + inventoryClickEvent.getSlot() + " " + Helper.arrayStringer(arrayList) + " are listen this!");
        }
    }

    @EventHandler
    public void onInventoryCloseEvent(InventoryCloseEvent inventoryCloseEvent) {
        MBGGame mBGGame = GameManager.checkPlayerInGame(inventoryCloseEvent.getPlayer().getUniqueId());
        if (mBGGame instanceof InventoryGame && mBGGame != null) {
            ((InventoryGame)mBGGame).onPlayerCloseGUI(inventoryCloseEvent);
        }
    }

    @EventHandler(priority=EventPriority.LOWEST)
    public void onPlayerQuitEvent(PlayerQuitEvent playerQuitEvent) {
        GameRequest gameRequest;
        MBGGame mBGGame = GameManager.checkPlayerInGame(playerQuitEvent.getPlayer().getUniqueId());
        if (mBGGame != null) {
            if (mBGGame instanceof InventoryGame) {
                ((InventoryGame)mBGGame).onPlayerCloseGUI(new InventoryCloseEvent(playerQuitEvent.getPlayer().getOpenInventory()));
            } else if (mBGGame instanceof MapGame) {
                ((MapGame)mBGGame).deleteHolograms();
            }
        }
        if ((gameRequest = MenuGame.hasRequest(playerQuitEvent.getPlayer().getUniqueId())) != null) {
            gameRequest.setPlayer(playerQuitEvent.getPlayer().getUniqueId(), GameRequest.RequestStatus.DECLINED, playerQuitEvent.getPlayer().getDisplayName());
        }
    }
}

