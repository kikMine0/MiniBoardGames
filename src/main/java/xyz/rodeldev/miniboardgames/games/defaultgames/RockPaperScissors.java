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
package xyz.rodeldev.miniboardgames.games.defaultgames;

import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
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

public class RockPaperScissors
extends InventoryGame {
    private List<Integer> notFillSlots = Arrays.asList(10, 12, 13, 14, 16, 22);
    private HashMap<UUID, Integer> selection = new HashMap();
    private UUID[] player;
    private TimerAPI timer = new TimerAPI(20000L);
    public static final int NONE = 0;
    public static final int ROCK = 12;
    public static final int PAPER = 13;
    public static final int SCISSORS = 14;

    @Override
    public void onGameStart() {
        this.player = this.players.keySet().toArray(new UUID[0]);
        this.selection.put(this.player[0], 0);
        this.selection.put(this.player[1], 0);
        for (int i = 0; i < this.getGUISize(); ++i) {
            if (this.notFillSlots.contains(i)) continue;
            this.sendToAllClients(MaterialFallback.BLACK_STAINED_GLASS_PANE.createItem(0, 1, "&0"), i);
        }
        this.sendToAllClients(Helper.headizer(this.player[0], MaterialFallback.PLAYER_HEAD.createItem(0, 1, "&6" + Bukkit.getPlayer((UUID)this.player[0]).getName())), 10);
        this.sendToAllClients(Helper.headizer(this.player[1], MaterialFallback.PLAYER_HEAD.createItem(0, 1, "&6" + Bukkit.getPlayer((UUID)this.player[1]).getName())), 16);
        this.sendToAllClients(this.createItem(Material.COBBLESTONE, 0, 1, "&7&l" + this.getType(12)), 12);
        this.sendToAllClients(this.createItem(Material.PAPER, 0, 1, "&f&l" + this.getType(13)), 13);
        this.sendToAllClients(this.createItem(Material.SHEARS, 0, 1, "&6&l" + this.getType(14)), 14);
        this.timer.start();
    }

    @Override
    public void onPlayerClickOnGUI(InventoryClickEvent inventoryClickEvent) {
        if ((inventoryClickEvent.getSlot() == 12 || inventoryClickEvent.getSlot() == 13 || inventoryClickEvent.getSlot() == 14) && this.selection.get(inventoryClickEvent.getWhoClicked().getUniqueId()) == 0) {
            this.sendItem(inventoryClickEvent.getWhoClicked().getUniqueId(), Helper.glowItem(true, inventoryClickEvent.getCurrentItem()), inventoryClickEvent.getSlot());
            this.selection.put(inventoryClickEvent.getWhoClicked().getUniqueId(), inventoryClickEvent.getSlot());
            SoundHelper soundHelper = null;
            switch (inventoryClickEvent.getCurrentItem().getType()) {
                case COBBLESTONE: {
                    soundHelper = SoundHelper.BLOCK_STONE_BREAK;
                    break;
                }
                case PAPER: {
                    soundHelper = SoundHelper.BLOCK_CLOTH_BREAK;
                    break;
                }
                case SHEARS: {
                    soundHelper = SoundHelper.ENTITY_SHEEP_SHEAR;
                    break;
                }
            }
            this.playSound(inventoryClickEvent.getWhoClicked().getUniqueId(), soundHelper, 1.0f, 1.0f);
            if (this.allSelect()) {
                this.end();
            }
        }
        inventoryClickEvent.setCancelled(true);
    }

    @Override
    public void loop() {
        this.sendToAllClients(this.timer.getItemTimer(), 22);
        if (this.timer.isFinished()) {
            this.end();
        }
    }

    public boolean allSelect() {
        for (Map.Entry<UUID, Integer> entry : this.selection.entrySet()) {
            if (entry.getValue() != 0) continue;
            return false;
        }
        return true;
    }

    public void end() {
        UUID uUID = null;
        int n = this.selection.get(this.player[0]);
        int n2 = this.selection.get(this.player[1]);
        int n3 = 0;
        int n4 = 0;
        int[] nArray = new int[]{12, 13, 14};
        for (Map.Entry<UUID, Integer> entry : this.selection.entrySet()) {
            if (entry.getValue() != 0) continue;
            this.selection.put(entry.getKey(), nArray[new Random().nextInt(nArray.length)]);
        }
        if (n == n2) {
            uUID = null;
        } else if (this.canBeat(n, n2)) {
            uUID = this.player[0];
            n3 = n;
            n4 = n2;
        } else if (this.canBeat(n2, n)) {
            uUID = this.player[1];
            n3 = n2;
            n4 = n;
        }
        block6: for (UUID uUID2 : this.player) {
            switch (this.selection.get(uUID2)) {
                case 12: {
                    this.incrementStat(uUID2, "rock", 1);
                    continue block6;
                }
                case 13: {
                    this.incrementStat(uUID2, "paper", 1);
                    continue block6;
                }
                case 14: {
                    this.incrementStat(uUID2, "scissors", 1);
                }
            }
        }
        if (uUID != null) {
            Helper.spawnFirework(Bukkit.getPlayer((UUID)uUID).getLocation(), 5);
            this.incrementStat(uUID, "wins", 1);
            this.incrementStat(this.player[0] == uUID ? this.player[1] : this.player[0], "lose", 1);
            this.sendTitleAll(this.getStringNode("win.win.title", "{player}:" + Bukkit.getPlayer((UUID)uUID).getName()), this.getStringNode("win.win.sub", "{type1}:" + this.getType(n3), "{type2}:" + this.getType(n4)));
            this.endGame(true, Bukkit.getPlayer((UUID)uUID));
        } else {
            this.incrementStat(this.player[0], "lose", 1);
            this.incrementStat(this.player[1], "lose", 1);
            this.sendTitleAll(this.getStringNode("win.tie.title", new String[0]), this.getStringNode("win.tie.sub", new String[0]));
            this.endGame(true, new Player[0]);
        }
        for (UUID uUID2 : this.player) {
            this.sendChatMessageAll(this.getStringNode("selection", "{player}:" + Bukkit.getPlayer((UUID)uUID2).getName(), "{type}:" + this.getType(this.selection.get(uUID2))));
        }
    }

    public String getType(int n) {
        switch (n) {
            case 12: {
                return this.getStringNode("type.rock", new String[0]);
            }
            case 13: {
                return this.getStringNode("type.paper", new String[0]);
            }
            case 14: {
                return this.getStringNode("type.scissors", new String[0]);
            }
        }
        return "null";
    }

    public boolean canBeat(int n, int n2) {
        if (n == 12 && n2 == 14) {
            return true;
        }
        if (n == 14 && n2 == 13) {
            return true;
        }
        return n == 13 && n2 == 12;
    }

    @Override
    public HashMap<String, Object> registerConfigNodes(HashMap<String, Object> hashMap) {
        hashMap.put("selection", "{player} select {type}");
        hashMap.put("type.rock", "Rock");
        hashMap.put("type.paper", "Paper");
        hashMap.put("type.scissors", "Scissors");
        hashMap.put("win.win.title", "&c&l{player} wins!");
        hashMap.put("win.win.sub", "&6{type1} beats {type2}");
        hashMap.put("win.tie.title", "&c&lTie");
        hashMap.put("win.tie.sub", "&6The selections are the same");
        return hashMap;
    }

    @Override
    public int getMaxPlayers() {
        return 2;
    }

    @Override
    public int getMinPlayers() {
        return 2;
    }

    @Override
    public ChatColor getMinigameNameColor() {
        return ChatColor.GRAY;
    }

    @Override
    public int getGUISize() {
        return 27;
    }

    @Override
    public String getName() {
        return "RockPaperScissors";
    }

    @Override
    public LinkedHashMap<String, String> registerDBStats(LinkedHashMap<String, String> linkedHashMap) {
        linkedHashMap.put("rock", "INT(10)");
        linkedHashMap.put("paper", "INT(10)");
        linkedHashMap.put("scissors", "INT(10)");
        linkedHashMap.put("wins", "INT(10)");
        linkedHashMap.put("lose", "INT(10)");
        return linkedHashMap;
    }

    @Override
    public ItemStack getItemIcon() {
        return new ItemStack(Material.COBBLESTONE);
    }

    @Override
    public String getGameInstructions() {
        return "You and the other player#select one of the 3 selections#paper beats rock#rock beats scissors#scissors beats paper#tie if the both select the same";
    }

    @Override
    public String getShortName() {
        return "rps";
    }
}

