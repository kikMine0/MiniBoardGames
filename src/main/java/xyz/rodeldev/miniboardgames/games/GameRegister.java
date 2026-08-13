/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.Bukkit
 *  org.bukkit.OfflinePlayer
 *  org.bukkit.command.CommandSender
 *  org.bukkit.entity.Player
 *  org.bukkit.event.Event
 *  org.bukkit.event.inventory.InventoryCloseEvent
 */
package xyz.rodeldev.miniboardgames.games;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.lang.reflect.Constructor;
import java.net.MalformedURLException;
import java.net.URL;
import java.net.URLClassLoader;
import java.util.Collections;
import java.util.ConcurrentModificationException;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.UUID;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.inventory.InventoryCloseEvent;
import xyz.rodeldev.miniboardgames.MBG;
import xyz.rodeldev.miniboardgames.configuration.ConfigurationManager;
import xyz.rodeldev.miniboardgames.games.InventoryGame;
import xyz.rodeldev.miniboardgames.utils.Helper;
import xyz.rodeldev.miniboardgames.utils.Messenger;

public class GameRegister {
    private File games_folder;
    private HashMap<String, InventoryGame> games = new HashMap();

    public void loadGames() {
        this.games_folder = MBG.getInstance().games_folder;
        if (!this.games_folder.exists()) {
            this.games_folder.mkdirs();
        }
        for (File file : this.games_folder.listFiles()) {
            if (!file.getName().endsWith(".jar")) continue;
            try {
                URL uRL = new URL("file:" + file.getPath());
                URLClassLoader uRLClassLoader = new URLClassLoader(new URL[]{uRL}, this.getClass().getClassLoader());
                FileInputStream fileInputStream = new FileInputStream(file);
                ZipInputStream zipInputStream = new ZipInputStream(fileInputStream);
                ZipEntry zipEntry = zipInputStream.getNextEntry();
                while (zipEntry != null) {
                    if (!zipEntry.isDirectory() && zipEntry.getName().endsWith(".class")) {
                        String string = zipEntry.getName().substring(0, zipEntry.getName().length() - 6);
                        Class<?> clazz = uRLClassLoader.loadClass(string.replace("/", "."));
                        this.registerGame(GameRegister.loadGame(clazz));
                    }
                    zipEntry = zipInputStream.getNextEntry();
                }
            }
            catch (MalformedURLException malformedURLException) {
                Bukkit.getLogger().warning("Error loading game \"" + file + '\"' + " invalid url " + '\"' + "file:" + file.getPath() + '\"');
            }
            catch (IOException iOException) {
                Bukkit.getLogger().warning("Error loading game \"" + file + '\"' + " please try again!");
            }
            catch (ClassNotFoundException classNotFoundException) {
                Bukkit.getLogger().warning("Error loading game \"" + file + '\"' + " can't found class: " + classNotFoundException.getMessage());
            }
            catch (SecurityException securityException) {
                Bukkit.getLogger().warning("Error loading game \"" + file + '\"' + " can't load it: " + securityException.getMessage());
            }
        }
        for (InventoryGame inventoryGame : MBG.getInstance().defaultGames) {
            this.registerGame(inventoryGame);
        }
    }

    public static InventoryGame loadGame(Class<?> clazz) {
        try {
            if (clazz.getSuperclass().equals(InventoryGame.class)) {
                @SuppressWarnings("unchecked")
                Class<InventoryGame> clazz2 = (Class<InventoryGame>) clazz;
                Constructor<InventoryGame> constructor = clazz2.getConstructor(new Class[0]);
                return constructor.newInstance(new Object[0]);
            }
        }
        catch (Exception exception) {
            exception.printStackTrace();
        }
        return null;
    }

    public void fetchGames() {
        MBG.getInstance().getConfigurationManager().loadGameConfiguration();
        Iterator<InventoryGame> iterator = this.games.values().iterator();
        while (iterator.hasNext()) {
            InventoryGame inventoryGame = iterator.next();
            try {
                if (inventoryGame.getConfigNode("enabled", Boolean.class) == null || inventoryGame.getConfigNode("enabled", Boolean.class).booleanValue()) continue;
                iterator.remove();
            }
            catch (Exception exception) {
                exception.printStackTrace();
            }
        }
    }

    public void reloadGames() {
        this.closeAllGames();
        this.games.clear();
        this.loadGames();
    }

    public void closeAllGames() {
        block3: {
            Iterator<InventoryGame> iterator = MBG.getInstance().games.iterator();
            try {
                while (iterator.hasNext()) {
                    InventoryGame inventoryGame = iterator.next();
                    Bukkit.getPluginManager().callEvent((Event)new InventoryCloseEvent(Bukkit.getPlayer((UUID)inventoryGame.players.entrySet().iterator().next().getKey()).getOpenInventory()));
                }
            }
            catch (Exception exception) {
                if (exception instanceof ConcurrentModificationException) break block3;
                exception.printStackTrace();
            }
        }
    }

    public void registerGame(InventoryGame inventoryGame) {
        if (inventoryGame != null) {
            this.games.put(inventoryGame.getName(), inventoryGame);
        }
    }

    public void disableGame(String string) {
        this.games.remove(string);
    }

    public InventoryGame initializeGame(String string, List<Player> list, UUID uUID, int n, int n2) {
        Collections.shuffle(list);
        InventoryGame inventoryGame = (InventoryGame)Helper.getGameFromProgramName(string);
        if (inventoryGame != null) {
            try {
                Constructor<?> constructor = inventoryGame.getClass().getConstructor(new Class[0]);
                InventoryGame inventoryGame2 = (InventoryGame)constructor.newInstance(new Object[0]);
                inventoryGame2.rounds = n2;
                inventoryGame2.betting = n;
                inventoryGame2.owner = uUID;
                if (n != -1 && ConfigurationManager.getConfigNode("mbg.bet.removeMoneyBeforeWin", Boolean.class).booleanValue()) {
                    for (Player player : list) {
                        if (!MBG.econ.has((OfflinePlayer)player, (double)n)) {
                            Messenger.sendMessage((CommandSender)player, ConfigurationManager.getConfigNode("mbg.bet.nomoneyuser", String.class));
                            return inventoryGame2;
                        }
                        MBG.econ.withdrawPlayer((OfflinePlayer)player, (double)n);
                    }
                }
                inventoryGame2.initializeGC(list);
                inventoryGame2.onGameStart();
                MBG.getInstance().games.add(inventoryGame2);
                return inventoryGame2;
            }
            catch (Exception exception) {
                exception.printStackTrace();
            }
        }
        return null;
    }

    public String getLoadedGamesString() {
        return MBG.getInstance().getAllGames().size() == 1 ? "1 games loaded!" : MBG.getInstance().getAllGames().size() + " games loaded!";
    }

    public HashMap<String, InventoryGame> getGames() {
        return this.games;
    }
}

