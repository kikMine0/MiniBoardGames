/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.entity.Player
 */
package xyz.rodeldev.miniboardgames.api;

import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.UUID;
import org.bukkit.entity.Player;
import xyz.rodeldev.miniboardgames.MBG;
import xyz.rodeldev.miniboardgames.games.MBGGame;
import xyz.rodeldev.miniboardgames.manager.GameManager;
import xyz.rodeldev.miniboardgames.utils.Helper;

public class MBGApi {
    public static ArrayList<MBGGame> getLoadedGames() {
        ArrayList<MBGGame> arrayList = new ArrayList<MBGGame>();
        arrayList.addAll(MBG.getInstance().getAllGames());
        return arrayList;
    }

    public static void openGame(String string, int n, int n2, UUID uUID, Player ... playerArray) throws Exception {
        MBGGame mBGGame = Helper.findGameFromDisplay(string);
        if (mBGGame == null) {
            throw new Exception("Invalid game name: " + string);
        }
        MBG.initializeGame(string, Arrays.asList(playerArray), uUID, n, n2);
    }

    public static MBGGame playerIsInGame(Player player) {
        return GameManager.checkPlayerInGame(player.getUniqueId());
    }

    public static String getDBStat(MBGGame mBGGame, UUID uUID, String string) throws java.sql.SQLException {
        ResultSet resultSet = MBG.getDataBaseManager().query("SELECT * FROM `" + mBGGame.getDBName() + "` WHERE `player`='" + uUID.toString() + "'");
        ResultSetMetaData resultSetMetaData = resultSet.getMetaData();
        for (int i = 1; i <= resultSetMetaData.getColumnCount(); ++i) {
            if (!string.equals(resultSetMetaData.getColumnName(i))) continue;
            return resultSet.getString(string);
        }
        return null;
    }
}

