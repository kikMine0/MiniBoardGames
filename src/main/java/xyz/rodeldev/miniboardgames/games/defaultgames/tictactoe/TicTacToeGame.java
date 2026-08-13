/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.Bukkit
 *  org.bukkit.ChatColor
 *  org.bukkit.Material
 *  org.bukkit.entity.Player
 *  org.bukkit.event.inventory.InventoryClickEvent
 *  org.bukkit.inventory.ItemStack
 */
package xyz.rodeldev.miniboardgames.games.defaultgames.tictactoe;

import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.UUID;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;
import xyz.rodeldev.miniboardgames.games.InventoryGame;
import xyz.rodeldev.miniboardgames.utils.Helper;
import xyz.rodeldev.miniboardgames.utils.MaterialFallback;
import xyz.rodeldev.miniboardgames.utils.SoundHelper;
import xyz.rodeldev.miniboardgames.utils.TimerAPI;

public class TicTacToeGame
extends InventoryGame {
    private static final int HLINE = 1;
    private static final int VLINE = 2;
    private static final int DLINE = 3;
    private int winc = -1;
    private TimerAPI timer = new TimerAPI(30000L);
    private boolean AI = false;
    private int[][] slots = new int[][]{{3, 4, 5}, {12, 13, 14}, {21, 22, 23}};
    private int[][] board = new int[3][3];
    private int turn = 0;
    private UUID[] p = new UUID[2];

    @Override
    public void onGameStart() {
        this.AI = this.players.size() == 1;
        int n = 0;
        Iterator iterator = this.players.keySet().iterator();
        while (iterator.hasNext()) {
            UUID uUID;
            this.p[n] = uUID = (UUID)iterator.next();
            ++n;
        }
        this.turn = 1;
        this.nextTurn();
        this.fillAll(this.getCover());
        for (int i = 0; i < this.slots.length; ++i) {
            for (int j = 0; j < this.slots[i].length; ++j) {
                this.sendToAllClients(this.getCoverT(), this.slots[i][j]);
            }
        }
        this.sendToAllClients(Helper.headizer(this.p[0], MaterialFallback.PLAYER_HEAD.createItem(0, 1, Bukkit.getPlayer((UUID)this.p[0]).getDisplayName())), 16);
        if (this.AI) {
            this.sendToAllClients(this.createItem(Material.DISPENSER, 0, 1, this.getStringNode("bot", new String[0])), 17);
        } else {
            this.sendToAllClients(Helper.headizer(this.p[1], MaterialFallback.PLAYER_HEAD.createItem(0, 1, Bukkit.getPlayer((UUID)this.p[1]).getDisplayName())), 17);
        }
        String string = Bukkit.getPlayer((UUID)this.p[this.turn]).getDisplayName();
        this.sendToAllClients(this.getCover(), this.turn == 1 ? 25 : 26);
        this.sendToAllClients(this.createItem(Material.EMERALD, 0, 1, this.getStringNode("turn", "{player}:" + string)), this.turn == 0 ? 25 : 26);
    }

    @Override
    public void onPlayerClickOnGUI(InventoryClickEvent inventoryClickEvent) {
        int[] nArray = this.getFromSlot(inventoryClickEvent.getSlot());
        if (nArray[0] != -1 && (this.turn != 1 || !this.AI) && this.p[this.turn].equals(inventoryClickEvent.getWhoClicked().getUniqueId()) && this.board[nArray[0]][nArray[1]] == 0) {
            this.setCell(nArray[0], nArray[1], this.AI ? 2 : (this.turn == 0 ? 1 : 2));
            this.incrementStat(inventoryClickEvent.getWhoClicked().getUniqueId(), "skullsPlaced", 1);
            this.nextTurn();
        }
    }

    public void nextTurn() {
        int n = this.test();
        this.timer.start();
        if (n == -1) {
            UUID uUID;
            this.playSoundToAll(SoundHelper.BLOCK_NOTE_PLING, 1.0f, 1.0f);
            this.turn = this.turn == 0 ? 1 : 0;
            String string = "";
            if (this.turn == 1 && this.AI) {
                uUID = UUID.randomUUID();
                string = this.getStringNode("bot", new String[0]);
                this.waitTime(new Runnable(){

                    @Override
                    public void run() {
                        TicTacToeGame.this.autoplay();
                        TicTacToeGame.this.nextTurn();
                    }
                }, 20L);
            } else {
                uUID = this.p[this.turn];
                string = Bukkit.getPlayer((UUID)this.p[this.turn]).getName();
            }
            Iterator iterator = this.players.keySet().iterator();
            while (iterator.hasNext()) {
                UUID uUID2 = (UUID)iterator.next();
                this.setInventoryTitle(uUID2, uUID2.equals(uUID) ? this.getStringNode("title.your", new String[0]) : this.getStringNode("title.other", "{player}:" + string));
            }
            this.sendToAllClients(this.getCover(), this.turn == 1 ? 25 : 26);
            this.sendToAllClients(this.createItem(Material.EMERALD, 0, 1, this.getStringNode("turn", "{player}:" + string)), this.turn == 0 ? 25 : 26);
        } else if (n == 0) {
            this.incrementStat(this.p[0], this.AI ? "botTies" : "ties", 1);
            if (!this.AI) {
                this.incrementStat(this.p[1], "ties", 1);
            }
            this.sendTitleAll(this.getStringNode("win.tie.title", new String[0]), this.getStringNode("win.tie.sub", new String[0]));
            this.playSoundToAll(SoundHelper.BLOCK_NOTE_PLING, 1.0f, 0.0f);
            String string = Bukkit.getPlayer((UUID)this.p[0]).getDisplayName();
            String string2 = this.AI ? this.getStringNode("bot", new String[0]) : Bukkit.getPlayer((UUID)this.p[1]).getDisplayName();
            this.sendChatMessageAll("&c\u2588&a: &6" + string);
            this.sendChatMessageAll("&a\u2588&a: &6" + string2);
            this.sendChatMessageAll("");
            this.print("&c\u2588", "&a\u2588");
            this.endGame(true, new Player[0]);
        } else if (n == 1 || n == 2) {
            String string = "";
            Player player = null;
            if (n == 1) {
                if (this.AI) {
                    string = this.getStringNode("bot", new String[0]);
                    this.incrementStat(this.p[0], "botWins", 1);
                } else {
                    player = Bukkit.getPlayer((UUID)this.p[0]);
                    string = player.getDisplayName();
                    this.incrementStat(this.p[0], "wins", 1);
                    this.incrementStat(this.p[1], "lose", 1);
                    Helper.spawnFirework(Bukkit.getPlayer((UUID)this.p[0]).getLocation(), 3);
                }
            } else if (n == 2) {
                if (this.AI) {
                    string = Bukkit.getPlayer((UUID)this.p[0]).getDisplayName();
                    this.incrementStat(this.p[0], "botLoses", 1);
                } else {
                    player = Bukkit.getPlayer((UUID)this.p[1]);
                    string = player.getDisplayName();
                    this.incrementStat(this.p[0], "lose", 1);
                    this.incrementStat(this.p[1], "wins", 1);
                    Helper.spawnFirework(Bukkit.getPlayer((UUID)this.p[1]).getLocation(), 3);
                }
            }
            String string3 = "";
            switch (this.winc) {
                case 1: {
                    string3 = "win.horizontal";
                    break;
                }
                case 2: {
                    string3 = "win.vertical";
                    break;
                }
                case 3: {
                    string3 = "win.diagonal";
                    break;
                }
                default: {
                    string3 = "???";
                }
            }
            this.sendTitleAll(this.getStringNode("win.win.title", "{player}:" + string), this.getStringNode("win.win.sub", "{line}:" + this.getStringNode(string3, new String[0])));
            String string4 = Bukkit.getPlayer((UUID)this.p[0]).getDisplayName();
            String string5 = this.AI ? this.getStringNode("bot", new String[0]) : Bukkit.getPlayer((UUID)this.p[1]).getDisplayName();
            this.sendChatMessageAll("&c\u2588&a: &6" + string4);
            this.sendChatMessageAll("&a\u2588&a: &6" + string5);
            this.sendChatMessageAll("");
            this.print("&c\u2588", "&a\u2588");
            this.endGame(true, player);
        }
    }

    public ItemStack getCoverT() {
        return MaterialFallback.GRAY_STAINED_GLASS_PANE.createItem(0, 1, "");
    }

    @Override
    public void loop() {
        if (this.timer.isFinished()) {
            this.nextTurn();
            this.timer.start();
        }
        if (this.turn == 1 && this.AI) {
            return;
        }
        this.sendToAllClients(this.timer.getItemTimer(), 18);
    }

    public int[] getFromSlot(int n) {
        for (int i = 0; i < this.slots.length; ++i) {
            for (int j = 0; j < this.slots[i].length; ++j) {
                if (this.slots[i][j] != n) continue;
                return new int[]{i, j};
            }
        }
        return new int[]{-1, -1};
    }

    public void autoplay() {
        int n = this.countTurn(1);
        if (n != 0) {
            boolean bl = false;
            if (!bl) {
                bl = this.completeRow(0, 1);
            }
            if (!bl) {
                bl = this.completeRow(1, 1);
            }
            if (!bl) {
                bl = this.completeRow(2, 1);
            }
            if (!bl) {
                bl = this.completeColumn(0, 1);
            }
            if (!bl) {
                bl = this.completeColumn(1, 1);
            }
            if (!bl) {
                bl = this.completeColumn(2, 1);
            }
            if (!bl) {
                bl = this.completeDiagonal(1, 1);
            }
            if (!bl) {
                bl = this.completeDiagonal(-1, 1);
            }
            if (!bl) {
                bl = this.completeRow(0, 2);
            }
            if (!bl) {
                bl = this.completeRow(1, 2);
            }
            if (!bl) {
                bl = this.completeRow(2, 2);
            }
            if (!bl) {
                bl = this.completeColumn(0, 2);
            }
            if (!bl) {
                bl = this.completeColumn(1, 2);
            }
            if (!bl) {
                bl = this.completeColumn(2, 2);
            }
            if (!bl) {
                bl = this.completeDiagonal(1, 2);
            }
            if (!bl) {
                bl = this.completeDiagonal(-1, 2);
            }
            if (!bl) {
                this.randomMove();
            }
        } else {
            this.randomMove();
        }
    }

    public void print(String string, String string2) {
        for (int[] nArray : this.board) {
            String string3 = "";
            for (int n : nArray) {
                string3 = n == 1 ? string3 + string : (n == 2 ? string3 + string2 : string3 + "&8\u2588");
            }
            this.sendChatMessageAll(string3);
        }
    }

    public void randomMove() {
        if (this.countTurn(0) != 0) {
            boolean bl = false;
            int n = 0;
            int n2 = 0;
            while (!bl) {
                n = Helper.random.nextInt(3);
                if (this.board[n][n2 = Helper.random.nextInt(3)] != 0) continue;
                bl = true;
            }
            this.setCell(n, n2, 1);
        }
    }

    public int test() {
        if (this.countTurn(0) != 0) {
            for (int n : new int[]{1, 2}) {
                for (int n2 : new int[]{0, 1, 2}) {
                    if (this.checkRow(n2, n) == 3) {
                        this.winc = 1;
                        return n;
                    }
                    if (this.checkColumn(n2, n) != 3) continue;
                    this.winc = 2;
                    return n;
                }
                for (int n2 : new int[]{1, -1}) {
                    if (this.checkDiagonal(n2, n) != 3) continue;
                    this.winc = 3;
                    return n;
                }
            }
        } else {
            return 0;
        }
        return -1;
    }

    public void setCell(int n, int n2, int n3) {
        this.board[n][n2] = n3;
        ItemStack itemStack = null;
        if (n3 == 0) {
            itemStack = this.getCoverT();
        } else if (n3 == 1) {
            itemStack = this.AI ? this.createItem(Material.DISPENSER, 0, 1, this.getStringNode("bot", new String[0])) : Helper.headizer(this.p[0], MaterialFallback.PLAYER_HEAD.createItem(0, 1, "&6" + Bukkit.getPlayer((UUID)this.p[0]).getDisplayName()));
        } else if (n3 == 2) {
            itemStack = Helper.headizer(this.p[this.AI ? 0 : 1], MaterialFallback.PLAYER_HEAD.createItem(0, 1, "&6" + Bukkit.getPlayer((UUID)this.p[this.AI ? 0 : 1]).getDisplayName()));
        }
        this.sendToAllClients(itemStack, this.slots[n][n2]);
    }

    public void clearCell(int n, int n2) {
        this.board[n2][n] = 0;
    }

    public int countTurn(int n) {
        int n2 = 0;
        int[][] nArray = this.board;
        int n3 = nArray.length;
        for (int i = 0; i < n3; ++i) {
            int[] nArray2;
            for (int n4 : nArray2 = nArray[i]) {
                if (n4 != n) continue;
                ++n2;
            }
        }
        return n2;
    }

    public int checkRow(int n, int n2) {
        int n3 = 0;
        for (int i = 0; i < 3; ++i) {
            if (this.board[n][i] != n2) continue;
            ++n3;
        }
        return n3;
    }

    public int checkColumn(int n, int n2) {
        int n3 = 0;
        for (int i = 0; i < 3; ++i) {
            if (this.board[i][n] != n2) continue;
            ++n3;
        }
        return n3;
    }

    public int checkDiagonal(int n, int n2) {
        int n3 = 0;
        if (this.board[1 + n][0] == n2) {
            ++n3;
        }
        if (this.board[1][1] == n2) {
            ++n3;
        }
        if (this.board[1 - n][2] == n2) {
            ++n3;
        }
        return n3;
    }

    public boolean completeRow(int n, int n2) {
        if (this.checkRow(n, n2) == 2) {
            for (int i = 0; i < 3; ++i) {
                if (this.board[n][i] != 0) continue;
                this.setCell(n, i, 1);
                return true;
            }
        }
        return false;
    }

    public boolean completeColumn(int n, int n2) {
        if (this.checkColumn(n, n2) == 2) {
            for (int i = 0; i < 3; ++i) {
                if (this.board[i][n] != 0) continue;
                this.setCell(i, n, 1);
                return true;
            }
        }
        return false;
    }

    public boolean completeDiagonal(int n, int n2) {
        if (this.checkDiagonal(n, n2) == 2) {
            if (this.board[1][1] == 0) {
                this.setCell(1, 1, 1);
                return true;
            }
            if (this.board[1 - n][2] == 0) {
                this.setCell(1 - n, 2, 1);
                return true;
            }
            if (this.board[1 + n][0] == 0) {
                this.setCell(1 + n, 0, 1);
                return true;
            }
        }
        return false;
    }

    @Override
    public HashMap<String, Object> registerConfigNodes(HashMap<String, Object> hashMap) {
        hashMap.put("win.win.title", "&6{player}&a wins!");
        hashMap.put("win.win.sub", "&6With {line} line");
        hashMap.put("win.tie.title", "&c&lTie");
        hashMap.put("win.tie.sub", "&6The board it's full and anyone wins!");
        hashMap.put("win.vertical", "vertical");
        hashMap.put("win.horizontal", "horizontal");
        hashMap.put("win.diagonal", "diagonal");
        hashMap.put("turn", "&6{player}'s&a turn");
        hashMap.put("bot", "&d&lGLaDOS");
        hashMap.put("title.other", "&cTicTacToe: &a{player}&c turn");
        hashMap.put("title.your", "&cTicTacToe: &aYour turn");
        return hashMap;
    }

    @Override
    public LinkedHashMap<String, String> registerDBStats(LinkedHashMap<String, String> linkedHashMap) {
        linkedHashMap.put("diagonalWins", "INT(10)");
        linkedHashMap.put("horizontalWins", "INT(10)");
        linkedHashMap.put("verticalWins", "INT(10)");
        linkedHashMap.put("skullsPlaced", "INT(10)");
        linkedHashMap.put("wins", "INT(10)");
        linkedHashMap.put("lose", "INT(10)");
        linkedHashMap.put("ties", "INT(10)");
        linkedHashMap.put("botWins", "INT(10)");
        linkedHashMap.put("botLoses", "INT(10)");
        linkedHashMap.put("botTies", "INT(10)");
        return linkedHashMap;
    }

    @Override
    public String getGameInstructions() {
        return "In 3x3 board#you and the other player#need place skulls##The first make a line of 3#in diagonal, horizontal, vertical#wins the game";
    }

    @Override
    public String getName() {
        return "TicTacToe";
    }

    @Override
    public int getMinPlayers() {
        return 1;
    }

    @Override
    public int getMaxPlayers() {
        return 2;
    }

    @Override
    public ItemStack getItemIcon() {
        return new ItemStack(Material.STICK);
    }

    @Override
    public ChatColor getMinigameNameColor() {
        return ChatColor.DARK_RED;
    }

    @Override
    public int getGUISize() {
        return 27;
    }

    @Override
    public boolean allowLeave() {
        return false;
    }

    @Override
    public String getShortName() {
        return "tictacto";
    }

    @Override
    public boolean canBePlayedWithAI() {
        return true;
    }
}

