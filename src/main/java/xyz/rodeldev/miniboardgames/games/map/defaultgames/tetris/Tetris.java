/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.ChatColor
 *  org.bukkit.Location
 *  org.bukkit.Material
 *  org.bukkit.entity.Player
 *  org.bukkit.event.block.Action
 *  org.bukkit.event.player.PlayerInteractEvent
 *  org.bukkit.event.player.PlayerMoveEvent
 *  org.bukkit.inventory.ItemStack
 *  org.bukkit.map.MapCanvas
 *  org.bukkit.map.MapFont
 *  org.bukkit.map.MinecraftFont
 */
package xyz.rodeldev.miniboardgames.games.map.defaultgames.tetris;

import java.awt.Color;
import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.LinkedHashMap;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.map.MapCanvas;
import org.bukkit.map.MapFont;
import org.bukkit.map.MinecraftFont;
import xyz.rodeldev.miniboardgames.configuration.ConfigurationManager;
import xyz.rodeldev.miniboardgames.games.map.MapGame;
import xyz.rodeldev.miniboardgames.utils.CompatiblityUtils;
import xyz.rodeldev.miniboardgames.utils.Helper;

public class Tetris
extends MapGame {
    int tile = 6;
    int fieldX = 7;
    int fieldY = 4;
    int fieldW = 10;
    int fieldH = 20;
    int panelX = 70;
    int panelY = 4;
    int panelW = 51;
    int panelH = 120;
    byte[] field = new byte[this.fieldW * this.fieldH];
    byte[] piece = new byte[16];
    byte pieceColor;
    int pieceX = 0;
    int pieceY = 0;
    byte[] hold = new byte[16];
    byte holdColor;
    long lastFallUpdate = 0L;
    long clearTime = 0L;
    double currentG = 1.0;
    ArrayDeque<Integer> clear = new ArrayDeque();
    boolean sneaking = false;
    int lines = 0;
    int score = 0;
    long finish = 0L;
    Location intialLocation;
    static byte[][] tetromino = new byte[5][];
    static byte[] colors = new byte[]{16, -124, 52, 124, 120, 80, 64};
    static byte[] background = new byte[128];

    @Override
    public void onPlayerMoveEvent(PlayerMoveEvent playerMoveEvent) {
        if (playerMoveEvent.getPlayer() != null && playerMoveEvent.getPlayer().getInventory().getItemInMainHand() != null && CompatiblityUtils.getMapId(playerMoveEvent.getPlayer().getInventory().getItemInMainHand()) == this.view.getId()) {
            if (playerMoveEvent.getFrom().getY() < playerMoveEvent.getTo().getY()) {
                this.rotatePiece();
                playerMoveEvent.getPlayer().teleport(this.intialLocation);
            }
            int n = Helper.sign(playerMoveEvent.getFrom().getBlockX() - playerMoveEvent.getTo().getBlockX());
            int n2 = Helper.sign(playerMoveEvent.getFrom().getZ() - playerMoveEvent.getTo().getZ());
            if (n != 0 || n2 != 0) {
                playerMoveEvent.getPlayer().teleport(this.intialLocation);
            }
            if (n != 0 && this.pieceFit(this.pieceX + n, this.pieceY, this.piece)) {
                this.pieceX += n;
            }
            if (n2 == 1) {
                this.currentG = 0.2;
                playerMoveEvent.getPlayer().teleport(this.intialLocation);
            }
        }
    }

    public boolean pieceFit(int n, int n2, byte[] byArray) {
        for (int i = 0; i < byArray.length; ++i) {
            int n3 = n + i % 4;
            int n4 = Math.max(0, n2) + Math.floorDiv(i, 4);
            if (byArray[i] == 0 || n3 >= 0 && n3 < this.fieldW && n4 < this.fieldH && this.field[n4 * this.fieldW + n3] == 0) continue;
            return false;
        }
        return true;
    }

    public void rotatePiece() {
        byte[] byArray = new byte[16];
        for (int i = 0; i < this.piece.length; ++i) {
            int n = i % 4;
            int n2 = Math.floorDiv(i, 4);
            byArray[12 + n2 - n * 4] = this.piece[i];
        }
        if (this.pieceFit(this.pieceX, this.pieceY, byArray)) {
            this.piece = byArray;
        }
    }

    public void bakePiece() {
        for (int i = 0; i < this.piece.length; ++i) {
            int n = i % 4;
            int n2 = Math.floorDiv(i, 4);
            if (this.piece[i] == 0) continue;
            int n3 = (this.pieceY + n2) * this.fieldW + (this.pieceX + n);
            if (n3 < 0) {
                this.finish = System.currentTimeMillis();
                return;
            }
            this.field[n3] = this.pieceColor;
        }
    }

    @Override
    public void onGameStart() {
        Location location = this.player.getLocation();
        this.intialLocation = new Location(location.getWorld(), (double)location.getBlockX() + 0.5, (double)location.getBlockY(), (double)location.getBlockZ() + 0.5, 0.0f, 45.0f);
        this.player.teleport(this.intialLocation);
        this.setPiece();
    }

    @Override
    public void onPlayerInteractEvent(PlayerInteractEvent playerInteractEvent) {
        if (this.clear.isEmpty() && (playerInteractEvent.getAction() == Action.RIGHT_CLICK_BLOCK || playerInteractEvent.getAction() == Action.RIGHT_CLICK_AIR)) {
            int n = Math.max(0, this.pieceY);
            while (this.pieceFit(this.pieceX, n, this.piece)) {
                ++n;
            }
            this.pieceY = n - 1;
        }
    }

    public void setPiece() {
        this.pieceX = 4;
        this.pieceY = -2;
        this.pieceColor = colors[Helper.random.nextInt(colors.length)];
        System.arraycopy(tetromino[Helper.random.nextInt(tetromino.length)], 0, this.piece, 0, 16);
    }

    public void touchdown() {
        int n;
        this.bakePiece();
        this.setPiece();
        this.incrementStat(this.player.getUniqueId(), "piecesPlaced", 1);
        for (n = 0; n < this.fieldW; ++n) {
            if (this.field[n] == 0) continue;
            this.finish = System.currentTimeMillis();
            return;
        }
        n = 1;
        for (int i = this.field.length - 1; i >= 0; --i) {
            if (this.field[i] == 0) {
                n = 0;
            }
            if (i % this.fieldW != 0) continue;
            if (n != 0) {
                this.clear.addFirst(i);
            }
            n = 1;
        }
        if (!this.clear.isEmpty()) {
            this.clearTime = System.currentTimeMillis();
        }
    }

    @Override
    public void draw(MapCanvas mapCanvas, Player player) {
        int n;
        int n2;
        int n3;
        int n4;
        if (this.finish == 0L) {
            if (!this.clear.isEmpty() && System.currentTimeMillis() - this.clearTime > 2000L) {
                Integer n5;
                this.lines += this.clear.size();
                this.incrementStat(player.getUniqueId(), "lines", this.clear.size());
                switch (this.clear.size()) {
                    case 1: {
                        this.score += 40;
                        break;
                    }
                    case 2: {
                        this.score += 100;
                        break;
                    }
                    case 3: {
                        this.score += 300;
                        break;
                    }
                    case 4: {
                        this.score += 1200;
                    }
                }
                while ((n5 = this.clear.pollFirst()) != null) {
                    for (n4 = n5 + 9; n4 >= 0; --n4) {
                        this.field[n4] = n4 - 10 <= 0 ? (byte)0 : this.field[n4 - 10];
                    }
                }
            }
            if ((double)(System.currentTimeMillis() - this.lastFallUpdate) > this.currentG * 1000.0 && this.clear.isEmpty()) {
                this.lastFallUpdate = System.currentTimeMillis();
                this.currentG = 1.0;
                if (this.pieceFit(this.pieceX, this.pieceY + 1, this.piece)) {
                    ++this.pieceY;
                } else {
                    this.touchdown();
                }
            }
        }
        this.setClearColor(Color.WHITE);
        for (n3 = 0; n3 < background.length; ++n3) {
            this.setDrawColor(background[n3]);
            for (n4 = 0; n4 < background.length; ++n4) {
                this.drawPixel(n4, n3);
            }
        }
        if (this.sneaking != player.isSneaking()) {
            this.sneaking = player.isSneaking();
            if (this.sneaking) {
                if (this.holdColor != 0) {
                    if (this.pieceFit(this.pieceX, this.pieceY, this.hold)) {
                        for (n3 = 0; n3 < this.piece.length; ++n3) {
                            n4 = this.piece[n3];
                            this.piece[n3] = this.hold[n3];
                            this.hold[n3] = (byte)n4;
                        }
                        n3 = this.pieceColor;
                        this.pieceColor = this.holdColor;
                        this.holdColor = (byte)n3;
                    }
                } else {
                    System.arraycopy(this.piece, 0, this.hold, 0, 16);
                    this.holdColor = this.pieceColor;
                    this.setPiece();
                }
            }
        }
        this.setDrawColor((byte)25);
        for (n3 = 0; n3 < this.panelW; ++n3) {
            for (n4 = 0; n4 < this.panelH; ++n4) {
                if (n3 >= this.panelW - 2 || n4 >= this.panelH - 2) {
                    this.setDrawColor((byte)24);
                } else if (n3 <= 2 || n4 <= 2) {
                    this.setDrawColor((byte)26);
                } else {
                    this.setDrawColor((byte)25);
                }
                this.drawPixel(this.panelX + n3, this.panelY + n4);
            }
        }
        this.setDrawColor((byte)34);
        this.drawTextCentered(this.panelX + this.panelW / 2, this.panelY + this.panelH / 3, (MapFont)MinecraftFont.Font, this.getStringNode("score", "{score}:" + this.score), true);
        this.drawTextCentered(this.panelX + this.panelW / 2, this.panelY + this.panelH / 2, (MapFont)MinecraftFont.Font, this.getStringNode("lines", "{lines}:" + this.lines), true);
        for (n2 = 0; n2 < this.hold.length; ++n2) {
            n3 = n2 % 4;
            n4 = Math.floorDiv(n2, 4);
            if (this.hold[n2] == 0) continue;
            this.setDrawColor((byte)27);
            this.drawRect(this.panelX + (this.panelW / 2 - this.tile * 2) + n3 * this.tile + 2, this.panelY + 8 + n4 * this.tile + 2, this.tile, this.tile, true);
            this.drawTile(this.panelX + (this.panelW / 2 - this.tile * 2) + n3 * this.tile, this.panelY + 8 + n4 * this.tile, this.holdColor);
        }
        float f = 0.0f;
        if (this.finish != 0L) {
            f = (float)(System.currentTimeMillis() - this.finish) / 2000.0f;
        }
        for (n = 0; n < this.field.length; ++n) {
            n4 = n % this.fieldW;
            n2 = Math.floorDiv(n, this.fieldW);
            if (this.field[n] == 0 || this.finish != 0L) {
                this.drawTile(this.fieldX + n4 * this.tile, this.fieldY + n2 * this.tile, (byte)84);
            } else if (!this.clear.isEmpty() && System.currentTimeMillis() / 300L % 2L == 0L && this.clear.contains(n2 * 10)) {
                this.drawTileBright(this.fieldX + n4 * this.tile, this.fieldY + n2 * this.tile, this.field[n]);
            } else {
                this.drawTile(this.fieldX + n4 * this.tile, this.fieldY + n2 * this.tile, this.field[n]);
            }
            if (this.finish == 0L || !(f > (float)n2 / (float)this.fieldH)) continue;
            this.drawTile(this.fieldX + n4 * this.tile, this.fieldY + n2 * this.tile, (byte)116);
        }
        if ((double)f > 1.3) {
            this.setDrawColor((byte)16);
            this.drawTextCentered(this.fieldX + this.fieldW * this.tile / 2, this.fieldY + this.fieldH * this.tile / 2, (MapFont)MinecraftFont.Font, this.getStringNode("lose", new String[0]), true);
        }
        if (f > 4.0f) {
            this.finish();
            return;
        }
        if (this.finish == 0L) {
            for (n = 0; n < this.piece.length; ++n) {
                n4 = n % 4;
                n2 = Math.floorDiv(n, 4);
                if (this.piece[n] == 0) continue;
                this.drawTile(this.fieldX + (n4 + this.pieceX) * this.tile, this.fieldY + (n2 + this.pieceY) * this.tile, this.pieceColor);
            }
        }
    }

    private void drawTileBright(int n, int n2, byte by) {
        for (int i = 0; i < this.tile; ++i) {
            for (int j = 0; j < this.tile; ++j) {
                if (i == this.tile - 1 || j == this.tile - 1) {
                    this.setDrawColor((byte)(by + 2));
                } else if (i == 0 || j == 0) {
                    this.setDrawColor((byte)(by + 4));
                } else {
                    this.setDrawColor((byte)(by + 2));
                }
                this.drawPixel(n + i, n2 + j);
            }
        }
    }

    private void drawTile(int n, int n2, byte by) {
        for (int i = 0; i < this.tile; ++i) {
            for (int j = 0; j < this.tile; ++j) {
                if (i == this.tile - 1 || j == this.tile - 1) {
                    this.setDrawColor(by);
                } else if (i == 0 || j == 0) {
                    this.setDrawColor((byte)(by + 2));
                } else {
                    this.setDrawColor((byte)(by + 1));
                }
                this.drawPixel(n + i, n2 + j);
            }
        }
    }

    public void finish() {
        int n = this.getOnlinePlayerStat(this.player.getUniqueId(), "record");
        if (this.score > n) {
            this.sendChatMessageAll(Helper.format(ConfigurationManager.getConfigNode("mbg.recordnew", String.class), "{old}:" + this.score, "{new}:" + n));
            this.setRecord(this.player.getUniqueId(), n);
            Helper.spawnFirework(this.player.getLocation(), 3);
            n = this.score;
            this.pushStatsToDB();
        }
        Helper.useGameMetrics(this.getProgramName());
        Helper.spawnFirework(this.player.getLocation(), 3);
        this.endGame(false, new Player[0]);
    }

    @Override
    public HashMap<String, Object> registerConfigNodes(HashMap<String, Object> hashMap) {
        hashMap.put("lose", "Tetris overflow!");
        hashMap.put("score", "Score: {score}");
        hashMap.put("lines", "Lines: {lines}");
        return super.registerConfigNodes(hashMap);
    }

    @Override
    public LinkedHashMap<String, String> registerDBStats(LinkedHashMap<String, String> linkedHashMap) {
        linkedHashMap.put("record", "INT(10)");
        linkedHashMap.put("lines", "INT(10)");
        linkedHashMap.put("piecesPlaced", "INT(10)");
        return linkedHashMap;
    }

    @Override
    public String getGameInstructions() {
        return "Move: A & D#Rotate: Space#Soft Drop: S#Hard Drop: Right Click#Hold: Shift";
    }

    @Override
    public ItemStack getItemIcon() {
        return new ItemStack(Material.CHEST);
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
        return ChatColor.BLUE;
    }

    @Override
    public String getName() {
        return "Tetris";
    }

    @Override
    public String getShortName() {
        return "tetris";
    }

    static {
        for (int i = 0; i < background.length; ++i) {
            double d = (double)i / 128.0;
            Tetris.background[i] = Tetris.matchColor(new Color(0, (int)Math.floor(186.0 * d), (int)Math.floor(186.0 + 69.0 * d)));
        }
        Tetris.tetromino[0] = new byte[]{0, 0, 0, 0, 1, 1, 1, 1, 0, 0, 0, 0, 0, 0, 0, 0};
        Tetris.tetromino[1] = new byte[]{0, 0, 0, 0, 1, 1, 1, 0, 0, 1, 0, 0, 0, 0, 0, 0};
        Tetris.tetromino[2] = new byte[]{0, 0, 0, 0, 1, 1, 1, 0, 1, 0, 0, 0, 0, 0, 0, 0};
        Tetris.tetromino[3] = new byte[]{0, 0, 0, 0, 1, 1, 0, 0, 0, 1, 1, 0, 0, 0, 0, 0};
        Tetris.tetromino[4] = new byte[]{0, 0, 0, 0, 0, 1, 1, 0, 0, 1, 1, 0, 0, 0, 0, 0};
    }
}

