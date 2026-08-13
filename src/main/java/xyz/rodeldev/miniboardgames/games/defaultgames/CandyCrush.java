/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.Bukkit
 *  org.bukkit.ChatColor
 *  org.bukkit.entity.Player
 *  org.bukkit.event.inventory.InventoryClickEvent
 *  org.bukkit.inventory.ItemStack
 */
package xyz.rodeldev.miniboardgames.games.defaultgames;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.UUID;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;
import xyz.rodeldev.miniboardgames.configuration.ConfigurationManager;
import xyz.rodeldev.miniboardgames.games.InventoryGame;
import xyz.rodeldev.miniboardgames.utils.Helper;
import xyz.rodeldev.miniboardgames.utils.MaterialFallback;
import xyz.rodeldev.miniboardgames.utils.SoundHelper;
import xyz.rodeldev.miniboardgames.utils.TimerAPI;
import xyz.rodeldev.miniboardgames.utils.Vector2;

public class CandyCrush
extends InventoryGame {
    List<Integer> playable = new ArrayList<Integer>();
    UUID uuid;
    Player player;
    int selected = -1;
    boolean wait = false;
    int points = 0;
    TimerAPI timer = new TimerAPI(120000L);

    @Override
    public void onGameStart() {
        this.uuid = this.players.keySet().toArray(new UUID[0])[0];
        this.player = Bukkit.getPlayer((UUID)this.uuid);
        for (int i = 0; i < 54; i += 9) {
            for (int j = 0; j < 8; ++j) {
                this.playable.add(i + j);
            }
        }
        for (Integer n : this.playable) {
            this.sendItem(this.uuid, this.randomCandy(), n);
        }
        this.generalTest();
        this.timer.start();
        this.title();
    }

    @Override
    public void onPlayerClickOnGUI(InventoryClickEvent inventoryClickEvent) {
        if (this.playable.contains(inventoryClickEvent.getSlot()) && !this.wait) {
            if (this.selected == -1) {
                this.selected = inventoryClickEvent.getSlot();
                Helper.glowItem(true, inventoryClickEvent.getCurrentItem());
            } else {
                Helper.glowItem(false, this.getItem(this.uuid, this.selected));
                if (this.selected + 9 == inventoryClickEvent.getSlot() || this.selected - 1 == inventoryClickEvent.getSlot() || this.selected + 1 == inventoryClickEvent.getSlot() || this.selected - 9 == inventoryClickEvent.getSlot()) {
                    this.mergeItemAll(this.selected, inventoryClickEvent.getSlot(), false);
                    if (this.testH(inventoryClickEvent.getSlot()) || this.testH(inventoryClickEvent.getSlot() - 1) || this.testH(inventoryClickEvent.getSlot() - 2) || this.testV(inventoryClickEvent.getSlot()) || this.testV(inventoryClickEvent.getSlot() - 9) || this.testV(inventoryClickEvent.getSlot() - 18)) {
                        this.playSoundToAll(SoundHelper.UI_BUTTON_CLICK, 1.0f, 1.0f);
                        this.incrementStat(this.uuid, "moves", 1);
                        this.selected = -1;
                        this.generalTest();
                    } else {
                        this.mergeItemAll(this.selected, inventoryClickEvent.getSlot(), false);
                        this.selected = -1;
                        this.playSoundToAll(SoundHelper.ENTITY_VILLAGER_NO, 1.0f, 1.0f);
                    }
                } else {
                    this.playSoundToAll(SoundHelper.ENTITY_VILLAGER_NO, 1.0f, 1.0f);
                    this.selected = -1;
                }
            }
        }
    }

    public void title() {
        this.setInventoryTitle(this.getSinglePlayer(), this.getStringNode("title", "{score}:" + this.points));
    }

    public void updateScore() {
        int n;
        LinkedList<ItemStack> linkedList = new LinkedList<ItemStack>();
        int n2 = 0;
        for (n = 0; n < this.points; ++n) {
            if (++n2 != 64) continue;
            n2 = 0;
            linkedList.addFirst(MaterialFallback.EXPERIENCE_BOTTLE.createItem(0, 64, this.getStringNode("points", "{points}:" + this.points)));
        }
        linkedList.addLast(MaterialFallback.EXPERIENCE_BOTTLE.createItem(0, n2, this.getStringNode("points", "{points}:" + this.points)));
        for (n = 0; n < this.getGUISize(); ++n) {
            if (this.playable.contains(n)) continue;
            this.sendToAllClients(this.getCover(), n);
        }
        n = 53;
        for (ItemStack itemStack : linkedList) {
            this.sendToAllClients(itemStack, n);
            if ((n -= 9) != 8) continue;
            break;
        }
    }

    public void generalTest() {
        for (int n : this.playable) {
            if (this.getItem(this.uuid, n).equals((Object)this.getCover()) || !this.test(n)) continue;
            this.unlock(n, 1);
        }
        for (int n : this.playable) {
            if (!this.getItem(this.uuid, n).equals((Object)this.getCover())) continue;
            this.wait = true;
            this.waitTime(new Runnable(){

                @Override
                public void run() {
                    for (int i = 54; i != 0; i -= 9) {
                        for (int j = 0; j < 8; ++j) {
                            int n = i + j;
                            if (!CandyCrush.this.playable.contains(n - 9) || !CandyCrush.this.playable.contains(n) || !CandyCrush.this.getItem(CandyCrush.this.uuid, n).equals((Object)CandyCrush.this.getCover())) continue;
                            CandyCrush.this.mergeItemAll(n, n - 9, false);
                        }
                    }
                    for (int j : CandyCrush.this.playable) {
                        if (!CandyCrush.this.getItem(CandyCrush.this.uuid, j).equals((Object)CandyCrush.this.getCover())) continue;
                        CandyCrush.this.sendToAllClients(CandyCrush.this.randomCandy(), j);
                    }
                }
            }, 3L);
            this.waitTime(new Runnable(){

                @Override
                public void run() {
                    CandyCrush.this.wait = false;
                    CandyCrush.this.generalTest();
                }
            }, 15L);
            break;
        }
        this.updateScore();
    }

    public boolean test(int n) {
        return this.testH(n) || this.testV(n);
    }

    public boolean testH(int n) {
        if (!this.playable.contains(n)) {
            return false;
        }
        ItemStack itemStack = this.getItem(this.uuid, n);
        for (int i = 1; i < 3; ++i) {
            if (!this.playable.contains(n + i)) {
                return false;
            }
            if (itemStack.equals((Object)this.getItem(this.uuid, n + i))) continue;
            return false;
        }
        return true;
    }

    public boolean testV(int n) {
        if (!this.playable.contains(n)) {
            return false;
        }
        ItemStack itemStack = this.getItem(this.uuid, n);
        for (int i = 1; i < 3; ++i) {
            Vector2 vector2 = this.getSlot(n);
            int n2 = this.getSlot(vector2.getX(), vector2.getY() + i);
            if (!this.playable.contains(n2)) {
                return false;
            }
            if (itemStack.equals((Object)this.getItem(this.uuid, n2))) continue;
            return false;
        }
        return true;
    }

    public void unlock(int n, int n2) {
        this.playSoundToAll(SoundHelper.ENTITY_ARROW_HIT_PLAYER, 1.0f, 1.0f);
        this.points += n2;
        int n3 = 0;
        Iterator<Integer> nearIter = this.getNear(n).iterator();
        while (nearIter.hasNext()) {
            int n4 = nearIter.next();
            if (!this.playable.contains(n4)) continue;
            ++n3;
        }
        if (n3 != 0) {
            ItemStack itemStack = this.getItem(this.uuid, n);
            this.sendToAllClients(this.getCover(), n);
            for (int n5 : this.getNear(n)) {
                ItemStack itemStack2;
                if (!this.playable.contains(n5) || !itemStack.equals((Object)(itemStack2 = this.getItem(this.uuid, n5)))) continue;
                this.unlock(n5, n2 + 1);
            }
        }
        this.title();
    }

    public List<Integer> getNear(int n) {
        ArrayList<Integer> arrayList = new ArrayList<Integer>();
        arrayList.add(n - 9);
        arrayList.add(n - 1);
        arrayList.add(n + 1);
        arrayList.add(n + 9);
        return arrayList;
    }

    @Override
    public void loop() {
        this.sendToAllClients(this.timer.getItemTimer(), 8);
        if (this.timer.isFinished()) {
            this.end();
        }
        if (this.selected != -1) {
            this.playSoundToAll(SoundHelper.BLOCK_NOTE_PLING, 1.0f, 2.0f);
        }
    }

    public void end() {
        int n = this.getOnlinePlayerStat(this.player.getUniqueId(), "record");
        if (this.points > n) {
            this.sendChatMessageAll(Helper.format(ConfigurationManager.getConfigNode("mbg.recordnew", String.class), "{old}:" + Math.max(0, n), "{new}:" + this.points));
            this.setRecord(this.player.getUniqueId(), this.points);
        }
        this.incrementStat(this.uuid, "points", this.points);
        this.sendTitleAll(this.getStringNode("points", "{points}:" + this.points), "");
        if (this.getConfigNode("broadcast", Boolean.class).booleanValue()) {
            this.sendChatBroadcast(this.getStringNode("broadcastMessage", "{player}:" + this.player.getDisplayName(), "{points}:" + this.points));
        }
        this.endGame(true, this.player);
    }

    public ItemStack randomCandy() {
        return Candy.values()[Helper.random.nextInt(Candy.values().length)].material.createItem(0, 1, "&0");
    }

    @Override
    public String getName() {
        return "CandyCrush";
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
        return MaterialFallback.ORANGE_DYE.createItem(0, 1, "");
    }

    @Override
    public ChatColor getMinigameNameColor() {
        return ChatColor.GOLD;
    }

    @Override
    public String getGameInstructions() {
        return "Join gems#And get points#Click to select a gem#Other click to select destination";
    }

    @Override
    public LinkedHashMap<String, String> registerDBStats(LinkedHashMap<String, String> linkedHashMap) {
        linkedHashMap.put("points", "INT(10)");
        linkedHashMap.put("moves", "INT(10)");
        linkedHashMap.put("record", "INT(10)");
        return linkedHashMap;
    }

    @Override
    public HashMap<String, Object> registerConfigNodes(HashMap<String, Object> hashMap) {
        hashMap.put("points", "&6Points: {points}");
        hashMap.put("broadcast", true);
        hashMap.put("broadcastMessage", "&c{player}&a win &6{points}&a in CandyCrush");
        hashMap.put("title", "&cCandyCrush: &aScore: {score}");
        return hashMap;
    }

    @Override
    public String getShortName() {
        return "gemcrush";
    }

    @Override
    public boolean isRecordTime() {
        return false;
    }

    public static enum Candy {
        RED(MaterialFallback.ROSE_RED),
        GREEN(MaterialFallback.CACTUS_GREEN),
        ORANGE(MaterialFallback.ORANGE_DYE),
        PURPLE(MaterialFallback.PURPLE_DYE),
        YELLOW(MaterialFallback.DANDELION_YELLOW),
        LIGHT_BLUE(MaterialFallback.LIGHT_BLUE_DYE);

        private MaterialFallback material;

        private Candy(MaterialFallback materialFallback) {
            this.material = materialFallback;
        }
    }
}

