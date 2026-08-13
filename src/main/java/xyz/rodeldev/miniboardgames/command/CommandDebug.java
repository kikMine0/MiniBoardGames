/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.Bukkit
 *  org.bukkit.ChatColor
 *  org.bukkit.Material
 *  org.bukkit.World
 *  org.bukkit.entity.Player
 *  org.bukkit.inventory.Inventory
 *  org.bukkit.inventory.ItemStack
 *  org.bukkit.map.MapRenderer
 *  org.bukkit.map.MapView
 */
package xyz.rodeldev.miniboardgames.command;

import java.util.List;
import java.util.Map;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.map.MapRenderer;
import org.bukkit.map.MapView;
import xyz.rodeldev.miniboardgames.MBG;
import xyz.rodeldev.miniboardgames.command.MBGCommand;
import xyz.rodeldev.miniboardgames.configuration.ConfigurationManager;
import xyz.rodeldev.miniboardgames.games.MBGGame;
import xyz.rodeldev.miniboardgames.games.map.ColorModelDebugMap;
import xyz.rodeldev.miniboardgames.utils.Helper;
import xyz.rodeldev.miniboardgames.utils.MaterialFallback;
import xyz.rodeldev.miniboardgames.utils.Messenger;
import xyz.rodeldev.profiler.GameProfiler;
import xyz.rodeldev.profiler.PerformanceInfo;

public class CommandDebug
extends MBGCommand {
    @Override
    public boolean onCommand(String[] stringArray) {
        if (stringArray.length == 1) {
            if (stringArray[0].equalsIgnoreCase("profile")) {
                Messenger.sendMessage(this.sender, "--- Profiler ---");
                for (Map.Entry<String, PerformanceInfo> entry : GameProfiler.profiles.entrySet()) {
                    Messenger.sendMessage(this.sender, String.format("&6%s &3Max: &6%dms&3 Avg: &6%fms", entry.getKey(), entry.getValue().getMax(), entry.getValue().getAverage()));
                }
                Messenger.sendMessage(this.sender, "--- Profiler ---");
            } else if (stringArray[0].equalsIgnoreCase("banner") && this.sender instanceof Player) {
                Messenger.sendMessage(this.sender, Helper.getDebugBanner(this.player.getInventory().getItemInMainHand()));
            } else if (stringArray[0].equalsIgnoreCase("menu") && this.sender instanceof Player) {
                Inventory inventory = Bukkit.createInventory(null, (int)54, (String)(ChatColor.LIGHT_PURPLE + "Debug Inventory"));
                for (int i = 0; i < inventory.getSize(); ++i) {
                    inventory.setItem(i, Helper.createItem(Material.STONE, 0, i, "&6" + i));
                }
                this.player.openInventory(inventory);
            } else if (stringArray[0].equalsIgnoreCase("cfgupdates")) {
                Messenger.sendMessage(this.sender, "Showing " + MBG.cfgupdates.size() + " Configuration Updates:");
                Messenger.sendMessage(this.sender, Helper.arrayStringer(MBG.cfgupdates));
            } else if (stringArray[0].equalsIgnoreCase("cfgunused")) {
                Messenger.sendMessage(this.sender, "Showing " + MBG.cfgunused.size() + " Configuration Unused Nodes:");
                Messenger.sendMessage(this.sender, Helper.arrayStringer(MBG.cfgunused));
            } else if (stringArray[0].equalsIgnoreCase("checkcomp")) {
                for (MaterialFallback materialFallback : MaterialFallback.values()) {
                    if (materialFallback.material() != null) continue;
                    Messenger.sendMessage(this.sender, "Can't find fallback for " + materialFallback.name());
                }
            } else if (stringArray[0].equalsIgnoreCase("colormodel")) {
                if (!(this.sender instanceof Player)) {
                    Messenger.sendMessage(this.sender, "&cYou must be player to uses this!");
                    return true;
                }
                MapView mapView = Bukkit.createMap((World)this.player.getWorld());
                for (MapRenderer mapRenderer : mapView.getRenderers()) {
                    mapView.removeRenderer(mapRenderer);
                }
                mapView.addRenderer((MapRenderer)new ColorModelDebugMap());
                ItemStack mapItem = new ItemStack(Material.FILLED_MAP, 1);
                org.bukkit.inventory.meta.MapMeta mapMeta = (org.bukkit.inventory.meta.MapMeta) mapItem.getItemMeta();
                mapMeta.setMapView(mapView);
                mapItem.setItemMeta(mapMeta);
                this.player.getInventory().setItemInMainHand(mapItem);
            } else {
                this.help();
            }
        } else if (stringArray.length == 2 && stringArray[0].equalsIgnoreCase("icon")) {
            if (!(this.sender instanceof Player)) {
                Messenger.sendMessage(this.sender, "&cYou must be player to use this!");
                return true;
            }
            if (Helper.findGameFromDisplay(stringArray[1]) != null) {
                ConfigurationManager.setGameNode(Helper.findGameFromDisplay(stringArray[1]).getProgramName(), "selectIcon", this.player.getInventory().getItemInMainHand());
                Messenger.sendMessage(this.sender, "&aYou change " + stringArray[1] + " icon!");
                Messenger.sendMessage(this.sender, "&6Changes has been aplied you don't need reload!");
            } else {
                Messenger.sendMessage(this.sender, "&cCan't find that game!");
            }
        } else if (stringArray.length == 2 && stringArray[0].equalsIgnoreCase("stats")) {
            MBGGame mBGGame = Helper.findGameFromDisplay(stringArray[1]);
            Messenger.sendMessage(this.sender, "Type: mbg-" + mBGGame.getShortName() + "-(number)");
            List<String> list = MBG.gamesNodes.get(mBGGame.getShortName());
            MBG.getInstance().getLogger().info(String.valueOf(list.size()));
            for (int i = 0; i < list.size(); ++i) {
                Messenger.sendMessage(this.sender, i + ": " + list.get(i));
            }
        } else {
            this.help();
        }
        return true;
    }

    @Override
    public void help() {
        String[] stringArray;
        for (String string : stringArray = new String[]{"banner (Get banner code [DEV])", "menu (Show menu numbers [DEV])", "colormodel (Get a map and see all colors and their ids [DEV])", "cfgupdates (Check configuration updates [ADMIN])", "icon (Set game icon [ADMIN])"}) {
            Messenger.sendMessage(this.sender, "&c/mbg debug " + string.replace("[", "[Best use for ").replace("(", "&6("));
        }
    }

    @Override
    public String getPermission() {
        return "debug";
    }

    @Override
    public String getConfigNode() {
        return "debug";
    }

    @Override
    public boolean isPlayersOnly() {
        return false;
    }
}

