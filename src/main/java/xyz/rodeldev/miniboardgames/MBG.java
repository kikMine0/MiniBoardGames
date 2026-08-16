/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  me.robin.leaderheads.datacollectors.OnlineDataCollector
 *  me.robin.leaderheads.objects.BoardType
 *  net.milkbowl.vault.economy.Economy
 *  org.bukkit.Bukkit
 *  org.bukkit.command.CommandExecutor
 *  org.bukkit.command.CommandSender
 *  org.bukkit.configuration.file.FileConfiguration
 *  org.bukkit.entity.Player
 *  org.bukkit.event.Listener
 *  org.bukkit.map.MapRenderer
 *  org.bukkit.plugin.Plugin
 *  org.bukkit.plugin.RegisteredServiceProvider
 *  org.bukkit.plugin.java.JavaPlugin
 */
package xyz.rodeldev.miniboardgames;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLConnection;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.UUID;
import java.util.logging.Level;
import java.util.stream.Collectors;
import net.milkbowl.vault.economy.Economy;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;
import org.bukkit.map.MapRenderer;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.RegisteredServiceProvider;
import org.bukkit.plugin.java.JavaPlugin;
import xyz.rodeldev.miniboardgames.Metrics;
import xyz.rodeldev.miniboardgames.api.MBGApi;
import xyz.rodeldev.miniboardgames.ataripack.pong.PongGame;
import xyz.rodeldev.miniboardgames.command.MBGCommands;
import xyz.rodeldev.miniboardgames.configuration.ConfigurationManager;
import xyz.rodeldev.miniboardgames.database.DataBaseManager;
import xyz.rodeldev.miniboardgames.games.GameRegister;
import xyz.rodeldev.miniboardgames.games.InventoryGame;
import xyz.rodeldev.miniboardgames.games.MBGGame;
import xyz.rodeldev.miniboardgames.games.defaultgames.CandyCrush;
import xyz.rodeldev.miniboardgames.games.defaultgames.Checkers;
import xyz.rodeldev.miniboardgames.games.defaultgames.CoinFlip;
import xyz.rodeldev.miniboardgames.games.defaultgames.FabulousFred;
import xyz.rodeldev.miniboardgames.games.defaultgames.G2048.Game2048;
import xyz.rodeldev.miniboardgames.games.defaultgames.MasterMind;
import xyz.rodeldev.miniboardgames.games.defaultgames.Memory;
import xyz.rodeldev.miniboardgames.games.defaultgames.Minesweeper;
import xyz.rodeldev.miniboardgames.games.defaultgames.RockPaperScissors;
import xyz.rodeldev.miniboardgames.games.defaultgames.Solitaire;
import xyz.rodeldev.miniboardgames.games.defaultgames.WhackAMole;
import xyz.rodeldev.miniboardgames.games.defaultgames.ata.ApplesToApples;
import xyz.rodeldev.miniboardgames.games.defaultgames.battleship.BattleshipGame;
import xyz.rodeldev.miniboardgames.games.defaultgames.casino.SlotMachine;
import xyz.rodeldev.miniboardgames.games.defaultgames.casino.blackjack.Blackjack;
import xyz.rodeldev.miniboardgames.games.defaultgames.connect4.Connect4;
import xyz.rodeldev.miniboardgames.games.defaultgames.heartstone.HearthStone;
import xyz.rodeldev.miniboardgames.games.defaultgames.mathgame.MathGame;
import xyz.rodeldev.miniboardgames.games.defaultgames.tictactoe.TicTacToeGame;
import xyz.rodeldev.miniboardgames.games.defaultgames.uno.UNOGame;
import xyz.rodeldev.miniboardgames.games.map.MapGame;
import xyz.rodeldev.miniboardgames.games.map.MapGamesRegister;
import xyz.rodeldev.miniboardgames.games.map.defaultgames.flappybird.FlappyBird;
import xyz.rodeldev.miniboardgames.games.map.defaultgames.higherlower.HigherLower;
import xyz.rodeldev.miniboardgames.games.map.defaultgames.snakegame.SnakeGame;
import xyz.rodeldev.miniboardgames.games.map.defaultgames.sudoku.Sudoku;
import xyz.rodeldev.miniboardgames.games.map.defaultgames.tetris.Tetris;
import xyz.rodeldev.miniboardgames.games.map.defaultgames.thisisxmas.ThisIsXmas;
import xyz.rodeldev.miniboardgames.manager.GameListener;
import xyz.rodeldev.miniboardgames.manager.GameTick;
import xyz.rodeldev.miniboardgames.menulib.InventoryMenuManager;
import xyz.rodeldev.miniboardgames.utils.Helper;
import xyz.rodeldev.miniboardgames.utils.Messenger;

public class MBG
extends JavaPlugin {
    private GameRegister register = new GameRegister();
    private MapGamesRegister mapRegister = new MapGamesRegister();
    private DataBaseManager dataBaseManager;
    private MBGCommands commands;
    private GameTick tick = new GameTick();
    private ConfigurationManager configurationManager = new ConfigurationManager();
    public File games_folder;
    public List<InventoryGame> defaultGames = new ArrayList<InventoryGame>();
    public List<MapGame> defaultMapGames = new ArrayList<MapGame>();
    public List<InventoryGame> games = new ArrayList<InventoryGame>();
    public List<MapGame> mapGames = new ArrayList<MapGame>();
    public static HashMap<String, List<String>> gamesNodes = new HashMap();
    public HashMap<String, String> DBString = new HashMap();
    public static List<String> cfgupdates = new ArrayList<String>();
    public static List<String> cfgunused = new ArrayList<String>();
    public static Economy econ = null;
    private static MBG instance;
    public boolean useDecentHolograms;
    boolean useVault;
    public static int mcRelease;

    public static MBG getInstance() {
        return instance;
    }

    @Deprecated
    public FileConfiguration getConfig() {
        return super.getConfig();
    }

    private boolean setupEconomy() {
        if (this.getServer().getPluginManager().getPlugin("Vault") == null) {
            return false;
        }
        RegisteredServiceProvider registeredServiceProvider = this.getServer().getServicesManager().getRegistration(Economy.class);
        if (registeredServiceProvider == null) {
            return false;
        }
        econ = (Economy)registeredServiceProvider.getProvider();
        return econ != null;
    }

    private void fetchMinecraftVersion() {
        String[] stringArray = Bukkit.getBukkitVersion().split("\\.");
        String string = "";
        for (char c : stringArray[1].toCharArray()) {
            if (!Character.isDigit(c)) break;
            string = string + c;
        }
        mcRelease = Integer.parseInt(string);
        this.getLogger().info("Bukkit version: " + Bukkit.getBukkitVersion() + " (" + mcRelease + ")");
    }

    public void onEnable() {
        instance = this;
        this.useDecentHolograms = Bukkit.getPluginManager().getPlugin("DecentHolograms") != null;
        this.useVault = Bukkit.getPluginManager().getPlugin("Vault") != null;
        if (this.useDecentHolograms) {
            this.getLogger().info("Hooked with DecentHolograms " + Bukkit.getPluginManager().getPlugin("DecentHolograms").getDescription().getVersion() + "!");
        } else {
            this.getLogger().info("Install DecentHolograms to show a message in head when player play!");
        }
        if (!this.setupEconomy()) {
            this.getLogger().warning("Can't connect with vault, please install it for have more features!");
        } else {
            this.getLogger().info("Vault hooked with MiniBoardGames!");
        }
        this.fetchMinecraftVersion();
        this.defaultGames.add(new TicTacToeGame());
        this.defaultGames.add(new RockPaperScissors());
        this.defaultGames.add(new UNOGame());
        this.defaultGames.add(new Connect4());
        this.defaultGames.add(new WhackAMole());
        this.defaultGames.add(new MasterMind());
        this.defaultGames.add(new FabulousFred());
        this.defaultGames.add(new HearthStone());
        this.defaultGames.add(new Checkers());
        this.defaultGames.add(new Minesweeper());
        this.defaultGames.add(new Memory());
        this.defaultGames.add(new ApplesToApples());
        this.defaultGames.add(new CandyCrush());
        this.defaultGames.add(new SlotMachine());
        this.defaultGames.add(new CoinFlip());
        this.defaultGames.add(new MathGame());
        this.defaultGames.add(new BattleshipGame());
        this.defaultGames.add(new HigherLower());
        this.defaultGames.add(new Blackjack());
        this.defaultGames.add(new Solitaire());
        this.defaultMapGames.add(new Sudoku());
        this.defaultMapGames.add(new ThisIsXmas());
        this.defaultMapGames.add(new FlappyBird());
        this.defaultMapGames.add(new Game2048());
        this.defaultMapGames.add(new PongGame());
        this.defaultMapGames.add(new SnakeGame());
        this.defaultMapGames.add(new Tetris());
        this.games_folder = new File(this.getDataFolder().getAbsolutePath() + "/games/");
        this.register.loadGames();
        this.mapRegister.loadGames();
        ConfigurationManager.splitConfiguration();
        this.configurationManager.loadMBGConfiguration();
        this.configurationManager.loadMessagesConfiguration();
        this.configurationManager.loadGameConfiguration();
        this.commands = new MBGCommands();
        this.getCommand("miniboardgames").setExecutor((CommandExecutor)this.commands);
        this.register.fetchGames();
        this.mapRegister.fetchGames();
        this.getLogger().info(this.DBString.entrySet().stream().map(entry -> (String)entry.getKey() + " " + (String)entry.getValue()).collect(Collectors.joining(", ")));
        this.dataBaseManager = new DataBaseManager((CommandSender)Bukkit.getConsoleSender());
        this.DBString = this.dataBaseManager.getConfigurationNames();
        this.configurationManager.loadMBGConfiguration();
        this.configurationManager.loadMessagesConfiguration();
        this.configurationManager.loadGameConfiguration();
        this.getLogger().info("(" + MBGApi.getLoadedGames().size() + ") " + MBGApi.getLoadedGames().stream().map(mBGGame -> mBGGame.getName()).collect(Collectors.joining(", ")));
        this.getServer().getPluginManager().registerEvents((Listener)new GameListener(), (Plugin)this);
        this.getServer().getPluginManager().registerEvents((Listener)new InventoryMenuManager(), (Plugin)this);
        this.tick.runTaskTimer((Plugin)this, 0L, 5L);
        HashSet<String> hashSet = new HashSet<String>();
        for (final MBGGame mBGGame2 : MBGApi.getLoadedGames()) {
            if (mBGGame2.getShortName().length() > 8) {
                Messenger.sendMessage((CommandSender)this.getServer().getConsoleSender(), "&eWARNING: " + mBGGame2.getShortName() + " shortname is too long!");
                continue;
            }
            if (hashSet.add(mBGGame2.getShortName())) {
                gamesNodes.put(mBGGame2.getShortName(), new ArrayList());
                continue;
            }
            Messenger.sendMessage((CommandSender)this.getServer().getConsoleSender(), "&eWARNING: " + mBGGame2.getShortName() + " shortname is duplicated by " + mBGGame2.getName() + "!");
        }
        try {
            new Metrics((Plugin)instance);
            this.enableMetrics();
            if (ConfigurationManager.getConfigNode("mbg.updatechecker", Boolean.class).booleanValue()) {
                String string = this.getLast();
                this.getLogger().log(Level.INFO, string.equalsIgnoreCase(this.getDescription().getVersion()) ? "No update available!" : "New update found: " + (String)string + " (Download it now!)");
            }
        }
        catch (Exception exception) {
            this.getLogger().warning("Error getting info with the update servers!");
        }
        if (!cfgupdates.isEmpty()) {
            Messenger.sendMessage((CommandSender)Bukkit.getConsoleSender(), "&6" + cfgupdates.size() + " updates in  the configuration, if you are using a translation. Use /mbg debug cfgupdates for list all the updated nodes");
        }
        if (cfgunused.size() != 0) {
            // empty if block
        }
    }

    public void onDisable() {
        this.register.closeAllGames();
        for (MapGame mapGame : this.mapGames) {
            for (MapRenderer mapRenderer : mapGame.view.getRenderers()) {
                mapGame.view.removeRenderer(mapRenderer);
            }
        }
        this.dataBaseManager.close();
    }

    public void enableMetrics() {
        // Legacy MCStats removed - bStats metrics are handled in the Metrics class
    }

    public String getLast() {
        try {
            HttpURLConnection httpURLConnection = (HttpURLConnection)new URL("https://api.spigotmc.org/legacy/update.php?resource=30066").openConnection();
            return new BufferedReader(new InputStreamReader(httpURLConnection.getInputStream())).readLine();
        }
        catch (Exception exception) {
            Bukkit.getLogger().warning("Error getting updates info: " + exception.getMessage());
            exception.printStackTrace();
            return this.getDescription().getVersion();
        }
    }

    public GameRegister getGameRegister() {
        return this.register;
    }

    public MapGamesRegister getMapGamesRegister() {
        return this.mapRegister;
    }

    @Deprecated
    public Object getNode(String string) {
        if (this.configurationManager.getNodes().containsKey(string)) {
            return this.getConfig().get(string, this.configurationManager.getNodes().get(string));
        }
        return null;
    }

    public MBGCommands getCommands() {
        return this.commands;
    }

    public static DataBaseManager getDataBaseManager() {
        return MBG.getInstance().dataBaseManager;
    }

    public List<MBGGame> getAllGames() {
        ArrayList<MBGGame> arrayList = new ArrayList<MBGGame>();
        arrayList.addAll(this.mapRegister.getGames().values());
        arrayList.addAll(this.register.getGames().values());
        return arrayList;
    }

    public HashMap<String, MBGGame> getAllGamesHM() {
        HashMap<String, MBGGame> hashMap = new HashMap<String, MBGGame>();
        hashMap.putAll(this.mapRegister.getGames());
        hashMap.putAll(this.register.getGames());
        return hashMap;
    }

    public static MBGGame initializeGame(String string, List<Player> list, UUID uUID, int n, int n2) {
        MBGGame mBGGame = Helper.getGameFromProgramName(string);
        if (mBGGame != null) {
            return mBGGame instanceof InventoryGame ? MBG.getInstance().getGameRegister().initializeGame(string, list, uUID, n, n2) : MBG.getInstance().getMapGamesRegister().initializeGame(string, list);
        }
        throw new IllegalArgumentException("Cannot initialize game `" + string + "` probably isn't using the program name");
    }

    public void reloadDataBase(CommandSender commandSender) {
        this.DBString.clear();
        this.dataBaseManager.close();
        this.dataBaseManager = new DataBaseManager(commandSender);
        this.DBString = this.dataBaseManager.getConfigurationNames();
    }

    public void reloadCommands() {
        this.commands = new MBGCommands();
        this.getCommand("miniboardgames").setExecutor((CommandExecutor)this.commands);
    }

    public ConfigurationManager getConfigurationManager() {
        return this.configurationManager;
    }

    static {
        mcRelease = -1;
    }

    // License check removed for 1.21 update
}

