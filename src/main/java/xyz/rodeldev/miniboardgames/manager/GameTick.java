package xyz.rodeldev.miniboardgames.manager;

import java.util.Date;
import java.util.UUID;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.scheduler.BukkitRunnable;
import xyz.rodeldev.miniboardgames.MBG;
import xyz.rodeldev.miniboardgames.configuration.ConfigurationManager;
import xyz.rodeldev.miniboardgames.games.InventoryGame;
import xyz.rodeldev.miniboardgames.games.map.MapGame;
import xyz.rodeldev.miniboardgames.menus.GameRequest;

public class GameTick
extends BukkitRunnable {
    long lastAntiAkf = 0L;

    public void run() {
        if (this.lastAntiAkf == 0L) {
            this.lastAntiAkf = System.currentTimeMillis();
        }
        Boolean antiAfk = ConfigurationManager.getConfigNode("mbg.antiafk", Boolean.class);
        if (System.currentTimeMillis() - this.lastAntiAkf > 10000L && Boolean.TRUE.equals(antiAfk)) {
            this.lastAntiAkf = System.currentTimeMillis();
            for (int i = 0; i < MBG.getInstance().games.size(); i++) {
                InventoryGame game = MBG.getInstance().games.get(i);
                for (UUID uuid : game.players.keySet()) {
                    Player player = Bukkit.getPlayer(uuid);
                    if (player == null) continue;
                    Double afkX = ConfigurationManager.getConfigNode("mbg.afk.x", Double.class);
                    Double afkY = ConfigurationManager.getConfigNode("mbg.afk.y", Double.class);
                    Double afkZ = ConfigurationManager.getConfigNode("mbg.afk.z", Double.class);
                    if (afkX == null || afkY == null || afkZ == null) continue;
                    Bukkit.getPluginManager().callEvent((Event)new PlayerMoveEvent(player, player.getLocation(), player.getLocation().clone().add(afkX.doubleValue(), afkY.doubleValue(), afkZ.doubleValue())));
                }
            }
        } else if (antiAfk == null && System.currentTimeMillis() - this.lastAntiAkf > 10000L) {
            this.lastAntiAkf = System.currentTimeMillis();
        }
        for (int i = 0; i < MBG.getInstance().mapGames.size(); i++) {
            MapGame mapGame = MBG.getInstance().mapGames.get(i);
            if (System.currentTimeMillis() - mapGame.getLastTPSUpdate() > 2000L) {
                MBG.getInstance().mapGames.remove(mapGame);
            }
        }
        for (int i = 0; i < GameRequest.requests.size(); i++) {
            GameRequest request = GameRequest.requests.get(i);
            request.update();
        }
        for (int i = 0; i < MBG.getInstance().games.size(); i++) {
            InventoryGame game = MBG.getInstance().games.get(i);
            try {
                game.loop();
            } catch (Exception ex) {
                java.util.logging.Logger logger = MBG.getInstance().getLogger();
                logger.warning("An error ocurred while looping on a game, please report it in https://www.spigotmc.org/threads/185674/ (with all this information)");
                logger.warning("Current version: " + MBG.getInstance().getDescription().getVersion());
                logger.warning("Date: " + new Date().toString());
                logger.warning("Error cause: Looping");
                logger.warning("Players playing:");
                for (UUID uuid : game.players.keySet()) {
                    Player p = Bukkit.getPlayer(uuid);
                    logger.warning("> " + uuid + " (" + (p == null ? "OFFLINE" : "ONLINE") + ", " + (p != null && p.getOpenInventory() != null ? "OPEN" : "CLOSED") + ")");
                }
                logger.warning("Other info: 159927");
                ex.printStackTrace();
                logger.warning("---- INFO END ----");
                game.endGame(false, new Player[0]);
            }
        }
    }
}
