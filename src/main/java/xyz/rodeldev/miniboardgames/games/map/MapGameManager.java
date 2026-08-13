/*
 * Decompiled with CFR 0.152.
 */
package xyz.rodeldev.miniboardgames.games.map;

import java.util.UUID;
import xyz.rodeldev.miniboardgames.MBG;
import xyz.rodeldev.miniboardgames.games.map.MapGame;

public class MapGameManager {
    public static MapGame findPlayer(UUID uUID) {
        for (int i = 0; i < MBG.getInstance().mapGames.size(); ++i) {
            MapGame mapGame = MBG.getInstance().mapGames.get(i);
            if (mapGame == null || mapGame.player == null || !uUID.equals(mapGame.player.getUniqueId())) continue;
            return mapGame;
        }
        return null;
    }
}

