/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.ChatColor
 *  org.bukkit.Location
 *  org.bukkit.entity.Player
 *  org.bukkit.event.player.PlayerMoveEvent
 *  org.bukkit.inventory.ItemStack
 *  org.bukkit.map.MapCanvas
 */
package xyz.rodeldev.miniboardgames.ataripack.pong;

import java.awt.Color;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.SplittableRandom;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.map.MapCanvas;
import xyz.rodeldev.miniboardgames.ataripack.pong.PongBall;
import xyz.rodeldev.miniboardgames.ataripack.pong.PongPaddle;
import xyz.rodeldev.miniboardgames.games.map.MapGame;
import xyz.rodeldev.miniboardgames.utils.MaterialFallback;

public class PongGame
extends MapGame {
    Location sl = null;
    boolean gameover = false;
    int playerPoints = 0;
    int botPoints = 0;
    String[][] numbers = new String[][]{{"111", "101", "101", "101", "111"}, {"110", "010", "010", "010", "010"}, {"111", "001", "111", "100", "111"}, {"111", "001", "111", "001", "111"}, {"101", "101", "111", "001", "001"}, {"111", "100", "111", "001", "111"}, {"111", "100", "111", "101", "111"}, {"111", "001", "001", "001", "001"}, {"111", "101", "111", "101", "111"}, {"111", "101", "111", "001", "001"}};
    PongPaddle paddle1 = new PongPaddle();
    PongPaddle paddle2 = new PongPaddle();
    PongBall ball = new PongBall();
    long cooldown = 0L;
    SplittableRandom random = new SplittableRandom();

    @Override
    public void onGameStart() {
        Location location = this.player.getLocation().getBlock().getLocation();
        this.sl = new Location(location.getWorld(), (double)location.getBlockX() + 0.5, (double)location.getBlockY(), (double)location.getBlockZ() + 0.5, 0.0f, 45.0f);
        this.player.teleport(this.sl);
        this.createInstance(120, 50, this.paddle1);
        this.createInstance(8, 50, this.paddle2);
        this.createInstance(50, 50, this.ball);
        this.ball.xdir = this.random.nextBoolean() ? 1.0f : -1.0f;
        this.ball.ydir = this.random.nextBoolean() ? 1.0f : -1.0f;
        this.setClearColor(Color.BLACK);
        this.setDrawColor(Color.WHITE);
    }

    @Override
    public void onPlayerMoveEvent(PlayerMoveEvent playerMoveEvent) {
        super.onPlayerMoveEvent(playerMoveEvent);
        playerMoveEvent.getPlayer().teleport(this.sl);
    }

    @Override
    public void draw(MapCanvas mapCanvas, Player player) {
        int n;
        if (this.cooldown == 0L) {
            this.cooldown = System.currentTimeMillis();
        }
        if (System.currentTimeMillis() - this.cooldown > 200L) {
            this.paddle2.yy = this.ball.y;
            this.cooldown = System.currentTimeMillis();
        }
        this.paddle1.ydir = this.vInput;
        this.clear();
        this.drawNumber(50, 4, this.botPoints);
        this.drawNumber(70, 4, this.playerPoints);
        for (n = 0; n < this.getSize(); ++n) {
            this.drawPixel(n, 0);
            this.drawPixel(n, 1);
            this.drawPixel(n, 126);
            this.drawPixel(n, 127);
        }
        for (n = 2; n < this.getSize(); n += 4) {
            this.drawPixel(62, n);
            this.drawPixel(62, n + 1);
            this.drawPixel(63, n);
            this.drawPixel(63, n + 1);
        }
        this.drawObjects();
    }

    public void drawNumber(int n, int n2, int n3) {
        int n4 = n;
        for (int i = 0; i < this.numbers[n3].length; ++i) {
            for (char c : this.numbers[n3][i].toCharArray()) {
                if (c == '1') {
                    this.setDrawColor(Color.WHITE);
                    this.drawPixel(n, n2);
                    this.drawPixel(n, n2 + 1);
                }
                ++n;
                if (c == '1') {
                    this.drawPixel(n, n2);
                    this.drawPixel(n, n2 + 1);
                }
                ++n;
            }
            n = n4;
            n2 += 2;
        }
        this.setDrawColor(Color.WHITE);
    }

    @Override
    public ItemStack getItemIcon() {
        return new ItemStack(MaterialFallback.WHITE_WOOL.material());
    }

    @Override
    public int getMaxPlayers() {
        return 1;
    }

    @Override
    public int getMinPlayers() {
        return 1;
    }

    @Override
    public ChatColor getMinigameNameColor() {
        return ChatColor.WHITE;
    }

    @Override
    public String getName() {
        return "Pong";
    }

    @Override
    public String getShortName() {
        return "pong";
    }

    public void reset() {
        if (this.playerPoints == 10 || this.botPoints == 10) {
            this.gameover = true;
            this.incrementStat(this.player.getUniqueId(), this.playerPoints == 10 ? "wins" : "lose", 1);
            if (this.playerPoints == 10) {
                this.endGame(true, this.player);
            } else {
                this.endGame(true, new Player[0]);
            }
            this.sendTitleAll(this.playerPoints == 10 ? this.getStringNode("title.win", new String[0]) : this.getStringNode("title.lose", new String[0]), this.getStringNode("title.sub", "{bot}:" + this.botPoints, "{you}:" + this.playerPoints));
        }
    }

    @Override
    public HashMap<String, Object> registerConfigNodes(HashMap<String, Object> hashMap) {
        hashMap.put("title.win", "&aYou win!");
        hashMap.put("title.lose", "&cYou lose!");
        hashMap.put("title.sub", "&7{bot}-{you}");
        return hashMap;
    }

    @Override
    public LinkedHashMap<String, String> registerDBStats(LinkedHashMap<String, String> linkedHashMap) {
        linkedHashMap.put("wins", "INT(10)");
        linkedHashMap.put("lose", "INT(10)");
        linkedHashMap.put("pongs", "INT(10)");
        return linkedHashMap;
    }

    @Override
    public String getGameInstructions() {
        return "There is a crazy bouncing ball#Use your paddle to send it out#The first to lose the ball 10 times lose";
    }
}

