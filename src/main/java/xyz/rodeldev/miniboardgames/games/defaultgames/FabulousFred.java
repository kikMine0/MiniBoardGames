/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.Bukkit
 *  org.bukkit.ChatColor
 *  org.bukkit.DyeColor
 *  org.bukkit.Material
 *  org.bukkit.block.banner.Pattern
 *  org.bukkit.entity.Player
 *  org.bukkit.event.inventory.InventoryClickEvent
 *  org.bukkit.inventory.ItemStack
 *  org.bukkit.plugin.Plugin
 *  org.bukkit.scheduler.BukkitRunnable
 */
package xyz.rodeldev.miniboardgames.games.defaultgames;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.Map;
import java.util.SplittableRandom;
import java.util.UUID;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.DyeColor;
import org.bukkit.Material;
import org.bukkit.block.banner.Pattern;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitRunnable;
import xyz.rodeldev.miniboardgames.MBG;
import xyz.rodeldev.miniboardgames.games.InventoryGame;
import xyz.rodeldev.miniboardgames.utils.BannerBuilder;
import xyz.rodeldev.miniboardgames.utils.Helper;
import xyz.rodeldev.miniboardgames.utils.SoundHelper;

public class FabulousFred
extends InventoryGame {
    Phase phase = Phase.SELECT;
    Mode mode = Mode.NONE;
    int selector;
    LinkedList<Color> color = new LinkedList();
    HashMap<Integer, Color> fills = new HashMap();
    boolean canUse = false;
    UUID player;
    int max = 0;
    int currentClick = 0;
    int endlessR = 0;

    @Override
    public void onGameStart() {
        this.selector = this.getConfigNode("notes", Integer.class);
        this.printScreeen();
    }

    @Override
    public void onPlayerClickOnGUI(InventoryClickEvent inventoryClickEvent) {
        if (this.phase == Phase.SELECT) {
            if (inventoryClickEvent.getSlot() == 29) {
                this.mode = Mode.ENDLESS;
                this.phase = Phase.PLAYING;
                this.printScreeen();
            } else if (inventoryClickEvent.getSlot() == 33) {
                this.mode = Mode.ROUNDS;
                this.phase = Phase.SELECT2;
                this.printScreeen();
            }
        } else if (this.phase == Phase.SELECT2) {
            if (inventoryClickEvent.getSlot() == 37 || inventoryClickEvent.getSlot() == 38) {
                this.selector = this.selector == 0 ? 0 : this.selector - 1;
                this.updateSpinner();
            } else if (inventoryClickEvent.getSlot() == 19 || inventoryClickEvent.getSlot() == 20) {
                this.selector = this.selector == 99 ? 99 : this.selector + 1;
                this.updateSpinner();
            } else if (inventoryClickEvent.getSlot() == 32) {
                if (this.selector < 1) {
                    this.playSoundToAll(SoundHelper.ENTITY_VILLAGER_NO, 1.0f, 1.0f);
                } else {
                    this.phase = Phase.PLAYING;
                    this.printScreeen();
                }
            }
        } else if (this.phase == Phase.PLAYING && this.canUse) {
            if (inventoryClickEvent.getCurrentItem() != null && inventoryClickEvent.getCurrentItem().getType().name().contains(this.color.get(this.currentClick).name())) {
                this.incrementStat(this.player, this.color.get(this.currentClick).toString().toLowerCase(), 1);
                this.enchantColor(this.color.get(this.currentClick));
                this.playSoundToAll(SoundHelper.BLOCK_NOTE_PLING, 999.0f, this.color.get((int)this.currentClick).sound);
                if (this.currentClick == this.max) {
                    this.currentClick = 0;
                    this.canUse = false;
                    ++this.max;
                    if (this.mode == Mode.ENDLESS) {
                        ++this.endlessR;
                        this.color.add(Color.values()[new SplittableRandom().nextInt(Color.values().length)]);
                    }
                    if (this.max == this.color.size()) {
                        this.win();
                    } else {
                        this.incrementStat(this.player, "goodNotes", 1);
                        this.playSoundToAll(SoundHelper.ENTITY_VILLAGER_YES, 999.0f, 1.0f);
                        this.play();
                    }
                } else {
                    ++this.currentClick;
                }
            } else if (this.mode == Mode.ENDLESS) {
                this.playSoundToAll(SoundHelper.ENTITY_VILLAGER_NO, 999.0f, 1.0f);
                this.canUse = false;
                this.lose();
            } else {
                this.incrementStat(this.player, "fails", 1);
                this.playSoundToAll(SoundHelper.ENTITY_VILLAGER_NO, 999.0f, 1.0f);
                this.currentClick = 0;
                this.canUse = false;
                this.play();
            }
        }
    }

    public void lose() {
        if (this.currentClick >= this.selector) {
            this.incrementStat(this.player, "songs", 1);
        }
        this.sendTitleAll(this.getStringNode("end.title", new String[0]), this.getStringNode("end.subtitleendless", "{round}:" + (this.mode == Mode.ENDLESS ? this.endlessR : this.currentClick + 1)));
        String string = "";
        int n = 0;
        for (Color color : this.color) {
            if (n >= this.currentClick + 1) continue;
            string = string + ChatColor.valueOf((String)color.toString()) + "&l\u266a";
            ++n;
        }
        this.sendChatMessageAll(string);
        this.endGame(true, new Player[0]);
    }

    public void win() {
        this.incrementStat(this.player, "songs", 1);
        this.sendTitleAll(this.getStringNode("end.title", new String[0]), this.getStringNode("end.subtitle", new String[0]));
        String string = "";
        for (Color color : this.color) {
            string = string + ChatColor.valueOf((String)color.toString()) + "&l\u266a";
        }
        this.sendChatMessageAll(string);
        Helper.spawnFirework(Bukkit.getPlayer((UUID)this.player).getLocation(), 3);
        this.endGame(true, Bukkit.getPlayer((UUID)this.player));
    }

    public void printScreeen() {
        if (this.phase == Phase.SELECT) {
            for (int i = 0; i < this.getGUISize(); ++i) {
                this.sendToAllClients(this.getCover(), i);
            }
            this.sendToAllClients(this.createItem(Material.OAK_SIGN, 0, 1, this.getStringNode("select", new String[0])), 13);
            this.sendToAllClients(this.createItem(Material.NETHER_STAR, 0, 1, this.getStringNode("endless", new String[0])), 29);
            this.sendToAllClients(this.createItem(Material.GOLD_NUGGET, 0, 1, this.getStringNode("rounds", new String[0])), 33);
        } else if (this.phase == Phase.SELECT2) {
            for (int i = 0; i < this.getGUISize(); ++i) {
                this.sendToAllClients(this.getCover(), i);
            }
            this.updateSpinner();
            this.sendToAllClients(this.createItem(Material.OAK_SIGN, 0, 1, this.getStringNode("select2", new String[0])), 14);
            this.sendToAllClients(this.createItem(Material.IRON_BLOCK, 0, 1, this.getStringNode("play", new String[0])), 32);
        } else if (this.phase == Phase.PLAYING) {
            int n;
            for (Map.Entry entry : this.players.entrySet()) {
                this.player = (UUID)entry.getKey();
            }
            for (n = 0; n < this.selector; ++n) {
                this.color.add(Color.values()[new SplittableRandom().nextInt(Color.values().length)]);
            }
            for (n = 0; n < 46; n += 9) {
                int n2;
                if (n == 0 || n == 9 || n == 18) {
                    for (n2 = 0; n2 < 4; ++n2) {
                        this.fills.put(n + n2, Color.RED);
                    }
                }
                if (n != 27 && n != 36 && n != 45) continue;
                for (n2 = 0; n2 < 4; ++n2) {
                    this.fills.put(n + n2, Color.GREEN);
                }
            }
            for (n = 5; n < 51; n += 9) {
                int n3;
                if (n == 5 || n == 14 || n == 23) {
                    for (n3 = 0; n3 < 4; ++n3) {
                        this.fills.put(n + n3, Color.YELLOW);
                    }
                }
                if (n != 32 && n != 41 && n != 50) continue;
                for (n3 = 0; n3 < 4; ++n3) {
                    this.fills.put(n + n3, Color.BLUE);
                }
            }
            this.rollback();
            this.play();
        }
    }

    public void rollback() {
        for (int i = 4; i < 50; i += 9) {
            this.sendToAllClients(this.getCover(), i);
        }
        for (Map.Entry<Integer, Color> entry : this.fills.entrySet()) {
            this.sendToAllClients(this.createItem(Helper.getMaterialFallback2(entry.getValue().name() + "_TERRACOTTA", "STAINED_CLAY"), entry.getValue().data, 1, "&1"), entry.getKey());
        }
    }

    public void play() {
        this.rollback();
        BukkitRunnable bukkitRunnable = new BukkitRunnable(){
            int current = 0;

            public void run() {
                if (FabulousFred.this.players.size() == 0) {
                    this.cancel();
                    return;
                }
                FabulousFred.this.enchantColor(FabulousFred.this.color.get(this.current));
                FabulousFred.this.playSoundToAll(SoundHelper.BLOCK_NOTE_PLING, 999.0f, FabulousFred.this.color.get((int)this.current).sound);
                if (this.current == FabulousFred.this.max) {
                    FabulousFred.this.canUse = true;
                    this.cancel();
                } else {
                    ++this.current;
                }
            }
        };
        bukkitRunnable.runTaskTimer((Plugin)MBG.getInstance(), 40L, 20L);
    }

    public void enchantColor(Color color) {
        for (Map.Entry<Integer, Color> entry : this.fills.entrySet()) {
            if (!entry.getValue().equals((Object)color)) continue;
            this.sendToAllClients(Helper.glowItem(true, this.createItem(Helper.getMaterialFallback2(entry.getValue().name() + "_WOOL", "WOOL"), entry.getValue().data, 1, "&1")), entry.getKey());
        }
        Bukkit.getScheduler().runTaskLater((Plugin)MBG.getInstance(), new Runnable(){

            @Override
            public void run() {
                FabulousFred.this.rollback();
            }
        }, 5L);
    }

    public void updateSpinner() {
        String string = String.valueOf(this.selector);
        ItemStack itemStack = BannerBuilder.buildCharacter("-", DyeColor.WHITE, DyeColor.BLACK);
        Helper.setItemName(itemStack, "&c" + (this.selector == 0 ? 0 : this.selector - 1));
        this.sendToAllClients(itemStack, 37);
        this.sendToAllClients(itemStack, 38);
        ItemStack itemStack2 = BannerBuilder.buildCharacter("+", DyeColor.WHITE, DyeColor.BLACK);
        Helper.setItemName(itemStack2, "&2" + (this.selector == 99 ? 99 : this.selector + 1));
        this.sendToAllClients(itemStack2, 19);
        this.sendToAllClients(itemStack2, 20);
        if (string.length() == 1) {
            this.sendToAllClients(Helper.setItemName(BannerBuilder.build(DyeColor.WHITE, new Pattern[0]), "&60"), 28);
            this.sendToAllClients(Helper.setItemName(BannerBuilder.buildCharacter(string, DyeColor.WHITE, DyeColor.BLACK), "&6" + string), 29);
        } else {
            this.sendToAllClients(Helper.setItemName(BannerBuilder.buildCharacter(string.substring(0, 1), DyeColor.WHITE, DyeColor.BLACK), "&6" + string.substring(0, 1)), 28);
            this.sendToAllClients(Helper.setItemName(BannerBuilder.buildCharacter(string.substring(1, 2), DyeColor.WHITE, DyeColor.BLACK), "&" + string.substring(1, 2)), 29);
        }
    }

    @Override
    public String getName() {
        return "FabulousFred";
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
        return new ItemStack(Material.NOTE_BLOCK);
    }

    @Override
    public ChatColor getMinigameNameColor() {
        return ChatColor.GOLD;
    }

    @Override
    public HashMap<String, Object> registerConfigNodes(HashMap<String, Object> hashMap) {
        hashMap.put("select", "&6Select gamemode");
        hashMap.put("select2", "&6Select rounds");
        hashMap.put("play", "&3Play");
        hashMap.put("endless", "&4Endless");
        hashMap.put("rounds", "&cRounds");
        hashMap.put("end.title", "&aCongratulations!");
        hashMap.put("end.subtitle", "&cYou end the song!");
        hashMap.put("end.subtitleendless", "&cYou lose in round {round}");
        hashMap.put("notes", 5);
        return hashMap;
    }

    @Override
    public LinkedHashMap<String, String> registerDBStats(LinkedHashMap<String, String> linkedHashMap) {
        linkedHashMap.put("red", "INT(10)");
        linkedHashMap.put("blue", "INT(10)");
        linkedHashMap.put("yellow", "INT(10)");
        linkedHashMap.put("green", "INT(10)");
        linkedHashMap.put("goodNotes", "INT(10)");
        linkedHashMap.put("fails", "INT(10)");
        linkedHashMap.put("songs", "INT(10)");
        linkedHashMap.put("lose", "INT(10)");
        return linkedHashMap;
    }

    @Override
    public String getGameInstructions() {
        return "Select a game mode#and follow the song";
    }

    @Override
    public String getShortName() {
        return "ffred";
    }

    static enum Phase {
        SELECT,
        SELECT2,
        PLAYING;

    }

    static enum Mode {
        NONE,
        ENDLESS,
        ROUNDS;

    }

    static enum Color {
        RED(2.0f, 14),
        BLUE(1.0f, 11),
        YELLOW(0.8f, 4),
        GREEN(0.0f, 5);

        public float sound;
        public int data;

        private Color(float f, int n2) {
            this.sound = f;
            this.data = n2;
        }
    }
}

