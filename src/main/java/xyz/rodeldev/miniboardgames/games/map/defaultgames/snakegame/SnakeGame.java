/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.Bukkit
 *  org.bukkit.ChatColor
 *  org.bukkit.Location
 *  org.bukkit.entity.Player
 *  org.bukkit.event.player.PlayerMoveEvent
 *  org.bukkit.inventory.ItemStack
 *  org.bukkit.map.MapCanvas
 *  org.bukkit.map.MapFont
 *  org.bukkit.map.MinecraftFont
 *  org.bukkit.plugin.Plugin
 */
package xyz.rodeldev.miniboardgames.games.map.defaultgames.snakegame;

import java.awt.Color;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.LinkedHashMap;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.map.MapCanvas;
import org.bukkit.map.MapFont;
import org.bukkit.map.MinecraftFont;
import org.bukkit.plugin.Plugin;
import xyz.rodeldev.miniboardgames.MBG;
import xyz.rodeldev.miniboardgames.configuration.ConfigurationManager;
import xyz.rodeldev.miniboardgames.games.map.MapGame;
import xyz.rodeldev.miniboardgames.utils.Helper;
import xyz.rodeldev.miniboardgames.utils.MaterialFallback;
import xyz.rodeldev.miniboardgames.utils.SoundHelper;
import xyz.rodeldev.miniboardgames.utils.Vector2;

public class SnakeGame
extends MapGame {
    Deque<Vector2> tail = new ArrayDeque<Vector2>();
    Vector2 head = new Vector2(16, 16);
    Vector2 direction = new Vector2(1, 0);
    Vector2 food = new Vector2(-3, -3);
    long lastUpdate = System.currentTimeMillis();
    Location sl = null;
    boolean over = false;
    int bestScore;

    @Override
    public void onPlayerMoveEvent(PlayerMoveEvent playerMoveEvent) {
        Location location = playerMoveEvent.getFrom();
        Location location2 = playerMoveEvent.getTo();
        double d = location.getX();
        double d2 = location2.getX();
        double d3 = location.getZ();
        double d4 = location2.getZ();
        if (d != d2) {
            if (d - d2 < 0.0) {
                this.setDirection(Vector2.LEFT);
            } else {
                this.setDirection(Vector2.RIGHT);
            }
        } else if (d3 != d4) {
            if (d3 - d4 < 0.0) {
                this.setDirection(Vector2.UP);
            } else {
                this.setDirection(Vector2.DOWN);
            }
        }
        if (d != d2 || d3 != d4) {
            playerMoveEvent.getPlayer().teleport(this.sl);
        }
    }

    private void setDirection(Vector2 vector2) {
        if (!this.direction.equals(vector2.mult(-1))) {
            this.direction = vector2;
        }
    }

    @Override
    public void onGameStart() {
        Location location = this.player.getLocation();
        this.sl = new Location(location.getWorld(), (double)location.getBlockX() + 0.5, (double)location.getBlockY(), (double)location.getBlockZ() + 0.5, 0.0f, 45.0f);
        this.player.teleport(this.sl);
        this.tail.addLast(new Vector2(16, 16));
        this.tail.addLast(new Vector2(15, 16));
        this.tail.addLast(new Vector2(14, 16));
        this.setClearColor(Color.BLACK);
        this.food();
    }

    public void food() {
        int n = Helper.randomRange(1, 30);
        int n2 = Helper.randomRange(1, 30);
        this.food.setX(n);
        this.food.setY(n2);
    }

    @Override
    public void draw(MapCanvas mapCanvas, Player player) {
        this.clear();
        if (this.over) {
            this.drawTextCentered(this.getSize() / 2, this.getSize() / 2 - 10, (MapFont)MinecraftFont.Font, this.getStringNode("die", new String[0]), true);
            this.drawTextCentered(this.getSize() / 2, this.getSize() / 2 + 10, (MapFont)MinecraftFont.Font, this.getStringNode("score", "{score}:" + this.tail.size()), true);
            this.drawTextCentered(this.getSize() / 2, this.getSize() / 2 + 20, (MapFont)MinecraftFont.Font, this.getStringNode("best", "{score}:" + this.bestScore), true);
            return;
        }
        this.setDrawColor(Color.GREEN);
        for (Vector2 vector2 : this.tail) {
            int n = vector2.getX() * 4;
            int n2 = vector2.getY() * 4;
            this.drawRectangle(n, n2, n + 4, n2 + 4, true);
        }
        this.setDrawColor(Color.RED);
        int n = this.food.getX() * 4;
        int n3 = this.food.getY() * 4;
        this.drawPixel(n, n3);
        this.drawPixel(n + 1, n3);
        this.drawPixel(n + 1, n3 + 1);
        this.drawRectangle(n, n3, n + 4, n3 + 4, true);
        if (System.currentTimeMillis() - this.lastUpdate > 75L && !this.over) {
            this.lastUpdate = System.currentTimeMillis();
            this.update();
        }
    }

    public void update() {
        this.head = this.head.add(this.direction);
        this.head.setX(Math.floorMod(this.head.getX(), 32));
        this.head.setY(Math.floorMod(this.head.getY(), 32));
        if (this.tail.contains(this.head)) {
            this.record();
            this.over = true;
            SoundHelper.playSound(this.player, SoundHelper.ENTITY_GENERIC_EXPLODE, 1.0f, 1.0f);
            return;
        }
        this.tail.addFirst(this.head);
        if (this.food.equals(this.head)) {
            this.food();
            SoundHelper.playSound(this.player, SoundHelper.BLOCK_NOTE_PLING, 1.0f, 1.0f);
            return;
        }
        this.tail.removeLast();
    }

    public void record() {
        this.bestScore = this.getOnlinePlayerStat(this.player.getUniqueId(), "record");
        if (this.tail.size() > this.bestScore) {
            this.sendChatMessageAll(Helper.format(ConfigurationManager.getConfigNode("mbg.recordnew", String.class), "{old}:" + this.bestScore, "{new}:" + this.tail.size()));
            this.setRecord(this.player.getUniqueId(), this.tail.size());
            Helper.spawnFirework(this.player.getLocation(), 3);
            this.bestScore = this.tail.size();
            this.pushStatsToDB();
        }
        Helper.useGameMetrics(this.getProgramName());
        Helper.spawnFirework(this.player.getLocation(), 3);
        Bukkit.getScheduler().runTaskLater((Plugin)MBG.getInstance(), () -> this.endGame(false, new Player[0]), 100L);
    }

    @Override
    public String getName() {
        return "SnakeGame";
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
        return new ItemStack(MaterialFallback.MUSIC_DISC_CAT.material());
    }

    @Override
    public ChatColor getMinigameNameColor() {
        return ChatColor.DARK_GREEN;
    }

    @Override
    public String getShortName() {
        return "snake";
    }

    @Override
    public String getGameInstructions() {
        return "Eat the more food you can without eat yourself";
    }

    @Override
    public HashMap<String, Object> registerConfigNodes(HashMap<String, Object> hashMap) {
        hashMap.put("die", "You died drop to close");
        hashMap.put("score", "Score: {score}");
        hashMap.put("best", "Best: {score}");
        return hashMap;
    }

    @Override
    public LinkedHashMap<String, String> registerDBStats(LinkedHashMap<String, String> linkedHashMap) {
        linkedHashMap.put("record", "INT(10)");
        return linkedHashMap;
    }
}

