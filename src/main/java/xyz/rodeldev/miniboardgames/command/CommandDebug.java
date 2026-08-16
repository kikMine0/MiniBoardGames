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
                Messenger.sendMessage(this.sender, ConfigurationManager.getMessageNode("debug.profiler.header", String.class));
                for (Map.Entry<String, PerformanceInfo> entry : GameProfiler.profiles.entrySet()) {
                    Messenger.sendMessage(this.sender, Helper.format(ConfigurationManager.getMessageNode("debug.profiler.line", String.class), "{name}:" + entry.getKey(), "{max}:" + entry.getValue().getMax(), "{avg}:" + entry.getValue().getAverage()));
                }
                Messenger.sendMessage(this.sender, ConfigurationManager.getMessageNode("debug.profiler.header", String.class));
            } else if (stringArray[0].equalsIgnoreCase("banner") && this.sender instanceof Player) {
                Messenger.sendMessage(this.sender, Helper.getDebugBanner(this.player.getInventory().getItemInMainHand()));
            } else if (stringArray[0].equalsIgnoreCase("menu") && this.sender instanceof Player) {
                Inventory inventory = Bukkit.createInventory(null, (int)54, (String)ChatColor.translateAlternateColorCodes((char)'&', (String)ConfigurationManager.getMessageNode("debug.menu.title", String.class)));
                for (int i = 0; i < inventory.getSize(); ++i) {
                    inventory.setItem(i, Helper.createItem(Material.STONE, 0, i, "&6" + i));
                }
                this.player.openInventory(inventory);
            } else if (stringArray[0].equalsIgnoreCase("cfgupdates")) {
                Messenger.sendMessage(this.sender, Helper.format(ConfigurationManager.getMessageNode("debug.cfgupdates.header", String.class), "{count}:" + MBG.cfgupdates.size()));
                Messenger.sendMessage(this.sender, Helper.arrayStringer(MBG.cfgupdates));
            } else if (stringArray[0].equalsIgnoreCase("cfgunused")) {
                Messenger.sendMessage(this.sender, Helper.format(ConfigurationManager.getMessageNode("debug.cfgunused.header", String.class), "{count}:" + MBG.cfgunused.size()));
                Messenger.sendMessage(this.sender, Helper.arrayStringer(MBG.cfgunused));
            } else if (stringArray[0].equalsIgnoreCase("checkcomp")) {
                for (MaterialFallback materialFallback : MaterialFallback.values()) {
                    if (materialFallback.material() != null) continue;
                    Messenger.sendMessage(this.sender, Helper.format(ConfigurationManager.getMessageNode("debug.fallback.notfound", String.class), "{name}:" + materialFallback.name()));
                }
            } else if (stringArray[0].equalsIgnoreCase("colormodel")) {
                if (!(this.sender instanceof Player)) {
                    Messenger.sendMessage(this.sender, ConfigurationManager.getMessageNode("debug.playeronly", String.class));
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
                Messenger.sendMessage(this.sender, ConfigurationManager.getMessageNode("debug.playeronly", String.class));
                return true;
            }
            if (Helper.findGameFromDisplay(stringArray[1]) != null) {
                ConfigurationManager.setGameNode(Helper.findGameFromDisplay(stringArray[1]).getProgramName(), "selectIcon", this.player.getInventory().getItemInMainHand());
                Messenger.sendMessage(this.sender, Helper.format(ConfigurationManager.getMessageNode("debug.icon.changed", String.class), "{game}:" + stringArray[1]));
                Messenger.sendMessage(this.sender, ConfigurationManager.getMessageNode("debug.icon.noreload", String.class));
            } else {
                Messenger.sendMessage(this.sender, ConfigurationManager.getMessageNode("debug.game.notfound", String.class));
            }
        } else if (stringArray.length == 2 && stringArray[0].equalsIgnoreCase("stats")) {
            MBGGame mBGGame = Helper.findGameFromDisplay(stringArray[1]);
            Messenger.sendMessage(this.sender, Helper.format(ConfigurationManager.getMessageNode("debug.stats.type", String.class), "{game}:" + mBGGame.getShortName()));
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
        for (String string : stringArray = new String[]{
                ConfigurationManager.getMessageNode("debug.help.banner", String.class),
                ConfigurationManager.getMessageNode("debug.help.menu", String.class),
                ConfigurationManager.getMessageNode("debug.help.colormodel", String.class),
                ConfigurationManager.getMessageNode("debug.help.cfgupdates", String.class),
                ConfigurationManager.getMessageNode("debug.help.icon", String.class)}) {
            Messenger.sendMessage(this.sender, ConfigurationManager.getMessageNode("debug.help.prefix", String.class) + string.replace("[", "[Best use for ").replace("(", "&6("));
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

