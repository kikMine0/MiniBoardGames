/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.ChatColor
 *  org.bukkit.configuration.ConfigurationSection
 *  org.bukkit.configuration.file.FileConfiguration
 *  org.bukkit.configuration.file.YamlConfiguration
 */
package xyz.rodeldev.miniboardgames.configuration;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.logging.Level;
import org.bukkit.ChatColor;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import xyz.rodeldev.miniboardgames.MBG;
import xyz.rodeldev.miniboardgames.configuration.MBGConfiguration;
import xyz.rodeldev.miniboardgames.games.MBGGame;
import xyz.rodeldev.miniboardgames.utils.Helper;

public class ConfigurationManager {
    private HashMap<String, Object> nodes = new HashMap();
    private HashMap<String, Object> messageNodes = new HashMap();
    private static HashMap<String, MBGConfiguration> gameConfigurations = new HashMap();
    public static MBGConfiguration mbgConfiguration;
    public static MBGConfiguration messagesConfiguration;

    public void registerDefaultNodes() {
        this.nodes.clear();
        this.nodes.put("mbg.header", "&c[&2Mini&4Board&3Games&c]");
        this.nodes.put("mbg.header_special", "&c[&2Mini&4Board&3Games&3-&6{subheader}&c]");
        this.nodes.put("mbg.timer", "&4{seconds} seconds remaining!");
        this.nodes.put("mbg.nopermission", "&cSorry but you don't have permission to use this command!");
        this.nodes.put("mbg.nopermission_game", "&cSorry but you don't have permission to play this game");
        this.nodes.put("mbg.mustnumber", "&c{string} must be number");
        this.nodes.put("mbg.cancel.title", "&6&lTie");
        this.nodes.put("mbg.cancel.sub", "&c&lThe game has been canceled");
        this.nodes.put("mbg.updatechecker", true);
        this.nodes.put("mbg.metrics", true);
        this.nodes.put("mbg.debugmode", false);
        this.nodes.put("mbg.hologram", "&aPlaying {game}");
        this.nodes.put("mbg.notfound", "Can't found {string}");
        this.nodes.put("mbg.timeplayed", "&c{time} played");
        this.nodes.put("mbg.noinstructions", "&cThis game doesn't have instructions");
        this.nodes.put("mbg.playerleave", "&c{player}&6 left the game");
        this.nodes.put("mbg.youareingame", "&cYou can't do this, you are in-game");
        this.nodes.put("mbg.talkingame", "&6{player}&c is currently in-game, they may not reply you");
        this.nodes.put("mbg.talkingameenabled", true);
        this.nodes.put("mbg.startspectateother", "&6{player}&a is spectating you");
        this.nodes.put("mbg.startspectate", "&aYou are spectating &6{player}&a");
        this.nodes.put("mbg.recordnew", "&6You reached your record from {old} to {new}");
        this.nodes.put("mbg.advancedpermission", false);
        this.nodes.put("mbg.allplayersneedpermission", false);
        this.nodes.put("mbg.antiafk", true);
        this.nodes.put("mbg.afk.x", 0.5);
        this.nodes.put("mbg.afk.y", 0.0);
        this.nodes.put("mbg.afk.z", 0.5);
        this.nodes.put("mbg.costlore", "&4Cost: {cost}$");
        this.nodes.put("mbg.fireworks", true);
        this.nodes.put("mbg.useChineseMapSystem", false);
        this.nodes.put("mbg.leaderHeads", false);
        this.nodes.put("mbg.mapHolograms", true);
        this.nodes.put("mbg.maxActiveGames", -1);
        this.nodes.put("mbg.maxActiveGamesMessage", "&cThere are too much players playing, please try later");
        this.nodes.put("mbg.gamesMenuSize", 54);
        this.nodes.put("playPlatform.enabled", true);
        this.nodes.put("playPlatform.size", 5);
        this.nodes.put("playPlatform.material", "GLASS");
        this.nodes.put("mbg.cost.confirm", "&aYou are sure?");
        this.nodes.put("mbg.cost.title", "&6Playing this game will cost ${cost}");
        this.nodes.put("mbg.cost.nomoney", "&aYou don't have money to do this");
        this.nodes.put("mbg.bet.enabled", false);
        this.nodes.put("mbg.bet.removeMoneyBeforeWin", false);
        this.nodes.put("mbg.bet.confirm", "THIS PLAYER IS BETTING ${cost}, ARE YOU VERY VERY SURE?");
        this.nodes.put("mbg.bet.maximum", -1);
        this.nodes.put("mbg.bet.maximum_reached", "&cYou cannot bet more than ${amount}");
        this.nodes.put("mbg.bet.note", "NOTE: THE WINNER GETS THE MONEY FROM ALL PLAYERS");
        this.nodes.put("mbg.bet.nomoneyuser", "One of the users doesn't have money");
        this.nodes.put("mbg.bet.menu", "&6Bet Menu");
        this.nodes.put("mbg.bet.current", "&7Current Bet: &6{bet}$");
        this.nodes.put("mbg.bet.slider.name", "&a{bet}$");
        this.nodes.put("mbg.bet.slider.a", 1);
        this.nodes.put("mbg.bet.slider.b", 10);
        this.nodes.put("mbg.bet.slider.c", 100);
        this.nodes.put("mbg.bet.save", "&aSave and return");
        this.nodes.put("mbg.generic.yes", "&aYes");
        this.nodes.put("mbg.generic.no", "&cNo");
        this.nodes.put("mbg.stats.check.your", "&a--- &3Your {game}&3 stats: &a---");
        this.nodes.put("mbg.stats.check.player", "&a--- &3{player}&3 {game}&3 stats: &a---");
        this.nodes.put("mbg.stats.nostat", "&cThere are no stats, play {game}&c to generate them");
        this.nodes.put("mbg.stats.displaym", "&6Showing top from {from} to {to} on &e{order}&6 order");
        this.nodes.put("mbg.stats.notop", "&cThis top doesn't exists");
        this.nodes.put("mbg.stats.seeyou", "&6You are in position #{pos}");
        this.nodes.put("mbg.stats.menutop", "&3Top {from}-{to} {game}");
        this.nodes.put("mbg.database.type", "sqlite");
        this.nodes.put("mbg.database.tableprefix", "");
        this.nodes.put("mbg.database.mysql.host", "localhost");
        this.nodes.put("mbg.database.mysql.port", "3306");
        this.nodes.put("mbg.database.mysql.username", "user");
        this.nodes.put("mbg.database.mysql.password", "1234");
        this.nodes.put("mbg.database.mysql.database", "miniboardgames");
        this.nodes.put("mbg.database.mysql.suffix", "?autoReconnect=true");
        this.nodes.put("mbg.database.sqlite.filename", "miniboardgames.db");
        this.nodes.put("mbg.map.empty", "&cYou need to empty your hand before playing this game");
        this.nodes.put("mbg.map.emptyother", "&c{player} doesn't have the hand empty");
        this.nodes.put("mbg.map.game", "&6Map game");
        this.nodes.put("mbg.map.hotbarslot", -1);
        for (Map.Entry<String, String> entry : MBG.getInstance().DBString.entrySet()) {
            this.nodes.put("mbg.database.columns." + entry.getKey(), entry.getValue());
        }
        this.nodes.put("mbg.command.play.cmd", "play");
        this.nodes.put("mbg.command.play.help", "[game] [rounds] &3(Open game menu)");
        this.nodes.put("mbg.command.playmoney.cmd", "playmoney");
        this.nodes.put("mbg.command.playmoney.help", "<money-amount> [game] &3(Play with your friends betting money)");
        this.nodes.put("mbg.command.force.cmd", "force");
        this.nodes.put("mbg.command.force.help", "<game> <players (Separation with spaces)> &3(Force players to play)");
        this.nodes.put("mbg.command.accept.cmd", "accept");
        this.nodes.put("mbg.command.accept.help", "&3(Accept play request)");
        this.nodes.put("mbg.command.cancel.cmd", "cancel");
        this.nodes.put("mbg.command.cancel.help", "&3(Cancel play request)");
        this.nodes.put("mbg.command.list.cmd", "list");
        this.nodes.put("mbg.command.list.help", "&3(Games list)");
        this.nodes.put("mbg.command.reload.cmd", "reload");
        this.nodes.put("mbg.command.reload.help", "&3(Reload games and configuration)");
        this.nodes.put("mbg.command.spectate.cmd", "spectate");
        this.nodes.put("mbg.command.spectate.help", "[player] &3(See player game)");
        this.nodes.put("mbg.command.stats.cmd", "stats");
        this.nodes.put("mbg.command.stats.help", "<game> &3(Check the stats)");
        this.nodes.put("mbg.command.top.cmd", "top");
        this.nodes.put("mbg.command.top.help", "<game> [stat] &3(Check the top, you can set what stat top you wan't to see, by default is Times Played and will be displayed 10 each page)");
        this.nodes.put("mbg.command.debug.cmd", "debug");
        this.nodes.put("mbg.command.debug.help", "<banner/menu/cfgudpates/colormodel> &3(Debug)");
        this.nodes.put("mbg.command.reset.cmd", "reset");
        this.nodes.put("mbg.command.reset.help", "<player> <game> &3(Reset player stats from game)");
        this.nodes.put("mbg.spectate.notplayer", "&cThis play is not playing");
        this.nodes.put("mbg.invite.roundsleft", "&6{rounds} rounds left");
        this.nodes.put("mbg.invite.noplayers", "&cNo players to invite");
        this.nodes.put("mbg.invite.playsingle", "&aPlay single");
        this.nodes.put("mbg.invite.ingame", "&c{player}&c is in-game");
        this.nodes.put("mbg.invite.refresh", "&6Refresh");
        this.nodes.put("mbg.invite.offline", "&cSorry but {player} is offline");
        this.nodes.put("mbg.invite.sendrequest", "&6&lSend request to:");
        this.nodes.put("mbg.invite.selectfriends", "&6Invite your friends!");
        this.nodes.put("mbg.invite.select", "&6Select a game to play!");
        this.nodes.put("mbg.invite.page", "&3Page {current}/{total}");
        this.nodes.put("mbg.invite.goto", "&3Go to page {to}");
        this.nodes.put("mbg.invite.players", "&6For {players} players");
        this.nodes.put("mbg.invite.ai", "&9Can be played with Artificial Players");
        this.nodes.put("mbg.invite.cancelseconds", 30);
        this.nodes.put("mbg.invite.new", "&6You have a new play request!");
        this.nodes.put("mbg.invite.already", "&cYou already have request!");
        this.nodes.put("mbg.invite.invalidgame", "&cInvalid game name \"{game}\"");
        this.nodes.put("mbg.invite.canceltime", "&cThe play request timeout");
        this.nodes.put("mbg.invite.logout", "&cThe play request was cancelled because {player}&c logout");
        this.nodes.put("mbg.invite.send", "&aYou send a play request to {players}");
        this.nodes.put("mbg.invite.error", "&cError sending a play request, can't found player \"{player}\"");
        this.nodes.put("mbg.invite.receive", "&6You have a play request from {player}&6 for {rounds}&6 rounds in {game}&6 &a(/miniboardgames <accept/cancel>)");
        this.nodes.put("mbg.invite.cancelplayer", "&c{player}&c cancelled play request. The game has been canceled.");
        this.nodes.put("mbg.invite.moreplayers", "&cThis game is minimum for {players} players, please invite {invite} user(s)");
        this.nodes.put("mbg.invite.lessplayers", "&cThis game is maximum for {players} players, please remove {invite} user(s)");
        this.nodes.put("mbg.invite.donthave", "&cYou don't have play requests");
        this.nodes.put("mbg.invite.waiting", "&cWaiting for {requests} request to be accepted...");
        this.nodes.put("mbg.invite.waitinggui", "&cWaiting {requests}");
        this.nodes.put("mbg.invite.accept", "&a{player}&a accepted the play request");
        this.nodes.put("mbg.invite.deny", "&a{player}&a denied the play request");
        this.nodes.put("mbg.invite.wait", "&a{player}&a is waiting");
        this.nodes.put("mbg.invite.alreadyaccept", "&cYou already accept that request!");
        this.nodes.put("mbg.invite.clickableaccept", "[ACCEPT]");
        this.nodes.put("mbg.invite.clickabledeny", "[DENY]");
        this.nodes.put("mbg.invite.cancelCooldown", 10);
        this.nodes.put("mbg.invite.cooldown", "&c{player}&c declined your last invite, wait before sending another invite");
        this.nodes.put("mbg.cards.suit.hearts", "&c{rank} \u2665");
        this.nodes.put("mbg.cards.suit.diamonds", "&c{rank} \u2666");
        this.nodes.put("mbg.cards.suit.clubs", "&7{rank} \u2663");
        this.nodes.put("mbg.cards.suit.spades", "&7{rank} \u2660");
        this.nodes.put("mbg.cards.rank.ace", "Ace");
        this.nodes.put("mbg.cards.rank.king", "King");
        this.nodes.put("mbg.cards.rank.queen", "Queen");
        this.nodes.put("mbg.cards.rank.jack", "Jack");
    }

    public void registerDefaultMessageNodes() {
        this.messageNodes.clear();
        this.messageNodes.put("menu.page.back", "&3Page {current}");
        this.messageNodes.put("menu.page.next", "&3Page {current}");
        this.messageNodes.put("menu.page.current", "&3Page {current}");
        this.messageNodes.put("debug.profiler.header", "--- Profiler ---");
        this.messageNodes.put("debug.profiler.line", "&6{name} &3Max: &6{max}ms&3 Avg: &6{avg}ms");
        this.messageNodes.put("debug.menu.title", "&dDebug Inventory");
        this.messageNodes.put("debug.cfgupdates.header", "Showing {count} Configuration Updates:");
        this.messageNodes.put("debug.cfgunused.header", "Showing {count} Configuration Unused Nodes:");
        this.messageNodes.put("debug.fallback.notfound", "Can't find fallback for {name}");
        this.messageNodes.put("debug.playeronly", "&cYou must be player to use this!");
        this.messageNodes.put("debug.icon.changed", "&aYou change {game} icon!");
        this.messageNodes.put("debug.icon.noreload", "&6Changes has been applied you don't need reload!");
        this.messageNodes.put("debug.game.notfound", "&cCan't find that game!");
        this.messageNodes.put("debug.stats.type", "Type: mbg-{game}-(number)");
        this.messageNodes.put("debug.help.banner", "banner (Get banner code [DEV])");
        this.messageNodes.put("debug.help.menu", "menu (Show menu numbers [DEV])");
        this.messageNodes.put("debug.help.colormodel", "colormodel (Get a map and see all colors and their ids [DEV])");
        this.messageNodes.put("debug.help.cfgupdates", "cfgupdates (Check configuration updates [ADMIN])");
        this.messageNodes.put("debug.help.icon", "icon (Set game icon [ADMIN])");
        this.messageNodes.put("debug.help.prefix", "&c/mbg debug ");
        this.messageNodes.put("debug.banner.invalid", "&cThis item isn't banner!");
        this.messageNodes.put("debug.colormodel.pixel", "&cPixel: {index}");
        this.messageNodes.put("command.reload.games", "Games reloaded!");
        this.messageNodes.put("command.reload.config", "Configuration reloaded!");
        this.messageNodes.put("command.reload.database", "DataBase reloaded!");
        this.messageNodes.put("command.reload.reinit", "Games reinitialized!");
        this.messageNodes.put("command.list.running", "(Running Games: {running}) ({total}) {games}");
        this.messageNodes.put("command.reset.success", "&c{player} stats reset successfully in {game}");
        this.messageNodes.put("command.playersonly", "&cCommand only for players");
        this.messageNodes.put("command.version", "&cVersion {version}");
        this.messageNodes.put("command.credit", "&6Created By rodel77");
    }

    public static void splitConfiguration() {
        MBG mBG = MBG.getInstance();
        try {
            YamlConfiguration yamlConfiguration = YamlConfiguration.loadConfiguration((File)new File(mBG.getDataFolder().getAbsoluteFile() + "/config.yml"));
            if (yamlConfiguration.contains("minigames")) {
                int n;
                mBG.getLogger().warning("IMPORTANT: MiniBoardGames change the configuration system sice version 3.0.2, now config files are splitted for each game ex: MiniBoardGames/games/uno_config.yml");
                mBG.getLogger().info("Creating backup of config.yml");
                FileInputStream fileInputStream = new FileInputStream(new File(mBG.getDataFolder().getAbsolutePath() + "/config.yml"));
                FileOutputStream fileOutputStream = new FileOutputStream(new File(mBG.getDataFolder().getAbsolutePath() + "/config-split-backup.yml"));
                byte[] byArray = new byte[2048];
                while ((n = fileInputStream.read(byArray)) > 0) {
                    fileOutputStream.write(byArray, 0, n);
                }
                fileInputStream.close();
                fileOutputStream.close();
                mBG.getLogger().info("Starting config merge...");
                for (Map.Entry<String, MBGGame> entry : mBG.getAllGamesHM().entrySet()) {
                    if (!yamlConfiguration.contains("minigames." + entry.getKey().toLowerCase())) continue;
                    mBG.getLogger().info("Merging " + entry.getKey() + " config file...");
                    YamlConfiguration yamlConfiguration2 = new YamlConfiguration();
                    ConfigurationSection configurationSection = yamlConfiguration.getConfigurationSection("minigames." + entry.getKey().toLowerCase());
                    if (configurationSection != null) {
                        for (String string : configurationSection.getKeys(true)) {
                            yamlConfiguration2.set(string, configurationSection.get(string));
                        }
                    } else {
                        mBG.getLogger().warning(entry.getKey() + " config is invalid... skipping!");
                    }
                    yamlConfiguration2.save(mBG.getDataFolder() + "/games/" + entry.getKey().toLowerCase() + "_config.yml");
                }
                yamlConfiguration.set("minigames", null);
                yamlConfiguration.save(mBG.getDataFolder() + "/config.yml");
                mBG.getLogger().info("Merge completed, files created and config.yml minigames node deleted!");
            }
        }
        catch (FileNotFoundException fileNotFoundException) {
        }
        catch (Exception exception) {
            exception.printStackTrace();
        }
    }

    public void loadMBGConfiguration() {
        this.registerDefaultNodes();
        MBG mBG = MBG.getInstance();
        try {
            mBG.getConfig().load(mBG.getDataFolder() + "/config.yml");
            for (Map.Entry<String, Object> entry : this.nodes.entrySet()) {
                if (mBG.getConfig().contains(entry.getKey())) continue;
                mBG.getConfig().set(entry.getKey(), entry.getValue());
                MBG.cfgupdates.add("MBG " + entry.getKey());
            }
            mBG.saveConfig();
            mbgConfiguration = new MBGConfiguration(mBG.getConfig());
        }
        catch (FileNotFoundException fileNotFoundException) {
            try {
                mBG.getConfig().save(mBG.getDataFolder() + "/config.yml");
                this.loadMBGConfiguration();
            }
            catch (Exception exception) {
                exception.printStackTrace();
            }
        }
        catch (Exception exception) {
            exception.printStackTrace();
        }
    }

    public void loadMessagesConfiguration() {
        this.registerDefaultMessageNodes();
        MBG mBG = MBG.getInstance();
        try {
            YamlConfiguration yamlConfiguration = new YamlConfiguration();
            String path = mBG.getDataFolder() + "/messages.yml";
            yamlConfiguration.load(path);
            for (Map.Entry<String, Object> entry : this.messageNodes.entrySet()) {
                if (yamlConfiguration.contains(entry.getKey())) continue;
                yamlConfiguration.set(entry.getKey(), entry.getValue());
                MBG.cfgupdates.add("Messages " + entry.getKey());
            }
            yamlConfiguration.save(path);
            messagesConfiguration = new MBGConfiguration((FileConfiguration)yamlConfiguration);
        }
        catch (FileNotFoundException fileNotFoundException) {
            try {
                YamlConfiguration yamlConfiguration = new YamlConfiguration();
                yamlConfiguration.save(mBG.getDataFolder() + "/messages.yml");
                this.loadMessagesConfiguration();
            }
            catch (Exception exception) {
                exception.printStackTrace();
            }
        }
        catch (Exception exception) {
            exception.printStackTrace();
        }
    }

    public static <E> E getMessageNode(String string, Class<E> clazz) {
        try {
            E e = messagesConfiguration.getNode(string, clazz);
            return (E)(clazz.equals(String.class) ? ChatColor.translateAlternateColorCodes((char)'&', (String)((String)e)) : e);
        }
        catch (Exception exception) {
            MBG.getInstance().getLogger().warning("Error fetching message node: " + string);
            exception.printStackTrace();
            return null;
        }
    }

    public void loadGameConfiguration() {
        for (Map.Entry<String, MBGGame> entry : MBG.getInstance().getAllGamesHM().entrySet()) {
            ConfigurationManager.loadGameConfig(entry.getValue());
        }
    }

    private static String getPath(MBGGame mBGGame) {
        return MBG.getInstance().getDataFolder().getAbsolutePath() + "/games/" + mBGGame.getProgramName() + "_config.yml";
    }

    private static YamlConfiguration loadGameConfig(MBGGame mBGGame) {
        YamlConfiguration yamlConfiguration = new YamlConfiguration();
        String string = ConfigurationManager.getPath(mBGGame);
        try {
            yamlConfiguration.load(string);
            HashMap<String, Object> hashMap = mBGGame.registerConfigNodes(new HashMap<String, Object>());
            hashMap.put("displayName", mBGGame.getName());
            hashMap.put("enabled", true);
            hashMap.put("enableToBet", true);
            hashMap.put("selectIcon", mBGGame.getItemIcon());
            hashMap.put("cost", 0.0);
            hashMap.put("finalCommand", "");
            if (mBGGame.registerDBStats(new LinkedHashMap<String, String>()).containsKey("record")) {
                hashMap.put("recordCommand", "");
            }
            if (!mBGGame.getGameInstructions().equals("none")) {
                hashMap.put("instructions", mBGGame.getGameInstructions());
            }
            for (Map.Entry<String, Object> entry : hashMap.entrySet()) {
                if (yamlConfiguration.contains(entry.getKey())) continue;
                MBG.cfgupdates.add(mBGGame.getName() + " " + entry.getKey());
                yamlConfiguration.set(entry.getKey(), entry.getValue());
            }
            Object object = yamlConfiguration.get("selectIcon");
            if (object instanceof String) {
                yamlConfiguration.set("selectIcon", (Object)mBGGame.getItemIcon());
            }
            if (yamlConfiguration.get("cost").getClass().equals(Integer.class)) {
                yamlConfiguration.set("cost", (Object)((Integer)yamlConfiguration.get("cost")).doubleValue());
            }
            yamlConfiguration.save(string);
            gameConfigurations.put(mBGGame.getProgramName(), new MBGConfiguration((FileConfiguration)yamlConfiguration));
            return yamlConfiguration;
        }
        catch (FileNotFoundException fileNotFoundException) {
            try {
                yamlConfiguration.save(string);
                ConfigurationManager.loadGameConfig(mBGGame);
            }
            catch (Exception exception) {
                exception.printStackTrace();
            }
        }
        catch (Exception exception) {
            MBG.getInstance().getLogger().log(Level.WARNING, "Error loading the configuration of: " + mBGGame.getDBName());
            exception.printStackTrace();
        }
        return null;
    }

    public static MBGConfiguration getGameConfiguration(String string) {
        return gameConfigurations.get(string);
    }

    public static <E> E getConfigNode(String string, Class<E> clazz) {
        try {
            E e = mbgConfiguration.getNode(string, clazz);
            return (E)(clazz.equals(String.class) ? ChatColor.translateAlternateColorCodes((char)'&', (String)((String)e)) : e);
        }
        catch (Exception exception) {
            MBG.getInstance().getLogger().warning("Error fetching node: " + string);
            exception.printStackTrace();
            return null;
        }
    }

    public static <E> E getOptionalGameNode(String string, String string2, Class<E> clazz) {
        return gameConfigurations.get(string).getNode(string2, clazz);
    }

    public static <E> E getGameNode(String string, String string2, Class<E> clazz) {
        if (!gameConfigurations.containsKey(string)) {
            return null;
        }
        E e = gameConfigurations.get(string).getNode(string2, clazz);
        if (e == null) {
            MBG.getInstance().getLogger().warning("Node " + string2 + " in game " + string + " is null (" + clazz.getName() + ")!");
            return null;
        }
        return e;
    }

    public static void setGameNode(String string, String string2, Object object) {
        MBGGame mBGGame = Helper.getGameFromProgramName(string);
        if (mBGGame != null) {
            try {
                YamlConfiguration yamlConfiguration = ConfigurationManager.loadGameConfig(mBGGame);
                yamlConfiguration.set(string2, object);
                yamlConfiguration.save(ConfigurationManager.getPath(mBGGame));
                gameConfigurations.put(mBGGame.getProgramName(), new MBGConfiguration((FileConfiguration)yamlConfiguration));
            }
            catch (IOException iOException) {
                iOException.printStackTrace();
            }
        } else {
            throw new NullPointerException("Error trying to override a game '" + string + "' configuration node '" + string2 + "' to '" + object.toString() + "', this game is invalid... (Report this error to rodel77)");
        }
    }

    @Deprecated
    public HashMap<String, Object> getNodes() {
        return this.nodes;
    }
}

