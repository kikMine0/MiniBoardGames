/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.ChatColor
 *  org.bukkit.Location
 *  org.bukkit.Material
 *  org.bukkit.entity.Player
 *  org.bukkit.event.player.PlayerMoveEvent
 *  org.bukkit.inventory.ItemStack
 *  org.bukkit.map.MapCanvas
 *  org.bukkit.map.MapFont
 *  org.bukkit.map.MinecraftFont
 */
package xyz.rodeldev.miniboardgames.games.defaultgames.G2048;

import java.awt.Color;
import java.util.HashMap;
import java.util.LinkedHashMap;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.map.MapCanvas;
import org.bukkit.map.MapFont;
import org.bukkit.map.MinecraftFont;
import xyz.rodeldev.miniboardgames.configuration.ConfigurationManager;
import xyz.rodeldev.miniboardgames.games.defaultgames.G2048.ColorSchema2048;
import xyz.rodeldev.miniboardgames.games.defaultgames.G2048.Logic2048;
import xyz.rodeldev.miniboardgames.games.map.MapGame;
import xyz.rodeldev.miniboardgames.utils.ColorTransition;
import xyz.rodeldev.miniboardgames.utils.Helper;
import xyz.rodeldev.miniboardgames.utils.SoundHelper;

public class Game2048
extends MapGame {
    Location sl = null;
    long cooldown = System.currentTimeMillis();
    Logic2048 logic = new Logic2048();
    boolean gameOver = false;
    ColorTransition t = new ColorTransition();

    @Override
    public void onGameStart() {
        this.logic.init(() -> this.end(true), () -> this.end(false), n -> SoundHelper.playSound(this.player, this.sl.clone().add(0.0, 2.0, 0.0), SoundHelper.BLOCK_NOTE_PLING, 1.0f, this.scaleBetween(n.intValue(), 0.0f, 2.0f, 2.0f, 2048.0f)));
        this.setClearColor(new Color(13484468));
        Location location = this.player.getLocation().getBlock().getLocation();
        this.sl = new Location(location.getWorld(), (double)location.getBlockX() + 0.5, (double)location.getBlockY(), (double)location.getBlockZ() + 0.5, 0.0f, 45.0f);
        this.player.teleport(this.sl);
    }

    public void end(boolean bl) {
        this.incrementStat(this.player.getUniqueId(), "points", this.logic.score);
        int n = this.getOnlinePlayerStat(this.player.getUniqueId(), "best");
        if (this.logic.score > n) {
            this.incrementStat(this.player.getUniqueId(), "best", this.logic.score - n);
            this.sendChatMessageAll(Helper.format(ConfigurationManager.getConfigNode("mbg.recordnew", String.class), "{old}:" + n, "{new}:" + this.logic.score));
        }
        if (bl) {
            this.incrementStat(this.player.getUniqueId(), "wins", 1);
            this.sendTitleAll(this.getStringNode("broadcast.msg", "{player}:" + this.player.getDisplayName()), "");
            Helper.spawnFirework(this.player.getLocation(), 10);
        }
        this.endGame(true, new Player[0]);
    }

    public float scaleBetween(float f, float f2, float f3, float f4, float f5) {
        return (f3 - f2) * (f - f4) / (f5 - f4) + f2;
    }

    @Override
    public void draw(MapCanvas mapCanvas, Player player) {
        this.clear();
        for (int i = 0; i < this.logic.matrix.length; ++i) {
            for (int j = 0; j < this.logic.matrix[i].length; ++j) {
                this.drawTile(i, j);
            }
        }
        this.setDrawColor(Color.BLACK);
        this.drawText(0, 0, (MapFont)MinecraftFont.Font, this.getStringNode("score", "{score}:" + this.logic.score), true);
    }

    @Override
    public void onPlayerMoveEvent(PlayerMoveEvent playerMoveEvent) {
        if (this.gameOver) {
            return;
        }
        Location location = playerMoveEvent.getFrom();
        Location location2 = playerMoveEvent.getTo();
        int n = location.getBlockX();
        int n2 = location2.getBlockX();
        int n3 = location.getBlockZ();
        int n4 = location2.getBlockZ();
        if (n != n2) {
            if (n - n2 < 0) {
                this.logic.move(Logic2048.Direction2048.LEFT);
            } else {
                this.logic.move(Logic2048.Direction2048.RIGHT);
            }
        } else if (n3 != n4) {
            if (n3 - n4 < 0) {
                this.logic.move(Logic2048.Direction2048.UP);
            } else {
                this.logic.move(Logic2048.Direction2048.DOWN);
            }
        }
        if (n != n2 || n3 != n4) {
            playerMoveEvent.getPlayer().teleport(this.sl);
        }
    }

    public void drawTile(int n, int n2) {
        int n3 = n2 * 32;
        int n4 = n * 32;
        int n5 = this.logic.checkValue(n, n2);
        if (n5 != 0) {
            this.setDrawColor(new Color(ColorSchema2048.valueOf((String)new StringBuilder().append((String)"N").append((int)n5).toString()).bc));
            this.drawRectangle(n3, n4, n3 + 32, n4 + 32, true);
            String string = String.valueOf(n5);
            this.setDrawColor(new Color(ColorSchema2048.valueOf((String)new StringBuilder().append((String)"N").append((int)n5).toString()).tc));
            this.drawText(n3 + 16 - Game2048.getFontWidth(string) / 2, n4 + 12, (MapFont)MinecraftFont.Font, string, false);
        }
        this.setDrawColor(new Color(12299680));
        this.drawRectangle(n3, n4, n3 + 32, n4 + 32, false);
        this.drawPoint(n3 + 1, n4 + 1);
        this.drawPoint(n3 + 30, n4 + 30);
        this.drawPoint(n3 + 30, n4 + 1);
        this.drawPoint(n3 + 1, n4 + 30);
    }

    @Override
    public String getName() {
        return "Game2048";
    }

    @Override
    public int getMinPlayers() {
        return 1;
    }

    @Override
    public int getMaxPlayers() {
        return 1;
    }

    @Override
    public ItemStack getItemIcon() {
        return new ItemStack(Material.BOOKSHELF);
    }

    @Override
    public ChatColor getMinigameNameColor() {
        return ChatColor.GOLD;
    }

    @Override
    public LinkedHashMap<String, String> registerDBStats(LinkedHashMap<String, String> linkedHashMap) {
        linkedHashMap.put("wins", "INT(10)");
        linkedHashMap.put("points", "INT(10)");
        linkedHashMap.put("best", "INT(10)");
        return linkedHashMap;
    }

    @Override
    public HashMap<String, Object> registerConfigNodes(HashMap<String, Object> hashMap) {
        hashMap.put("score", "Score: &l{score}");
        hashMap.put("win", "You win");
        hashMap.put("broadcast.enabled", true);
        hashMap.put("broadcast.msg", "&6{player}&2 win 2048");
        return hashMap;
    }

    @Override
    public String getShortName() {
        return "2048";
    }

    @Override
    public String getGameInstructions() {
        return "Merge two same tiles to multiply it#And try to get 2048";
    }
}

