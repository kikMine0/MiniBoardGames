/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.Bukkit
 *  org.bukkit.ChatColor
 *  org.bukkit.Location
 *  org.bukkit.Material
 *  org.bukkit.entity.Player
 *  org.bukkit.event.player.AsyncPlayerChatEvent
 *  org.bukkit.inventory.ItemStack
 *  org.bukkit.map.MapCanvas
 *  org.bukkit.map.MapFont
 *  org.bukkit.map.MinecraftFont
 *  org.bukkit.plugin.Plugin
 */
package xyz.rodeldev.miniboardgames.games.map.defaultgames.sudoku;

import java.awt.Color;
import java.util.HashMap;
import java.util.LinkedHashMap;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.map.MapCanvas;
import org.bukkit.map.MapFont;
import org.bukkit.map.MinecraftFont;
import org.bukkit.plugin.Plugin;
import xyz.rodeldev.miniboardgames.MBG;
import xyz.rodeldev.miniboardgames.configuration.ConfigurationManager;
import xyz.rodeldev.miniboardgames.games.map.MapGame;
import xyz.rodeldev.miniboardgames.games.map.defaultgames.sudoku.SudokuLogic;
import xyz.rodeldev.miniboardgames.utils.ChronoAPI;
import xyz.rodeldev.miniboardgames.utils.Helper;

public class Sudoku
extends MapGame {
    int selectedX = 0;
    int selectedY = 0;
    float yaw;
    float spawnYaw;
    Location lastLocation;
    boolean[][] staticNumbers = new boolean[9][9];
    boolean[][] errorMatrix = new boolean[9][9];
    SudokuLogic logic;
    ChronoAPI chrono;
    String[] abc = new String[]{"A", "B", "C", "D", "E", "F", "G", "H", "I"};

    @Override
    public void onGameStart() {
        this.setClearColor(Color.WHITE);
        this.lastLocation = this.player.getLocation();
        this.spawnYaw = this.player.getLocation().getYaw();
        this.sendChatMessageAll(this.getStringNode("start", new String[0]));
        this.chrono = new ChronoAPI();
        this.chrono.start();
        this.logic = new SudokuLogic(this.getConfigNode("clues", Integer.class));
        for (int i = 0; i < 9; ++i) {
            for (int j = 0; j < 9; ++j) {
                if (this.logic.matrix[i][j] == 0) continue;
                this.staticNumbers[i][j] = true;
            }
        }
    }

    public void test() {
        int n;
        int n2;
        int n3;
        boolean bl = false;
        for (n3 = 0; n3 < 9; ++n3) {
            for (n2 = 0; n2 < 9; ++n2) {
                this.errorMatrix[n2][n3] = false;
            }
        }
        for (n3 = 0; n3 < 9; ++n3) {
            for (n2 = 0; n2 < 9; ++n2) {
                for (n = 0; n < 9; ++n) {
                    if (n2 == n || this.logic.matrix[n2][n3] != this.logic.matrix[n][n3]) continue;
                    this.errorMatrix[n2][n3] = true;
                    this.errorMatrix[n][n3] = true;
                    bl = true;
                }
            }
        }
        for (n3 = 0; n3 < 9; ++n3) {
            for (n2 = 0; n2 < 9; ++n2) {
                for (n = 0; n < 9; ++n) {
                    if (n2 == n || this.logic.matrix[n3][n2] != this.logic.matrix[n3][n]) continue;
                    this.errorMatrix[n3][n2] = true;
                    this.errorMatrix[n3][n] = true;
                    bl = true;
                }
            }
        }
        for (n3 = 0; n3 < 3; ++n3) {
            for (n2 = 0; n2 < 3; ++n2) {
                for (n = n3 * 3; n < n3 * 3 + 3; ++n) {
                    for (int i = n2 * 3; i < n2 * 3 + 3; ++i) {
                        for (int j = n3 * 3; j < n3 * 3 + 3; ++j) {
                            for (int k = n2 * 3; k < n2 * 3 + 3; ++k) {
                                if (n == j || i == k || this.logic.matrix[n][i] != this.logic.matrix[j][k]) continue;
                                this.errorMatrix[n][i] = true;
                                this.errorMatrix[j][k] = true;
                                bl = true;
                            }
                        }
                    }
                }
            }
        }
        if (!bl) {
            for (n3 = 0; n3 < 9; ++n3) {
                for (n2 = 0; n2 < 9; ++n2) {
                    if (this.logic.matrix[n2][n3] != 0) continue;
                    bl = true;
                }
            }
        }
        if (!bl) {
            Helper.spawnFirework(this.player.getLocation(), 5);
            long l = this.getOnlinePlayerStat(this.player.getUniqueId(), "record");
            long l2 = this.chrono.getSpendedTime();
            if (l2 < l || l < 1L) {
                this.sendChatMessageAll(Helper.format(ConfigurationManager.getConfigNode("mbg.recordnew", String.class), "{old}:" + (double)l / 1000.0 + "s", "{new}:" + (double)l2 / 1000.0 + "s"));
                LinkedHashMap<String, Object> linkedHashMap = new LinkedHashMap<String, Object>();
                linkedHashMap.put("record", l2);
                MBG.getDataBaseManager().updateValues(this.getDBName(), this.player.getUniqueId(), linkedHashMap);
            }
            this.incrementStat(this.player.getUniqueId(), "completed", 1);
            if (this.getConfigNode("broadcast.enabled", Boolean.class).booleanValue()) {
                this.sendChatBroadcast(this.getStringNodeFixed("broadcast.msg", "{time}::" + this.chrono.getReadableTime(), "{player}::" + this.player.getName()));
            }
            this.sendTitleAll(ChatColor.translateAlternateColorCodes((char)'&', (String)this.getStringNode("win.title", new String[0])), this.getStringNodeFixed("win.subtitle", "{time}::" + this.chrono.getReadableTime()));
            this.endGame(true, this.player);
        }
    }

    public void move(Location location, Location location2) {
        float relYaw = ((location2.getYaw() - this.spawnYaw) % 360.0f + 540.0f) % 360.0f - 180.0f;
        this.selectedX = Helper.clamp((int)Math.floor(Helper.map(relYaw, -30.0f, 30.0f, 0.0f, 9.0f)), 0, 8);
    }

    @Override
    public void onChatEvent(AsyncPlayerChatEvent asyncPlayerChatEvent) {
        String string = asyncPlayerChatEvent.getMessage();
        try {
            int n = Integer.valueOf(string);
            if (n < 0 || n > 9) {
                throw new NumberFormatException();
            }
            if (!this.staticNumbers[this.selectedX][this.selectedY]) {
                asyncPlayerChatEvent.setCancelled(true);
                int n2 = this.selectedX;
                int n3 = this.selectedY;
                Bukkit.getServer().getScheduler().runTask((Plugin)MBG.getInstance(), () -> {
                    this.logic.matrix[n][n2] = n;
                    this.test();
                });
            }
        }
        catch (NumberFormatException numberFormatException) {
            this.sendChatMessageAll(this.getStringNode("invalidNumber", new String[0]));
        }
    }

    @Override
    public void draw(MapCanvas mapCanvas, Player player) {
        int n;
        int n2;
        this.selectedY = Helper.clamp((int)Math.floor(Helper.map(player.getLocation().getPitch(), 90.0f, 40.0f, 9.0f, 0.0f)), 0, 8);
        this.move(this.lastLocation, player.getLocation());
        this.lastLocation = player.getLocation();
        this.clear();
        for (n2 = 0; n2 < 9; ++n2) {
            for (n = 0; n < 9; ++n) {
                int n3;
                if ((n2 + n & 1) == 0) {
                    this.setDrawColor(Color.LIGHT_GRAY);
                } else {
                    this.setDrawColor(Color.WHITE);
                }
                this.drawRect(n2 * 12 + 4 + 6, n * 12 + 4 + 6, 12, 12, true);
                if (this.selectedX == n2 && this.selectedY == n) {
                    this.setDrawColor(Color.YELLOW);
                    this.drawRect(n2 * 12 + 4 + 6, n * 12 + 4 + 6, 12, 12, false);
                }
                this.setDrawColor(Color.GRAY);
                if (this.errorMatrix[n2][n]) {
                    this.setDrawColor(Color.RED);
                    if (this.staticNumbers[n2][n]) {
                        this.setDrawColor(Color.RED.darker());
                    }
                } else if (this.staticNumbers[n2][n]) {
                    this.setDrawColor(Color.BLACK);
                } else {
                    this.setDrawColor(Color.GRAY);
                }
                if ((n3 = this.logic.matrix[n2][n]) == 0) continue;
                this.drawText(n2 * 12 + 3 + 4 + 6, n * 12 + 2 + 4 + 6, (MapFont)MinecraftFont.Font, String.valueOf(n3), false);
            }
        }
        for (n2 = 0; n2 < 3; ++n2) {
            for (n = 0; n < 3; ++n) {
                this.setDrawColor(Color.BLACK);
                this.drawRect(10 + n2 * 12 * 3, 10 + n * 12 * 3, 36, 36, false);
            }
        }
        this.setDrawColor(Color.BLACK);
        this.drawText(0, 0, (MapFont)MinecraftFont.Font, this.chrono.getReadableTime(), false);
    }

    @Override
    public ItemStack getItemIcon() {
        return new ItemStack(Material.PAPER);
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
        return ChatColor.RED;
    }

    @Override
    public String getName() {
        return "Sudoku";
    }

    @Override
    public String getShortName() {
        return "sudoku";
    }

    @Override
    public HashMap<String, Object> registerConfigNodes(HashMap<String, Object> hashMap) {
        hashMap.put("win.title", "&a&dCongratulations");
        hashMap.put("win.subtitle", "&7You complete the sudoku in &6{time}!");
        hashMap.put("broadcast.msg", "&4{player} win a sudoku in &6{time}!");
        hashMap.put("broadcast.enabled", true);
        hashMap.put("start", "&6Move the camera to selected a cell and write in the chat the number you want to write to 0 to remove!");
        hashMap.put("invalidNumber", "&cInvalid number, please select a number 1-9 or 0 to remove");
        hashMap.put("clues", 31);
        return hashMap;
    }

    @Override
    public LinkedHashMap<String, String> registerDBStats(LinkedHashMap<String, String> linkedHashMap) {
        linkedHashMap.put("completed", "INT(10)");
        linkedHashMap.put("record", "BIGINT(32)");
        return linkedHashMap;
    }

    @Override
    public String getGameInstructions() {
        return "Fill the entire board with numbers#Cannot be repeated#on same vertical/horizontal#line or in the same 3x3 box";
    }
}

