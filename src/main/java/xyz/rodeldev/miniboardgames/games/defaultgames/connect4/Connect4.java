/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.Bukkit
 *  org.bukkit.ChatColor
 *  org.bukkit.Material
 *  org.bukkit.entity.Player
 *  org.bukkit.event.inventory.InventoryClickEvent
 *  org.bukkit.event.inventory.InventoryCloseEvent
 *  org.bukkit.inventory.ItemStack
 */
package xyz.rodeldev.miniboardgames.games.defaultgames.connect4;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.ItemStack;
import xyz.rodeldev.miniboardgames.games.InventoryGame;
import xyz.rodeldev.miniboardgames.games.defaultgames.connect4.FallingToken;
import xyz.rodeldev.miniboardgames.utils.Helper;
import xyz.rodeldev.miniboardgames.utils.MaterialFallback;
import xyz.rodeldev.miniboardgames.utils.SoundHelper;
import xyz.rodeldev.miniboardgames.utils.TimerAPI;

public class Connect4
extends InventoryGame {
    private static final int HLINE = 1;
    private static final int VLINE = 2;
    private static final int DLINE = 3;
    private UUID red = null;
    private UUID yellow = null;
    private List<Integer> special = new ArrayList<Integer>();
    private TimerAPI timer = new TimerAPI(30000L);
    private FallingToken currentFallingToken = null;
    private long lastDown = 0L;
    private boolean turnFall = false;
    private int turn = 0;

    public Connect4() {
        for (int i = 0; i < this.getHeight(); ++i) {
            this.special.add(i * 9 + 7);
            this.special.add(i * 9 + 8);
        }
    }

    @Override
    public void onGameStart() {
        int n;
        for (Map.Entry entry : this.players.entrySet()) {
            if (this.red == null) {
                this.red = (UUID)entry.getKey();
                continue;
            }
            this.yellow = (UUID)entry.getKey();
        }
        for (n = 0; n < this.getGUISize(); ++n) {
            if (this.special.contains(n)) continue;
            this.sendToAllClients(this.getNewCover(), n);
        }
        for (n = 0; n < this.getHeight(); ++n) {
            this.sendToAllClients(this.getCover(), n * 9 + 7);
        }
        this.setPlayer(this.red, 8);
        this.setPlayer(this.yellow, 44);
        this.timer.start();
        this.fTurn();
    }

    @Override
    public void loop() {
        block7: {
            int n;
            if (this.currentFallingToken != null && System.currentTimeMillis() - this.lastDown > 50L) {
                if (this.currentFallingToken.draw(this, true)) {
                    this.lastDown = System.currentTimeMillis();
                } else {
                    this.lastDown = System.currentTimeMillis();
                    this.currentFallingToken = null;
                    Map.Entry<Integer, Integer> entry = this.test();
                    int n2 = entry.getKey();
                    if (n2 == -1) {
                        this.nextTurn();
                    } else {
                        this.end(entry);
                    }
                    if (this.turnFall) {
                        this.turnFall = false;
                        return;
                    }
                }
            }
            this.sendToAllClients(this.timer.getItemTimer(), 26);
            this.sendToAllClients(this.timer.getItemTimer(), 35);
            if (!this.timer.isFinished() || this.turnFall || this.currentFallingToken != null || this.isFull()) break block7;
            while (!MaterialFallback.LIGHT_BLUE_STAINED_GLASS_PANE.compare(this.getItem(this.red, n = Helper.random.nextInt(0, 10)))) {
            }
            FallingToken fallingToken = new FallingToken();
            fallingToken.x = this.getSlot(n).getX();
            fallingToken.y = this.getSlot(n).getY();
            fallingToken.stack = this.getTurn().equals(this.red) ? MaterialFallback.RED_STAINED_GLASS_PANE.createItem(0, 1, this.getStringNode("discs.red", new String[0])) : MaterialFallback.YELLOW_STAINED_GLASS_PANE.createItem(0, 1, this.getStringNode("discs.yellow", new String[0]));
            this.currentFallingToken = fallingToken;
            this.lastDown = System.currentTimeMillis();
            this.currentFallingToken.draw(this, false);
            this.turnFall = true;
        }
    }

    public void fTurn() {
        Iterator iterator = this.players.keySet().iterator();
        while (iterator.hasNext()) {
            UUID uUID = (UUID)iterator.next();
            this.setInventoryTitle(uUID, uUID.equals(this.getTurn()) ? this.getStringNode("title.your", new String[0]) : this.getStringNode("title.other", "{player}:" + Bukkit.getPlayer((UUID)this.getTurn()).getName()));
        }
    }

    @Override
    public void onPlayerClickOnGUI(InventoryClickEvent inventoryClickEvent) {
        int n;
        if (!this.special.contains(inventoryClickEvent.getSlot()) && inventoryClickEvent.getWhoClicked().getUniqueId().equals(this.getTurn()) && this.getItem(inventoryClickEvent.getWhoClicked().getUniqueId(), inventoryClickEvent.getSlot()).equals((Object)this.getNewCover()) && this.currentFallingToken == null && (n = this.getUpperSlotTP(inventoryClickEvent.getSlot())) != -1) {
            this.incrementStat(inventoryClickEvent.getWhoClicked().getUniqueId(), "discsPlaced", 1);
            FallingToken fallingToken = new FallingToken();
            fallingToken.x = this.getSlot(inventoryClickEvent.getSlot()).getX();
            fallingToken.y = this.getSlot(inventoryClickEvent.getSlot()).getY();
            fallingToken.stack = inventoryClickEvent.getWhoClicked().getUniqueId().equals(this.red) ? MaterialFallback.RED_STAINED_GLASS_PANE.createItem(0, 1, this.getStringNode("discs.red", new String[0])) : MaterialFallback.YELLOW_STAINED_GLASS_PANE.createItem(0, 1, this.getStringNode("discs.yellow", new String[0]));
            this.currentFallingToken = fallingToken;
            this.lastDown = System.currentTimeMillis();
            this.currentFallingToken.draw(this, false);
        }
        inventoryClickEvent.setCancelled(true);
    }

    public void nextTurn() {
        this.turn = this.turn == 0 ? 1 : 0;
        this.setPlayer(this.red, 8);
        this.setPlayer(this.yellow, 44);
        for (Map.Entry entry : this.players.entrySet()) {
            this.playSound((UUID)entry.getKey(), SoundHelper.ENTITY_ARROW_HIT_PLAYER, 1.0f, ((UUID)entry.getKey()).equals(this.getTurn()) ? 0.0f : 1.0f);
        }
        this.timer.start();
        this.fTurn();
    }

    public void end(Map.Entry<Integer, Integer> entry) {
        Player player;
        UUID uUID = entry.getKey() == -5 ? null : (entry.getKey() == 14 ? this.red : this.yellow);
        Player player2 = player = uUID == null ? null : Bukkit.getPlayer(uUID);
        if (entry.getKey() == -5) {
            this.sendTitleAll(this.getStringNode("win.tie.title", new String[0]), this.getStringNode("win.tie.sub", new String[0]));
        } else {
            switch (entry.getValue()) {
                case 1: {
                    this.incrementStat(uUID, "horizontalWins", 1);
                    break;
                }
                case 2: {
                    this.incrementStat(uUID, "verticalWins", 1);
                    break;
                }
                case 3: {
                    this.incrementStat(uUID, "diagonalWins", 1);
                }
            }
            this.incrementStat(uUID, "wins", 1);
            this.incrementStat(entry.getKey() == 14 ? this.yellow : this.red, "lose", 1);
            this.sendTitleAll(this.getStringNode("win.title", "{player}:" + player.getName()), this.getStringNode("win.sub", "{line}:" + this.getLine(entry.getValue())));
            Helper.spawnFirework(player.getLocation(), 5);
        }
        this.sendChatMessageAll(this.getStringNode("see", new String[0]));
        for (Map.Entry entry2 : this.players.entrySet()) {
            String string = entry2.getKey() == this.red ? "&c" : "&e";
            this.sendChatMessageAll("&6" + Bukkit.getPlayer((UUID)((UUID)entry2.getKey())).getName() + " = " + string + "\u25a0");
        }
        for (int i = 0; i < 46; i += 9) {
            String row;
            row = "";
            for (int j = 0; j < 7; ++j) {
                String string = "&3";
                ItemStack cellItem = this.getItem(this.red, i + j);
                if (MaterialFallback.RED_STAINED_GLASS_PANE.compare(cellItem)) {
                    string = "&c";
                } else if (MaterialFallback.YELLOW_STAINED_GLASS_PANE.compare(cellItem)) {
                    string = "&e";
                }
                row = row + string + "\u25a0";
            }
            this.sendChatMessageAll(row);
        }
        if (player != null) {
            this.endGame(true, player);
        } else {
            this.endGame(true, new Player[0]);
        }
    }

    @Override
    public void onPlayerCloseGUI(InventoryCloseEvent inventoryCloseEvent) {
        UUID playerUUID = inventoryCloseEvent.getPlayer().getUniqueId();
        if (inventoryCloseEvent.getInventory() != this.players.get(playerUUID)) {
            return;
        }
        UUID uUID = playerUUID.equals(this.red) ? this.yellow : this.red;
        String string = "";
        Player player = this.getBPlayer(uUID);
        string = player == null ? "Unknown" : player.getName();
        this.sendTitleAll(this.getStringNode("win.title", "{player}:" + string), this.getCloseMessage()[1]);
        this.incrementStat(inventoryCloseEvent.getPlayer().getUniqueId(), "lose", 1);
        this.incrementStat(uUID, "wins", 1);
        this.endGame(true, player);
    }

    public String getLine(int n) {
        switch (n) {
            case 1: {
                return this.getStringNode("win.horizontal", new String[0]);
            }
            case 2: {
                return this.getStringNode("win.vertical", new String[0]);
            }
            case 3: {
                return this.getStringNode("win.diagonal", new String[0]);
            }
        }
        return "";
    }

    public boolean isFull() {
        for (int i = 0; i < this.getGUISize(); ++i) {
            if (this.special.contains(i) || !MaterialFallback.LIGHT_BLUE_STAINED_GLASS_PANE.compare(this.getItem(this.red, i))) continue;
            return false;
        }
        return true;
    }

    public Map.Entry<Integer, Integer> test() {
        int n;
        int n2;
        int n3;
        for (n3 = 0; n3 < 25; ++n3) {
            if (this.special.contains(n3) || (n2 = this.testVertical(n3)) == -1) continue;
            final int capturedN2 = n2;
            return new Map.Entry<Integer, Integer>(){

                @Override
                public Integer setValue(Integer n) {
                    return null;
                }

                @Override
                public Integer getValue() {
                    return 2;
                }

                @Override
                public Integer getKey() {
                    return capturedN2;
                }
            };
        }
        for (n3 = 0; n3 < 19; n3 += 9) {
            for (n2 = 0; n2 < 4; ++n2) {
                n = this.diagonalLR(n3 + n2);
                if (n == -1) continue;
                final int capturedN = n;
                return new Map.Entry<Integer, Integer>(){

                    @Override
                    public Integer setValue(Integer n2) {
                        return null;
                    }

                    @Override
                    public Integer getValue() {
                        return 3;
                    }

                    @Override
                    public Integer getKey() {
                        return capturedN;
                    }
                };
            }
        }
        for (n3 = 0; n3 < 27; n3 += 9) {
            for (n2 = 0; n2 < 4; ++n2) {
                n = this.diagonalRL(n3 + n2 + 3);
                if (n == -1) continue;
                final int capturedN3 = n;
                return new Map.Entry<Integer, Integer>(){

                    @Override
                    public Integer setValue(Integer n2) {
                        return null;
                    }

                    @Override
                    public Integer getValue() {
                        return 3;
                    }

                    @Override
                    public Integer getKey() {
                        return capturedN3;
                    }
                };
            }
        }
        for (n3 = 0; n3 < 46; n3 += 9) {
            for (n2 = 0; n2 < 4; ++n2) {
                n = this.testHorizontal(n3 + n2);
                if (n == -1) continue;
                final int capturedN4 = n;
                return new Map.Entry<Integer, Integer>(){

                    @Override
                    public Integer setValue(Integer n2) {
                        return null;
                    }

                    @Override
                    public Integer getValue() {
                        return 1;
                    }

                    @Override
                    public Integer getKey() {
                        return capturedN4;
                    }
                };
            }
        }
        boolean bl = this.isFull();
        return new Map.Entry<Integer, Integer>(){
            final /* synthetic */ boolean val$ffull;
            {
                this.val$ffull = bl;
            }

            @Override
            public Integer setValue(Integer n) {
                return null;
            }

            @Override
            public Integer getValue() {
                return -1;
            }

            @Override
            public Integer getKey() {
                return this.val$ffull ? -5 : -1;
            }
        };
    }

    public int getTokenId(ItemStack itemStack) {
        if (MaterialFallback.RED_STAINED_GLASS_PANE.compare(itemStack)) {
            return 14;
        }
        if (MaterialFallback.YELLOW_STAINED_GLASS_PANE.compare(itemStack)) {
            return 4;
        }
        return -1;
    }

    public int testVertical(int n) {
        ItemStack itemStack = null;
        for (int i = n; i < n + 28; i += 9) {
            if (i == n) {
                itemStack = this.getItem(this.red, i);
                continue;
            }
            if (this.getItem(this.red, i).equals((Object)itemStack)) continue;
            return -1;
        }
        return this.getTokenId(itemStack);
    }

    public int testHorizontal(int n) {
        ItemStack itemStack = null;
        for (int i = n; i < n + 4; ++i) {
            if (i == n) {
                itemStack = this.getItem(this.red, i);
                continue;
            }
            if (this.getItem(this.red, i).equals((Object)itemStack)) continue;
            return -1;
        }
        return this.getTokenId(itemStack);
    }

    public int diagonalLR(int n) {
        ItemStack itemStack = null;
        for (int i = 0; i < 4; ++i) {
            if (n + 10 * i == n) {
                itemStack = this.getItem(this.red, n + 10 * i);
                continue;
            }
            if (this.getItem(this.red, n + 10 * i).equals((Object)itemStack)) continue;
            return -1;
        }
        return this.getTokenId(itemStack);
    }

    public int diagonalRL(int n) {
        ItemStack itemStack = null;
        for (int i = 0; i < 4; ++i) {
            if (n + 8 * i == n) {
                itemStack = this.getItem(this.red, n + 8 * i);
                continue;
            }
            if (this.getItem(this.red, n + 8 * i).equals((Object)itemStack)) continue;
            return -1;
        }
        return this.getTokenId(itemStack);
    }

    public int getUpperSlot(int n) {
        int n2;
        for (n2 = n; n2 >= 0; n2 -= 9) {
        }
        return n2 < 0 ? n2 + 9 : n2;
    }

    public int getUpperSlotTP(int n) {
        int n2;
        for (n2 = n; n2 < 45; n2 += 9) {
        }
        boolean bl = false;
        while (!bl || n2 < 0) {
            if (n2 >= 0 && this.getItem(this.red, n2).equals((Object)this.getNewCover())) {
                bl = true;
                continue;
            }
            n2 -= 9;
        }
        return bl ? n2 : -1;
    }

    public void setPlayer(UUID uUID, int n) {
        String string = uUID.equals(this.red) ? this.getStringNode("discs.red", new String[0]) : this.getStringNode("discs.yellow", new String[0]);
        this.sendToAllClients(Helper.headizer(uUID, MaterialFallback.PLAYER_HEAD.createItem(0, 1, "&6" + Bukkit.getPlayer((UUID)uUID).getName() + " " + string)), n);
        if (uUID.equals(this.red)) {
            this.sendToAllClients(Helper.glowItem(uUID.equals(this.getTurn()), MaterialFallback.RED_STAINED_GLASS_PANE.createItem(0, 1, uUID.equals(this.getTurn()) ? this.getStringNode("turn", "{disc}:" + string) : string)), n + 9);
        } else {
            this.sendToAllClients(Helper.glowItem(uUID.equals(this.getTurn()), MaterialFallback.YELLOW_STAINED_GLASS_PANE.createItem(0, 1, uUID.equals(this.getTurn()) ? this.getStringNode("turn", "{disc}:" + string) : string)), n + 9);
        }
    }

    public UUID getTurn() {
        return this.turn == 0 ? this.red : this.yellow;
    }

    public ItemStack getNewCover() {
        return MaterialFallback.LIGHT_BLUE_STAINED_GLASS_PANE.createItem(0, 1, "&0");
    }

    @Override
    public String getName() {
        return "Connect4";
    }

    @Override
    public int getMinPlayers() {
        return 2;
    }

    @Override
    public int getMaxPlayers() {
        return 2;
    }

    @Override
    public ChatColor getMinigameNameColor() {
        return ChatColor.WHITE;
    }

    @Override
    public int getGUISize() {
        return 54;
    }

    @Override
    public HashMap<String, Object> registerConfigNodes(HashMap<String, Object> hashMap) {
        hashMap.put("see", "&aSee how the game end!");
        hashMap.put("win.title", "&a&l{player} wins!");
        hashMap.put("win.sub", "&6It's connect 4 in {line} line!");
        hashMap.put("win.vertical", "vertical");
        hashMap.put("win.horizontal", "horizontal");
        hashMap.put("win.diagonal", "diagonal");
        hashMap.put("win.tie.title", "&6&lTie");
        hashMap.put("win.tie.sub", "&c&lThe board is full and nobody connected 4!");
        hashMap.put("discs.red", "&cRed disc");
        hashMap.put("discs.yellow", "&eYellow disc");
        hashMap.put("turn", "&a{disc} turn!");
        hashMap.put("title.other", "&cConnect4: &a{player}&c turn");
        hashMap.put("title.your", "&cConnect4: &aYour turn");
        return hashMap;
    }

    @Override
    public LinkedHashMap<String, String> registerDBStats(LinkedHashMap<String, String> linkedHashMap) {
        linkedHashMap.put("wins", "INT(10)");
        linkedHashMap.put("lose", "INT(10)");
        linkedHashMap.put("diagonalWins", "INT(10)");
        linkedHashMap.put("horizontalWins", "INT(10)");
        linkedHashMap.put("verticalWins", "INT(10)");
        linkedHashMap.put("discsPlaced", "INT(10)");
        return linkedHashMap;
    }

    @Override
    public ItemStack getItemIcon() {
        return new ItemStack(Material.SAND);
    }

    @Override
    public String getGameInstructions() {
        return "It's like TicTacToe but the objetive is make 4#And the discs fall down when you place it";
    }

    @Override
    public String getShortName() {
        return "connect4";
    }
}

