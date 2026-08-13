/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.inventory.Inventory
 */
package xyz.rodeldev.miniboardgames.manager;

import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;
import org.bukkit.inventory.Inventory;
import xyz.rodeldev.miniboardgames.MBG;
import xyz.rodeldev.miniboardgames.games.InventoryGame;
import xyz.rodeldev.miniboardgames.games.MBGGame;
import xyz.rodeldev.miniboardgames.games.map.MapGame;

public class GameManager {
    public static MBGGame checkPlayerInGame(UUID uUID) {
        for (InventoryGame mBGGame : MBG.getInstance().games) {
            for (Map.Entry<UUID, Inventory> entry : mBGGame.players.entrySet()) {
                if (!uUID.equals(entry.getKey())) continue;
                return mBGGame;
            }
        }
        for (MapGame mapGame : MBG.getInstance().mapGames) {
            if (!mapGame.player.getUniqueId().equals(uUID)) continue;
            return mapGame;
        }
        return null;
    }

    public static MBGGame playerIsSpectating(UUID uUID) {
        if (GameManager.checkPlayerInGame(uUID) != null) {
            return null;
        }
        for (InventoryGame inventoryGame : MBG.getInstance().games) {
            for (Map.Entry<UUID, Inventory> entry : inventoryGame.players.entrySet()) {
                if (!entry.getValue().getViewers().stream().map(humanEntity -> humanEntity.getUniqueId()).collect(Collectors.toList()).contains(uUID)) continue;
                return inventoryGame;
            }
        }
        return null;
    }
}

