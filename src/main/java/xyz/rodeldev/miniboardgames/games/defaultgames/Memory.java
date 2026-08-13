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
import java.util.HashMap;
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
import xyz.rodeldev.miniboardgames.games.InventoryGame;
import xyz.rodeldev.miniboardgames.utils.ChronoAPI;
import xyz.rodeldev.miniboardgames.utils.MaterialFallback;
import xyz.rodeldev.miniboardgames.utils.SoundHelper;

public class Memory
extends InventoryGame {
    private HashMap<Integer, Memories> slots = new HashMap();
    private List<Memories> mems = new ArrayList<Memories>();
    private int first = -1;
    private boolean canInteract = true;
    private UUID player;
    private ChronoAPI chrono = new ChronoAPI();

    @Override
    public void onGameStart() {
        this.chrono.start();
        for (UUID uUID : this.players.keySet()) {
            this.player = uUID;
        }
        for (Memories memories : Memories.values()) {
            this.mems.add(memories);
            this.mems.add(memories);
        }
        for (int i = 0; i < this.getGUISize(); ++i) {
            if (i != 8 && i != 17 && i != 26) {
                this.slots.put(i, null);
                continue;
            }
            this.sendToAllClients(this.getOverCover(), i);
        }
        for (Map.Entry<Integer, Memories> entry : this.slots.entrySet()) {
            this.slots.put(entry.getKey(), this.mems.remove(new SplittableRandom().nextInt(this.mems.size())));
        }
        for (Map.Entry<Integer, Memories> entry : this.slots.entrySet()) {
            this.sendToAllClients(this.getCover(), entry.getKey());
        }
    }

    @Override
    public void loop() {
        this.sendToAllClients(this.chrono.getItem(), 17);
    }

    @Override
    public void onPlayerClickOnGUI(final InventoryClickEvent inventoryClickEvent) {
        if (this.slots.containsKey(inventoryClickEvent.getSlot()) && this.getCover().equals((Object)inventoryClickEvent.getCurrentItem()) && this.canInteract) {
            this.sendToAllClients(this.getMemory(this.slots.get(inventoryClickEvent.getSlot())), inventoryClickEvent.getSlot());
            this.incrementStat(this.player, "flips", 1);
            this.flip();
            if (this.first != -1) {
                if (this.getItem(this.player, inventoryClickEvent.getSlot()).equals((Object)this.getItem(this.player, this.first)) && this.first != inventoryClickEvent.getSlot()) {
                    this.first = -1;
                    this.playSoundToAll(SoundHelper.ENTITY_ARROW_HIT_PLAYER, 1.0f, 1.0f);
                    this.incrementStat(this.player, "pairsFound", 1);
                } else {
                    this.canInteract = false;
                    this.waitTime(new Runnable(){

                        @Override
                        public void run() {
                            Memory.this.sendToAllClients(Memory.this.getCover(), Memory.this.first);
                            Memory.this.sendToAllClients(Memory.this.getCover(), inventoryClickEvent.getSlot());
                            Memory.this.flip();
                            Memory.this.first = -1;
                            Memory.this.canInteract = true;
                        }
                    }, 15L);
                    this.playSoundToAll(SoundHelper.ENTITY_VILLAGER_NO, 1.0f, 1.0f);
                }
            } else {
                this.first = inventoryClickEvent.getSlot();
            }
            this.testWin();
        }
    }

    public void flip() {
        this.playSoundToAll(SoundHelper.BLOCK_CLOTH_BREAK, 1.0f, 0.0f);
    }

    public ItemStack getMemory(Memories memories) {
        return memories.material.createItem(0, 1, this.getStringNode(memories.toString().toLowerCase(), new String[0]));
    }

    public void testWin() {
        boolean bl = true;
        for (Integer n : this.slots.keySet()) {
            if (!this.getCover().equals((Object)this.getItem(this.player, n))) continue;
            bl = false;
        }
        if (bl) {
            this.win();
        }
    }

    public void win() {
        this.sendTitleAll(this.getStringNode("win.title", new String[0]), this.getStringNodeFixed("win.subtitle", "{time}::" + this.chrono.getReadableTime()));
        this.endGame(true, Bukkit.getPlayer((UUID)this.player));
    }

    public ItemStack getOverCover() {
        return MaterialFallback.GRAY_STAINED_GLASS_PANE.createItem(0, 1, "&0");
    }

    @Override
    public String getName() {
        return "Memory";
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
    public ChatColor getMinigameNameColor() {
        return ChatColor.WHITE;
    }

    @Override
    public ItemStack getItemIcon() {
        return new ItemStack(Material.SPIDER_EYE);
    }

    @Override
    public int getGUISize() {
        return 27;
    }

    @Override
    public HashMap<String, Object> registerConfigNodes(HashMap<String, Object> hashMap) {
        for (Memories memories : Memories.values()) {
            hashMap.put(memories.toString().toLowerCase(), memories.name);
        }
        hashMap.put("win.title", "&aYou win!");
        hashMap.put("win.subtitle", "&6In {time}!");
        return hashMap;
    }

    @Override
    public LinkedHashMap<String, String> registerDBStats(LinkedHashMap<String, String> linkedHashMap) {
        linkedHashMap.put("flips", "INT(10)");
        linkedHashMap.put("pairsFound", "INT(10)");
        return linkedHashMap;
    }

    @Override
    public String getGameInstructions() {
        return "Click in 2 slots and memorize it#Then try to find their couple";
    }

    @Override
    public String getShortName() {
        return "memory";
    }

    static enum Memories {
        ORANGE("&6&lOrange", MaterialFallback.ORANGE_DYE),
        PURPLE("&5&lPurple", MaterialFallback.PURPLE_DYE),
        CYAN("&3&lCyan", MaterialFallback.CYAN_DYE),
        CLAY("&7&lClay", MaterialFallback.CLAY_BALL),
        LAPIS("&9&lBlue", MaterialFallback.LAPIS_LAZULI),
        PINK("&d&lPink", MaterialFallback.PINK_DYE),
        BROWN("&8&lBrown", MaterialFallback.COCOA_BEANS),
        GREEN("&2&lGreen", MaterialFallback.CACTUS_GREEN),
        YELLOW("&e&lYellow", MaterialFallback.DANDELION_YELLOW),
        DIAMOND("&b&lDiamond", MaterialFallback.DIAMOND),
        EMERALD("&a&lEmerald", MaterialFallback.EMERALD),
        STAR("&f&lStar", MaterialFallback.NETHER_STAR);

        public String name;
        public MaterialFallback material;

        private Memories(String string2, MaterialFallback materialFallback) {
            this.name = string2;
            this.material = materialFallback;
        }
    }
}

