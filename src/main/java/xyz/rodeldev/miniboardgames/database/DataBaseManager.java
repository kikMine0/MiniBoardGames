/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.Bukkit
 *  org.bukkit.command.CommandSender
 *  org.bukkit.plugin.Plugin
 */
package xyz.rodeldev.miniboardgames.database;

import com.huskehhh.mysql.Database;
import com.huskehhh.mysql.mysql.MySQL;
import com.huskehhh.mysql.sqlite.SQLite;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.stream.Collectors;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.plugin.Plugin;
import xyz.rodeldev.miniboardgames.MBG;
import xyz.rodeldev.miniboardgames.configuration.ConfigurationManager;
import xyz.rodeldev.miniboardgames.database.DBType;
import xyz.rodeldev.miniboardgames.games.MBGGame;
import xyz.rodeldev.miniboardgames.utils.Helper;
import xyz.rodeldev.miniboardgames.utils.Messenger;

public class DataBaseManager {
    private MBG pl;
    private static int autoConnect = -1;
    private DBType type = DBType.SQLITE;
    private Connection connection;
    private Database db;
    private HashMap<String, String> configNames = new HashMap();

    public DataBaseManager(CommandSender commandSender) {
        try {
            this.type = DBType.valueOf(ConfigurationManager.getConfigNode("mbg.database.type", String.class).toUpperCase());
            this.pl = MBG.getInstance();
            Messenger.sendMessage(commandSender, "Database type set to " + (Object)((Object)this.type));
            Messenger.sendMessage(commandSender, "Connecting to database...");
            long l = System.currentTimeMillis();
            this.connect();
            Messenger.sendMessage(commandSender, "Connected to DataBase");
            Messenger.sendMessage(commandSender, "Checking for new sql columns/tables...");
            int n = this.pl.getAllGames().size();
            int n2 = 0;
            for (MBGGame mBGGame : this.pl.getAllGames()) {
                ++n2;
                LinkedHashMap<String, String> linkedHashMap = new LinkedHashMap<String, String>();
                ArrayList<String> arrayList = new ArrayList<String>();
                linkedHashMap.put("player", "VARCHAR(50)");
                linkedHashMap.put("timesPlayed", "INT(11)");
                LinkedHashMap<String, String> linkedHashMap2 = mBGGame.registerDBStats(linkedHashMap);
                ArrayList<String> arrayList2 = new ArrayList<String>();
                if (linkedHashMap2 != null) {
                    for (Map.Entry<String, String> entry : ((HashMap<String, String>)linkedHashMap2).entrySet()) {
                        String string = (String)entry.getKey();
                        String string2 = (String)entry.getValue();
                        String string3 = Helper.stringBetterer(string.substring(0, 1).toUpperCase() + ((String)entry.getKey()).substring(1));
                        this.configNames.put(string, string3);
                        arrayList2.add("`" + (String)string + "` " + string2);
                        arrayList.add(string);
                    }
                }
                this.query("CREATE TABLE IF NOT EXISTS " + mBGGame.getDBName() + " (" + String.join((CharSequence)",", arrayList2) + ");");
                ArrayList arrayList3 = new ArrayList();
                ResultSet object2 = this.query("SELECT * FROM " + mBGGame.getDBName() + " LIMIT 0,0");
                for (int i = 1; i <= object2.getMetaData().getColumnCount(); ++i) {
                    arrayList3.add(object2.getMetaData().getColumnName(i).toLowerCase());
                }
                for (String string : arrayList) {
                    if (arrayList3.contains(string.toLowerCase())) continue;
                    Messenger.sendMessage(commandSender, "Adding new column &e" + string + "&a to table &e" + mBGGame.getDBName());
                    this.query("ALTER TABLE `" + mBGGame.getDBName() + "` ADD COLUMN `" + string + "` " + (String)((HashMap)linkedHashMap2).get(string));
                }
                Messenger.sendMessage(commandSender, "&c" + mBGGame.getName() + "&a db stats checked & fixed &2(" + n2 + "/" + n + ")");
            }
            Messenger.sendMessage(commandSender, "&3DataBase initialize finalized successfully on &a" + (System.currentTimeMillis() - l) + "ms");
        }
        catch (Exception exception) {
            Messenger.sendMessage(commandSender, "An error occurred connecting to DB");
            Messenger.sendMessage(commandSender, "Report it if is needed (Info: 159927)");
            exception.printStackTrace();
        }
    }

    private void connect() {
        if (this.type == DBType.SQLITE) {
            this.db = new SQLite(this.pl.getDataFolder().getAbsolutePath() + "/" + ConfigurationManager.getConfigNode("mbg.database.sqlite.filename", String.class));
            this.connection = this.db.openConnection();
        } else {
            this.db = new MySQL(ConfigurationManager.getConfigNode("mbg.database.mysql.host", String.class), ConfigurationManager.getConfigNode("mbg.database.mysql.port", String.class), ConfigurationManager.getConfigNode("mbg.database.mysql.database", String.class), ConfigurationManager.getConfigNode("mbg.database.mysql.username", String.class), ConfigurationManager.getConfigNode("mbg.database.mysql.password", String.class), ConfigurationManager.getConfigNode("mbg.database.mysql.suffix", String.class));
            this.connection = this.db.openConnection();
        }
        if (autoConnect >= 0) {
            Bukkit.getScheduler().cancelTask(autoConnect);
        }
        autoConnect = Bukkit.getScheduler().runTaskTimer((Plugin)this.pl, () -> {
            if (this.type == DBType.SQLITE) {
                this.query("select sqlite_version();");
            } else {
                this.query("SELECT version()");
            }
        }, 100L, 36000L).getTaskId();
    }

    public void close() {
        try {
            if (this.db != null) {
                this.db.closeConnection();
            }
        }
        catch (Exception exception) {
            exception.printStackTrace();
        }
    }

    public void putValues(String string, LinkedHashMap<String, Object> linkedHashMap, boolean bl) {
        try {
            String string2 = linkedHashMap.get("player").toString();
            ResultSet resultSet = this.query("SELECT * FROM " + string + " WHERE `player`='" + string2 + "'");
            if (resultSet.next()) {
                if (bl) {
                    for (Map.Entry<String, Object> entry : linkedHashMap.entrySet()) {
                        if (entry.getKey().equals("player")) continue;
                        int n = resultSet.getInt(entry.getKey());
                        linkedHashMap.put(entry.getKey(), n += ((Integer)entry.getValue()).intValue());
                    }
                }
                this.updateValues(string, UUID.fromString(string2), linkedHashMap);
                return;
            }
            this.insertValues(string, linkedHashMap);
        }
        catch (Exception exception) {
            exception.printStackTrace();
        }
    }

    public void updateValues(String string, UUID uUID, LinkedHashMap<String, Object> linkedHashMap) {
        try {
            ArrayList<String> arrayList = new ArrayList<String>();
            for (Map.Entry<String, Object> entry : linkedHashMap.entrySet()) {
                arrayList.add(entry.getKey() + " = '" + entry.getValue() + "'");
            }
            this.query("UPDATE " + string + " SET " + String.join((CharSequence)", ", arrayList) + " WHERE `player`='" + uUID.toString() + "';");
        }
        catch (Exception exception) {
            exception.printStackTrace();
        }
    }

    public void insertValues(String string, LinkedHashMap<String, Object> linkedHashMap) {
        try {
            this.query("INSERT INTO " + string + " (" + String.join((CharSequence)", ", linkedHashMap.keySet()) + ") VALUES (" + linkedHashMap.values().stream().map(object -> "'" + object.toString() + "'").collect(Collectors.joining(", ")) + ");");
        }
        catch (Exception exception) {
            exception.printStackTrace();
        }
    }

    public synchronized ResultSet query(String string) {
        PreparedStatement preparedStatement = null;
        try {
            if (!this.isConnected()) {
                this.connect();
            }
            if ((preparedStatement = this.connection.prepareStatement(string)).execute()) {
                return preparedStatement.getResultSet();
            }
        }
        catch (Exception exception) {
            exception.printStackTrace();
        }
        return null;
    }

    public void queryAsync(String string, Consumer<ResultSet> consumer) {
        Bukkit.getScheduler().runTaskAsynchronously((Plugin)this.pl, () -> {
            if (!this.isConnected()) {
                try {
                    this.connect();
                }
                catch (Exception exception) {
                    exception.printStackTrace();
                }
            }
            PreparedStatement preparedStatement = null;
            try {
                if (!this.isConnected()) {
                    this.connect();
                }
                if ((preparedStatement = this.connection.prepareStatement(string)).execute()) {
                    ResultSet resultSet = preparedStatement.getResultSet();
                    Bukkit.getScheduler().runTask((Plugin)this.pl, () -> consumer.accept(resultSet));
                }
            }
            catch (Exception exception) {
                exception.printStackTrace();
            }
        });
    }

    private boolean isConnected() {
        try {
            return this.connection != null && !this.connection.isClosed();
        }
        catch (SQLException sQLException) {
            autoConnect = -1;
            sQLException.printStackTrace();
            return false;
        }
    }

    public static String getTableName(String string) {
        return ConfigurationManager.getConfigNode("mbg.database.tableprefix", String.class) + string;
    }

    public HashMap<String, String> getConfigurationNames() {
        return this.configNames;
    }
}

