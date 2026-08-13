/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.JsonArray
 *  com.google.gson.JsonElement
 *  com.google.gson.JsonObject
 *  com.google.gson.JsonStreamParser
 *  org.bukkit.ChatColor
 *  org.bukkit.Material
 *  org.bukkit.event.inventory.InventoryClickEvent
 *  org.bukkit.inventory.ItemStack
 */
package xyz.rodeldev.miniboardgames.games.map.defaultgames.higherlower;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonStreamParser;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;
import xyz.rodeldev.miniboardgames.MBG;
import xyz.rodeldev.miniboardgames.configuration.ConfigurationManager;
import xyz.rodeldev.miniboardgames.games.InventoryGame;
import xyz.rodeldev.miniboardgames.utils.Helper;
import xyz.rodeldev.miniboardgames.utils.MaterialFallback;
import xyz.rodeldev.miniboardgames.utils.SoundHelper;

public class HigherLower
extends InventoryGame {
    private HashMap<String, Integer> search = new HashMap();
    private String primaryName;
    private String secundaryName;
    private int primarySearches;
    private int secundarySearches;
    private int score;
    private ItemStack primaryItem;
    private ItemStack secundaryItem;
    private ItemStack scoreItem;
    private ItemStack upArrow;
    private ItemStack downArrow;

    @Override
    public void onGameStart() {
        this.fillSearch();
        this.setScore(0);
        Map.Entry<String, Integer> entry = this.getSearch();
        this.setPrimary(entry.getKey(), entry.getValue(), true);
        entry = this.getSearch();
        this.setSecundary(entry.getKey(), entry.getValue());
        this.update();
    }

    public static void main(String[] stringArray) {
    }

    @Override
    public void onPlayerClickOnGUI(InventoryClickEvent inventoryClickEvent) {
        boolean bl = inventoryClickEvent.getCurrentItem().equals((Object)this.upArrow);
        if (bl || inventoryClickEvent.getCurrentItem().equals((Object)this.downArrow)) {
            this.notification();
            if (this.primarySearches == this.secundarySearches) {
                this.next();
            } else if (bl) {
                if (this.secundarySearches > this.primarySearches) {
                    this.next();
                } else {
                    this.end();
                }
            } else if (this.secundarySearches > this.primarySearches) {
                this.end();
            } else {
                this.next();
            }
        }
    }

    public void next() {
        this.playSoundToAll(SoundHelper.ENTITY_VILLAGER_YES, 1.0f, 1.0f);
        this.playSoundToAll(SoundHelper.BLOCK_NOTE_PLING, 1.0f, 1.0f);
        this.setPrimary(this.secundaryName, this.secundarySearches, true);
        Map.Entry<String, Integer> entry = this.getSearch();
        this.setSecundary(entry.getKey(), entry.getValue());
        this.setScore(this.score + 1);
        this.update();
    }

    public void end() {
        this.incrementStat(this.getSinglePlayer(), "totalScore", this.score);
        int n = this.getOnlinePlayerStat(this.getSinglePlayer(), "record");
        if (this.score > n) {
            this.sendChatMessageAll(Helper.format(ConfigurationManager.getConfigNode("mbg.recordnew", String.class), "{old}:" + n, "{new}:" + this.score));
            this.setRecord(this.getSinglePlayer(), this.score);
        }
        this.sendTitleAll(this.getStringNode("gameover", new String[0]), this.getStringNode("score", "{score}:" + this.score));
        this.playSoundToAll(SoundHelper.ENTITY_VILLAGER_NO, 1.0f, 1.0f);
        Helper.spawnFirework(this.getPlayerSingle().getLocation(), this.score);
        this.endGame(true, this.getPlayerSingle());
    }

    public void notification() {
        this.sendChatMessageAll(this.getStringNode("notification", "{searchName1}:" + this.primaryName, "{searchVolume1}:" + String.format("%,d", this.primarySearches), "{searchName2}:" + this.secundaryName, "{searchVolume2}:" + String.format("%,d", this.secundarySearches)));
    }

    public void fillSearch() {
        InputStream inputStream = MBG.getInstance().getResource("assets/higherlower/data.json");
        JsonStreamParser jsonStreamParser = new JsonStreamParser((Reader)new InputStreamReader(inputStream));
        JsonArray jsonArray = jsonStreamParser.next().getAsJsonArray();
        for (JsonElement jsonElement : jsonArray) {
            JsonObject jsonObject = jsonElement.getAsJsonObject();
            this.search.put(jsonObject.get("keyword").getAsString(), jsonObject.get("searchVolume").getAsInt());
        }
    }

    public Map.Entry<String, Integer> getSearch() {
        if (this.search.isEmpty()) {
            this.fillSearch();
        }
        ArrayList<Map.Entry<String, Integer>> arrayList = new ArrayList<Map.Entry<String, Integer>>(this.search.entrySet());
        Map.Entry entry = (Map.Entry)arrayList.get(Helper.random.nextInt(arrayList.size()));
        this.search.remove(entry.getKey());
        return entry;
    }

    private void setScore(int n) {
        this.score = n;
        this.scoreItem = this.createItem(Material.OAK_SIGN, 0, Helper.clamp(n, 0, 64), this.getStringNode("score", "{score}:" + String.format("%,d", n)));
    }

    private void setPrimary(String string, int n, boolean bl) {
        this.primaryName = string;
        this.primarySearches = n;
        this.primaryItem = this.createItem(Material.PAPER, 0, 1, this.getStringNode("itemname", "{searchName}:" + string));
        this.primaryItem = Helper.setItemLore(this.primaryItem, this.getStringNode("itemlore", "{searchVolume}:" + (bl ? String.format("%,d", n) : "???")));
    }

    private void setSecundary(String string, int n) {
        this.secundaryName = string;
        this.secundarySearches = n;
        this.secundaryItem = this.createItem(Material.PAPER, 0, 1, this.getStringNode("itemname", "{searchName}:" + string));
        this.secundaryItem = Helper.setItemLore(this.secundaryItem, this.getStringNode("itemlore", "{searchVolume}:???"));
    }

    private void update() {
        int n;
        int n2;
        for (n2 = 4; n2 < 50; n2 += 9) {
            this.setItemWithZeroOrOneAll(this.scoreItem, n2);
        }
        for (n2 = 0; n2 < 47; n2 += 9) {
            for (n = n2; n < n2 + 4; ++n) {
                this.sendToAllClients(this.primaryItem, n);
            }
        }
        for (n2 = 0; n2 < 47; n2 += 9) {
            for (n = n2 + 5; n < n2 + 9; ++n) {
                this.sendToAllClients(this.secundaryItem, n);
            }
        }
        this.upArrow = Helper.setItemLore(this.createItem(Material.DIAMOND_SWORD, 0, 1, this.getStringNode("higher.name", new String[0])), this.getStringNode("higher.lore", "{search2}:" + this.primaryName, "{search1}:" + this.secundaryName));
        this.downArrow = Helper.setItemLore(MaterialFallback.WOODEN_SWORD.createItem(0, 1, this.getStringNode("lower.name", new String[0])), this.getStringNode("lower.lore", "{search2}:" + this.primaryName, "{search1}:" + this.secundaryName));
        this.sendToAllClients(this.upArrow, 24);
        this.sendToAllClients(this.upArrow, 25);
        this.sendToAllClients(this.downArrow, 33);
        this.sendToAllClients(this.downArrow, 34);
    }

    @Override
    public String getGameInstructions() {
        return "Guess the most searched on internet";
    }

    @Override
    public String getName() {
        return "HigherLower";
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
        return new ItemStack(Material.ARROW);
    }

    @Override
    public ChatColor getMinigameNameColor() {
        return ChatColor.RED;
    }

    @Override
    public String getShortName() {
        return "highlow";
    }

    @Override
    public HashMap<String, Object> registerConfigNodes(HashMap<String, Object> hashMap) {
        hashMap.put("itemname", "&6{searchName}");
        hashMap.put("itemlore", "&7Monthly Searchs:&a {searchVolume}");
        hashMap.put("score", "&7Score:&a {score}");
        hashMap.put("gameover", "&6Game Over");
        hashMap.put("notification", "&6{searchName1} &7{searchVolume1} &a- &6{searchName2} &7{searchVolume2}");
        hashMap.put("higher.name", "&aHigher");
        hashMap.put("higher.lore", "&6{search1} &7has more searches than &6{search2}");
        hashMap.put("lower.name", "&cLower");
        hashMap.put("lower.lore", "&6{search1} &7has less searches than &6{search2}");
        return hashMap;
    }

    @Override
    public LinkedHashMap<String, String> registerDBStats(LinkedHashMap<String, String> linkedHashMap) {
        linkedHashMap.put("totalScore", "INT(10)");
        linkedHashMap.put("record", "INT(10)");
        return linkedHashMap;
    }
}

