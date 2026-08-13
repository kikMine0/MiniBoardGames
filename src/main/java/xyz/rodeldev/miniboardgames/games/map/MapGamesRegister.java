/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.Bukkit
 *  org.bukkit.ChatColor
 *  org.bukkit.Material
 *  org.bukkit.World
 *  org.bukkit.command.CommandSender
 *  org.bukkit.entity.Player
 *  org.bukkit.inventory.ItemStack
 *  org.bukkit.inventory.meta.ItemMeta
 *  org.bukkit.map.MapRenderer
 *  org.bukkit.map.MapView
 */
package xyz.rodeldev.miniboardgames.games.map;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.lang.reflect.Constructor;
import java.net.MalformedURLException;
import java.net.URL;
import java.net.URLClassLoader;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.map.MapRenderer;
import org.bukkit.map.MapView;
import xyz.rodeldev.miniboardgames.MBG;
import xyz.rodeldev.miniboardgames.configuration.ConfigurationManager;
import xyz.rodeldev.miniboardgames.games.map.AssetsControl;
import xyz.rodeldev.miniboardgames.games.map.MapGame;
import xyz.rodeldev.miniboardgames.utils.CompatiblityUtils;
import xyz.rodeldev.miniboardgames.utils.Helper;
import xyz.rodeldev.miniboardgames.utils.MaterialFallback;
import xyz.rodeldev.miniboardgames.utils.Messenger;

public class MapGamesRegister {
    private File games_folder;
    private HashMap<String, MapGame> games = new HashMap();

    public void loadGames() {
        this.games_folder = MBG.getInstance().games_folder;
        if (!this.games_folder.exists()) {
            this.games_folder.mkdirs();
        }
        for (File file : this.games_folder.listFiles()) {
            if (!file.getName().endsWith(".jar")) continue;
            try {
                URL malformedURLException = new URL("file:" + file.getPath());
                URLClassLoader uRLClassLoader = new URLClassLoader(new URL[]{malformedURLException}, this.getClass().getClassLoader());
                FileInputStream fileInputStream = new FileInputStream(file);
                ZipInputStream zipInputStream = new ZipInputStream(fileInputStream);
                ZipEntry zipEntry = zipInputStream.getNextEntry();
                while (zipEntry != null) {
                    if (!zipEntry.isDirectory() && zipEntry.getName().endsWith(".class")) {
                        String string = zipEntry.getName().substring(0, zipEntry.getName().length() - 6);
                        Class<?> clazz = uRLClassLoader.loadClass(string.replace("/", "."));
                        this.registerGame(MapGamesRegister.loadGame(clazz));
                    }
                    zipEntry = zipInputStream.getNextEntry();
                }
            }
            catch (MalformedURLException iOException) {
                Bukkit.getLogger().warning("Error loading game \"" + file + '\"' + " invalid url " + '\"' + "file:" + file.getPath() + '\"');
            }
            catch (IOException classNotFoundException) {
                Bukkit.getLogger().warning("Error loading game \"" + file + '\"' + " please try again!");
            }
            catch (ClassNotFoundException securityException) {
                Bukkit.getLogger().warning("Error loading game \"" + file + '\"' + " can't found class: " + securityException.getMessage());
            }
            catch (SecurityException securityException) {
                Bukkit.getLogger().warning("Error loading game \"" + file + '\"' + " can't load it: " + securityException.getMessage());
            }
        }
        this.msg("&eLoading map game assets...");
        long l = System.currentTimeMillis();
        int n = 0;
        for (MapGame mapGame : MBG.getInstance().defaultMapGames) {
            this.registerGame(mapGame);
        }
        for (Map.Entry<String, AssetsControl> entry : MapGame.assets.entrySet()) {
            this.msg("&eLoaded " + entry.getValue().getAssets().size() + " assets from " + entry.getKey());
            n += entry.getValue().getAssets().size();
        }
        this.msg("&e" + n + " map assets loaded in " + (System.currentTimeMillis() - l) + "ms!");
    }

    private void msg(String string) {
        Bukkit.getConsoleSender().sendMessage(ChatColor.translateAlternateColorCodes((char)'&', (String)string));
    }

    public static MapGame loadGame(Class<?> clazz) {
        try {
            if (clazz.getSuperclass().equals(MapGame.class)) {
                @SuppressWarnings("unchecked")
                Class<MapGame> clazz2 = (Class<MapGame>) clazz;
                Constructor<MapGame> constructor = clazz2.getConstructor(new Class[0]);
                return constructor.newInstance(new Object[0]);
            }
        }
        catch (Exception exception) {
            exception.printStackTrace();
        }
        return null;
    }

    public void registerGame(MapGame mapGame) {
        if (mapGame != null) {
            this.games.put(mapGame.getName(), mapGame);
            mapGame.onAssetRegister();
        }
    }

    public void fetchGames() {
        MBG.getInstance().getConfigurationManager().loadGameConfiguration();
        Iterator<MapGame> iterator = this.games.values().iterator();
        while (iterator.hasNext()) {
            MapGame mapGame = iterator.next();
            try {
                if (mapGame.getConfigNode("enabled", Boolean.class) == null || mapGame.getConfigNode("enabled", Boolean.class).booleanValue()) continue;
                iterator.remove();
            }
            catch (Exception exception) {
                exception.printStackTrace();
            }
        }
    }

    public HashMap<String, MapGame> getGames() {
        return this.games;
    }

    public void reloadGames() {
        this.games.clear();
        this.loadGames();
    }

    private MapGame createInstance(MapGame mapGame) {
        if (mapGame != null) {
            try {
                Constructor<?> constructor = mapGame.getClass().getConstructor(new Class[0]);
                return (MapGame)constructor.newInstance(new Object[0]);
            }
            catch (Exception exception) {
                exception.printStackTrace();
            }
        }
        return null;
    }

    public MapGame initializeGame(String string, List<Player> list) {
        ItemStack object;
        int n;
        if (list.size() != 1) {
            throw new UnsupportedOperationException("Sorry but now MapGames don't support more than 1 player");
        }
        Player player = list.get(0);
        int n2 = ConfigurationManager.getConfigNode("mbg.map.hotbarslot", Integer.class);
        if (n2 != -1) {
            player.getInventory().setHeldItemSlot(Helper.clamp(n2 - 1, 1, 9));
        }
        for (n = 0; n < 9; ++n) {
            object = player.getInventory().getItem(n);
            if (object != null && !object.getType().equals((Object)Material.AIR)) continue;
            player.getInventory().setHeldItemSlot(n);
            break;
        }
        if (player.getInventory().getItemInMainHand() != null && player.getInventory().getItemInMainHand().getType() != Material.AIR) {
            for (n = 0; n < player.getInventory().getSize(); ++n) {
                object = player.getInventory().getItem(n);
                if (object != null && object.getType() != Material.AIR) continue;
                player.getInventory().setItem(n, player.getInventory().getItemInMainHand());
                player.getInventory().setItemInMainHand(null);
                break;
            }
        }
        if (player.getInventory().getItemInMainHand() == null || player.getInventory().getItemInMainHand().getType() == Material.AIR) {
            try {
                MapView mapView = Bukkit.createMap((World)player.getWorld());
                for (MapRenderer mapRenderer3 : mapView.getRenderers()) {
                    mapView.removeRenderer(mapRenderer3);
                }
                MapGame mapGameInstance = this.createInstance((MapGame)Helper.getGameFromProgramName(string));
                mapGameInstance.player = list.get(0);
                MBG.getInstance().mapGames.add(mapGameInstance);
                mapView.addRenderer((MapRenderer)mapGameInstance);
                ItemStack mapItem = new ItemStack(MaterialFallback.FILLED_MAP.material(), 1);
                CompatiblityUtils.setMapId(mapItem, mapView.getId());
                ItemMeta itemMeta = mapItem.getItemMeta();
                itemMeta.setLore(Arrays.asList(ConfigurationManager.getConfigNode("mbg.map.game", String.class)));
                mapItem.setItemMeta(itemMeta);
                player.getInventory().setItemInMainHand(mapItem);
                return mapGameInstance;
            }
            catch (Exception exception) {
                exception.printStackTrace();
            }
        } else {
            Messenger.sendMessage((CommandSender)player, ConfigurationManager.getConfigNode("mbg.map.empty", String.class));
        }
        return null;
    }
}

