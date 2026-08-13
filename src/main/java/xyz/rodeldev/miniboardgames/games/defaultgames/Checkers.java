/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.Bukkit
 *  org.bukkit.ChatColor
 *  org.bukkit.Material
 *  org.bukkit.event.inventory.InventoryClickEvent
 *  org.bukkit.inventory.ItemStack
 */
package xyz.rodeldev.miniboardgames.games.defaultgames;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.SplittableRandom;
import java.util.UUID;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;
import xyz.rodeldev.miniboardgames.configuration.ConfigurationManager;
import xyz.rodeldev.miniboardgames.games.InventoryGame;
import xyz.rodeldev.miniboardgames.utils.ChronoAPI;
import xyz.rodeldev.miniboardgames.utils.Helper;
import xyz.rodeldev.miniboardgames.utils.MaterialFallback;
import xyz.rodeldev.miniboardgames.utils.SoundHelper;

public class Checkers
extends InventoryGame {
    HashMap<Integer, Integer> boardI = new HashMap();
    UUID[] p = new UUID[0];
    int turn = 0;
    int[] initTokens = new int[]{45, 37, 47, 39, 49, 41};
    int[] blank = new int[]{6, 8, 15, 17, 24, 25, 26, 33, 34, 35, 42, 44, 51, 53};
    int waitMove = -1;
    private ChronoAPI chrono = new ChronoAPI();

    public Checkers() {
        int n = 1;
        for (int i = 0; i < 46; i += 9) {
            for (int j = 0; j < 6; ++j) {
                this.boardI.put(i + j, n);
                n = n == 0 ? 1 : 0;
            }
            n = n == 0 ? 1 : 0;
        }
    }

    public void fturn() {
        Iterator iterator = this.players.keySet().iterator();
        while (iterator.hasNext()) {
            UUID uUID = (UUID)iterator.next();
            this.setInventoryTitle(uUID, uUID.equals(this.p[this.turn]) ? this.getStringNode("title.your", new String[0]) : this.getStringNode("title.other", "{player}:" + Bukkit.getPlayer((UUID)this.p[this.turn]).getName()));
        }
    }

    @Override
    public void onGameStart() {
        this.chrono.start();
        this.p = this.players.keySet().toArray(new UUID[0]);
        for (Map.Entry<Integer, Integer> entry : this.boardI.entrySet()) {
            if (entry.getValue() == 0) {
                this.sendToAllClients(MaterialFallback.WHITE_STAINED_GLASS_PANE.createItem(0, 1, "&0"), (Integer)entry.getKey());
                continue;
            }
            this.sendToAllClients(MaterialFallback.BLACK_STAINED_GLASS_PANE.createItem(0, 1, "&0"), (Integer)entry.getKey());
        }
        for (UUID entry : this.players.keySet()) {
            for (int n : this.initTokens) {
                this.sendItem(entry, this.getToken(entry), n);
            }
            this.updateBoard();
            this.nextTurn();
        }
        this.updateHeads();
        if (new SplittableRandom().nextBoolean()) {
            this.nextTurn();
        }
        this.fturn();
    }

    @Override
    public void onPlayerClickOnGUI(InventoryClickEvent inventoryClickEvent) {
        inventoryClickEvent.setCancelled(true);
        if (inventoryClickEvent.getWhoClicked().getUniqueId().equals(this.getTurn())) {
            if (this.waitMove != -1) {
                this.testWin();
                if (inventoryClickEvent.getCurrentItem() != null && MaterialFallback.WHITE_STAINED_GLASS_PANE.compare(inventoryClickEvent.getCurrentItem()) && this.boardI.containsKey(inventoryClickEvent.getSlot())) {
                    int n;
                    boolean bl = false;
                    boolean bl2 = false;
                    ArrayList arrayList = new ArrayList();
                    if (this.isFreeMove(this.getItem(this.getTurn(), this.waitMove))) {
                        List<Integer> object = new ArrayList<>();
                        int[] nArray = new int[]{10, 8, -10, -8};
                        n = 0;
                        for (int n2 : nArray) {
                            if (bl) continue;
                            int n3 = this.waitMove;
                            while (this.boardI.containsKey(n3)) {
                                if ((n3 += n2) != inventoryClickEvent.getSlot()) continue;
                                n = n2;
                            }
                        }
                        int n4 = this.waitMove;
                        int n5 = this.boardI.size();
                        while (this.boardI.containsKey(n4) && --n5 > 0) {
                            if ((n4 += n) == inventoryClickEvent.getSlot()) {
                                bl = true;
                            }
                            if (bl) continue;
                            object.add(n4);
                        }
                        Iterator<Integer> iterator = object.iterator();
                        while (iterator.hasNext()) {
                            int n2;
                            n2 = (Integer)iterator.next();
                            if (this.getItem(this.getTurn(), n2).getType() != MaterialFallback.PLAYER_HEAD.material() || !Helper.unheadizer(this.getItem(this.getTurn(), n2)).equals(Bukkit.getPlayer((UUID)this.getOpposite(this.getTurn())).getName())) continue;
                            this.sendItem(this.getTurn(), MaterialFallback.WHITE_STAINED_GLASS_PANE.createItem(0, 1, "&0"), n2);
                            bl2 = true;
                        }
                        if (bl) {
                            this.incrementStat(this.getTurn(), "crownMoves", 1);
                        }
                    } else {
                        if (inventoryClickEvent.getSlot() == this.waitMove - 10 || inventoryClickEvent.getSlot() == this.waitMove - 8) {
                            bl = true;
                        }
                        if (inventoryClickEvent.getSlot() == this.waitMove - 20) {
                            ItemStack itemStack = this.getItem(this.getTurn(), inventoryClickEvent.getSlot() + 10);
                            if (itemStack != null && itemStack.getType() == MaterialFallback.PLAYER_HEAD.material() && Helper.unheadizer(itemStack).equals(Bukkit.getPlayer((UUID)this.getOpposite(this.getTurn())).getName())) {
                                this.sendItem(this.getTurn(), MaterialFallback.WHITE_STAINED_GLASS_PANE.createItem(0, 1, "&0"), inventoryClickEvent.getSlot() + 10);
                                bl2 = true;
                                bl = true;
                            }
                        } else if (inventoryClickEvent.getSlot() == this.waitMove - 16) {
                            ItemStack itemStack2 = this.getItem(this.getTurn(), inventoryClickEvent.getSlot() + 8);
                            if (itemStack2 != null && itemStack2.getType() == MaterialFallback.PLAYER_HEAD.material() && Helper.unheadizer(itemStack2).equals(Bukkit.getPlayer((UUID)this.getOpposite(this.getTurn())).getName())) {
                                this.sendItem(this.getTurn(), MaterialFallback.WHITE_STAINED_GLASS_PANE.createItem(0, 1, "&0"), inventoryClickEvent.getSlot() + 8);
                                bl2 = true;
                                bl = true;
                            }
                        }
                        if (bl) {
                            this.incrementStat(this.getTurn(), "moves", 1);
                        }
                    }
                    if (bl) {
                        Iterator iterator2 = arrayList.iterator();
                        while (iterator2.hasNext()) {
                            int n6 = (Integer)iterator2.next();
                            if (!this.boardI.containsKey(n6) || n6 == inventoryClickEvent.getSlot()) continue;
                            this.sendItem(this.getTurn(), this.createItem(Material.STONE, 0, 1, "&0"), n6);
                        }
                        this.mergeItem(inventoryClickEvent.getWhoClicked().getUniqueId(), this.waitMove, inventoryClickEvent.getSlot(), false);
                        if (inventoryClickEvent.getSlot() >= 0 && inventoryClickEvent.getSlot() <= 5) {
                            this.sendItem(this.getTurn(), this.makeFreeMove(this.getItem(this.getTurn(), inventoryClickEvent.getSlot())), inventoryClickEvent.getSlot());
                        }
                        boolean bl3 = true;
                        int n7 = -10;
                        n = -20;
                        if (this.boardI.containsKey(inventoryClickEvent.getSlot() + n7) && this.getItem(this.getTurn(), inventoryClickEvent.getSlot() + n7) != null && this.getItem(this.getTurn(), inventoryClickEvent.getSlot() + n7).getType() == MaterialFallback.PLAYER_HEAD.material() && Helper.unheadizer(this.getItem(this.getTurn(), inventoryClickEvent.getSlot() + n7)).equals(Bukkit.getPlayer((UUID)this.getOpposite(this.getTurn())).getName()) && this.boardI.containsKey(inventoryClickEvent.getSlot() + n) && this.getItem(this.getTurn(), inventoryClickEvent.getSlot() + n).getType().name().contains("STAINED_GLASS_PANE")) {
                            bl3 = false;
                        }
                        n7 = -8;
                        n = -16;
                        if (this.boardI.containsKey(inventoryClickEvent.getSlot() + n7) && this.getItem(this.getTurn(), inventoryClickEvent.getSlot() + n7) != null && this.getItem(this.getTurn(), inventoryClickEvent.getSlot() + n7).getType() == MaterialFallback.PLAYER_HEAD.material() && Helper.unheadizer(this.getItem(this.getTurn(), inventoryClickEvent.getSlot() + n7)).equals(Bukkit.getPlayer((UUID)this.getOpposite(this.getTurn())).getName()) && this.boardI.containsKey(inventoryClickEvent.getSlot() + n) && this.getItem(this.getTurn(), inventoryClickEvent.getSlot() + n).getType().name().contains("STAINED_GLASS_PANE")) {
                            bl3 = false;
                        }
                        if (this.isFreeMove(this.getItem(this.getTurn(), inventoryClickEvent.getSlot()))) {
                            n7 = 10;
                            if (this.boardI.containsKey(inventoryClickEvent.getSlot() + n7) && this.getItem(this.getTurn(), inventoryClickEvent.getSlot() + n7) != null && this.getItem(this.getTurn(), inventoryClickEvent.getSlot() + n7).getType() == MaterialFallback.PLAYER_HEAD.material() && Helper.unheadizer(this.getItem(this.getTurn(), inventoryClickEvent.getSlot() + n7)).equals(Bukkit.getPlayer((UUID)this.getOpposite(this.getTurn())).getName()) && this.boardI.containsKey(inventoryClickEvent.getSlot() + n) && this.getItem(this.getTurn(), inventoryClickEvent.getSlot() + n).getType().name().contains("STAINED_GLASS_PANE")) {
                                bl3 = false;
                            }
                            n7 = 8;
                            if (this.boardI.containsKey(inventoryClickEvent.getSlot() + n7) && this.getItem(this.getTurn(), inventoryClickEvent.getSlot() + n7) != null && this.getItem(this.getTurn(), inventoryClickEvent.getSlot() + n7).getType() == MaterialFallback.PLAYER_HEAD.material() && Helper.unheadizer(this.getItem(this.getTurn(), inventoryClickEvent.getSlot() + n7)).equals(Bukkit.getPlayer((UUID)this.getOpposite(this.getTurn())).getName()) && this.boardI.containsKey(inventoryClickEvent.getSlot() + n) && this.getItem(this.getTurn(), inventoryClickEvent.getSlot() + n).getType().name().contains("STAINED_GLASS_PANE")) {
                                bl3 = false;
                            }
                        }
                        this.updateBoard();
                        this.waitMove = -1;
                        if (bl3 || !bl2) {
                            this.nextTurn();
                        }
                        return;
                    }
                    this.waitMove = -1;
                }
            }
            if (this.waitMove == -1 && inventoryClickEvent.getCurrentItem() != null && inventoryClickEvent.getCurrentItem().getType() == MaterialFallback.PLAYER_HEAD.material() && this.boardI.containsKey(inventoryClickEvent.getSlot()) && inventoryClickEvent.getCurrentItem().hasItemMeta() && Helper.unheadizer(inventoryClickEvent.getCurrentItem()).equalsIgnoreCase(inventoryClickEvent.getWhoClicked().getName())) {
                this.waitMove = inventoryClickEvent.getSlot();
            }
        }
    }

    @Override
    public void loop() {
        if (this.waitMove != -1) {
            this.playSound(this.getTurn(), SoundHelper.BLOCK_NOTE_PLING, 1.0f, 1.0f);
        }
        for (int n : new int[]{25, 34}) {
            this.sendToAllClients(this.chrono.getItem(), n);
        }
    }

    public void testWin() {
        if (this.chrono.getSpendedTime() / 1000L > 6L) {
            if (this.getTokens(this.getTurn()).size() == 0) {
                this.win(this.getOpposite(this.getTurn()));
            } else if (this.getTokens(this.getOpposite(this.getTurn())).size() == 0) {
                this.win(this.getOpposite(this.getTurn()));
            }
        }
    }

    public void win(UUID uUID) {
        this.incrementStat(uUID, "wins", 1);
        this.incrementStat(this.getOpposite(uUID), "lose", 1);
        this.sendTitleAll(this.getStringNode("win.title", "{player}:" + Bukkit.getPlayer((UUID)uUID).getDisplayName()), this.getStringNode("win.subtitle", "{player2}:" + Bukkit.getPlayer((UUID)this.getOpposite(uUID)).getDisplayName()));
        this.sendChatMessageAll(Helper.doubleFormat(ConfigurationManager.getConfigNode("mbg.timeplayed", String.class), "{time}::" + this.chrono.getReadableTime()));
        this.endGame(true, Bukkit.getPlayer((UUID)uUID));
        Helper.spawnFirework(Bukkit.getPlayer((UUID)uUID).getLocation(), 5);
    }

    public UUID getOpposite(UUID uUID) {
        return uUID == this.p[0] ? this.p[1] : this.p[0];
    }

    public void updateBoard() {
        UUID uUID = this.getTurn();
        ArrayList<ItemStack> arrayList = new ArrayList<ItemStack>();
        arrayList.addAll(Arrays.asList(this.getClientInventory(uUID).getContents()));
        Collections.reverse(arrayList);
        this.getClientInventory(this.getOpposite(uUID)).clear();
        int n = 0;
        for (ItemStack itemStack : arrayList) {
            if (this.boardI.containsKey(n - 3)) {
                this.sendItem(this.getOpposite(uUID), itemStack, n - 3);
            }
            ++n;
        }
        this.updateHeads();
    }

    public void updateHeads() {
        for (UUID uUID : this.players.keySet()) {
            this.sendItem(uUID, this.getHead(uUID), 43);
            this.sendItem(uUID, this.getHead(this.getOpposite(uUID)), 7);
            this.sendItem(uUID, new ItemStack(Material.AIR), this.getTurn().equals(uUID) ? 16 : 52);
            this.sendItem(uUID, this.getTurnEmerald(), this.getTurn().equals(uUID) ? 52 : 16);
        }
        for (int slot : this.blank) {
            this.sendToAllClients(this.getCover(), slot);
        }
    }

    public List<ItemStack> getTokens(UUID uUID) {
        ArrayList<ItemStack> arrayList = new ArrayList<ItemStack>();
        for (Map.Entry<Integer, Integer> entry : this.boardI.entrySet()) {
            if (this.getItem(uUID, entry.getKey()).getType() != MaterialFallback.PLAYER_HEAD.material() || !Helper.unheadizer(this.getItem(uUID, entry.getKey())).equals(Bukkit.getPlayer((UUID)uUID).getName())) continue;
            arrayList.add(this.getItem(uUID, entry.getKey()));
        }
        return arrayList;
    }

    public ItemStack getTurnEmerald() {
        return this.createItem(Material.EMERALD, 0, 1, this.getStringNode("turn", "{player}:" + Bukkit.getPlayer((UUID)this.getTurn()).getName()));
    }

    public ItemStack getHead(UUID uUID) {
        return Helper.headizer(uUID, MaterialFallback.PLAYER_HEAD.createItem(0, this.getTokens(uUID).size(), Bukkit.getPlayer((UUID)uUID).getDisplayName()));
    }

    public void nextTurn() {
        this.turn = this.calculateNextTurn();
        this.testWin();
        this.updateHeads();
        this.playSound(this.getTurn(), SoundHelper.ENTITY_ARROW_HIT_PLAYER, 1.0f, 0.0f);
        this.playSound(this.getOpposite(this.getTurn()), SoundHelper.ENTITY_ARROW_HIT_PLAYER, 1.0f, 1.0f);
        this.fturn();
    }

    public ItemStack getToken(UUID uUID) {
        return Helper.headizer(uUID, MaterialFallback.PLAYER_HEAD.createItem(0, 1, this.getStringNode("token", "{player}:" + Bukkit.getPlayer((UUID)uUID).getName())));
    }

    public ItemStack makeFreeMove(ItemStack itemStack) {
        if (!this.isFreeMove(itemStack)) {
            this.incrementStat(this.getTurn(), "crowned", 1);
        }
        return this.isFreeMove(itemStack) ? itemStack : Helper.addLore(itemStack, this.getStringNode("crowning", new String[0]));
    }

    public boolean isFreeMove(ItemStack itemStack) {
        return itemStack != null && itemStack.hasItemMeta() && itemStack.getItemMeta().hasLore() && ((String)itemStack.getItemMeta().getLore().get(0)).equals(this.getStringNode("crowning", new String[0]));
    }

    public int calculateNextTurn() {
        return this.turn == 0 ? 1 : 0;
    }

    public UUID getTurn() {
        return this.p[this.turn];
    }

    @Override
    public ItemStack getCover() {
        return MaterialFallback.LIGHT_BLUE_STAINED_GLASS_PANE.createItem(0, 1, "&0");
    }

    @Override
    public String getName() {
        return "Checkers";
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
        return ChatColor.DARK_AQUA;
    }

    @Override
    public HashMap<String, Object> registerConfigNodes(HashMap<String, Object> hashMap) {
        hashMap.put("turn", "&a{player} turn!");
        hashMap.put("token", "&6{player} token!");
        hashMap.put("crowning", "&2Crowned");
        hashMap.put("win.title", "&a{player}&a win!");
        hashMap.put("win.subtitle", "&6{player2}&6 has 0 tokens!");
        hashMap.put("title.other", "&cCheckers: &a{player}&c turn");
        hashMap.put("title.your", "&cCheckers: &aYour turn");
        return hashMap;
    }

    @Override
    public LinkedHashMap<String, String> registerDBStats(LinkedHashMap<String, String> linkedHashMap) {
        linkedHashMap.put("moves", "INT(10)");
        linkedHashMap.put("crownMoves", "INT(10)");
        linkedHashMap.put("crowned", "INT(10)");
        linkedHashMap.put("wins", "INT(10)");
        linkedHashMap.put("lose", "INT(10)");
        return linkedHashMap;
    }

    @Override
    public ItemStack getItemIcon() {
        return new ItemStack(MaterialFallback.OAK_SLAB.material());
    }

    @Override
    public String getGameInstructions() {
        return "You can move one in diagonal 1#If you have a token in one diagonal#you can eat it and go to the next#If you move a token to the other side#go to be crowned#Crowned tokens can move in any diagonal slot#The first player without tokens lose";
    }

    @Override
    public String getShortName() {
        return "checkers";
    }
}

