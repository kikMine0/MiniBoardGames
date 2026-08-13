/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.common.primitives.Ints
 *  org.bukkit.Bukkit
 *  org.bukkit.ChatColor
 *  org.bukkit.Material
 *  org.bukkit.OfflinePlayer
 *  org.bukkit.entity.Player
 *  org.bukkit.event.inventory.InventoryClickEvent
 *  org.bukkit.inventory.ItemStack
 */
package xyz.rodeldev.miniboardgames.games.defaultgames.casino;

import com.google.common.primitives.Ints;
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
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;
import xyz.rodeldev.miniboardgames.MBG;
import xyz.rodeldev.miniboardgames.configuration.ConfigurationManager;
import xyz.rodeldev.miniboardgames.games.InventoryGame;
import xyz.rodeldev.miniboardgames.utils.Helper;
import xyz.rodeldev.miniboardgames.utils.MaterialFallback;
import xyz.rodeldev.miniboardgames.utils.SoundHelper;
import xyz.rodeldev.miniboardgames.utils.TimerAPI;

public class SlotMachine
extends InventoryGame {
    private HashMap<Integer, Map.Entry<Integer, List<ItemStack>>> spins = new HashMap();
    private int lockIndex = 0;
    private TimerAPI lockTimer = new TimerAPI(3000L);
    private boolean isSpining = false;
    private boolean end = false;
    private UUID singlePlayer;

    @Override
    public void onGameStart() {
        int n;
        this.singlePlayer = this.getSinglePlayer();
        this.fillAll(this.getCover());
        for (n = 9; n <= 17; ++n) {
            this.sendToAllClients(this.getGreen(), n);
        }
        this.sendToAllClients(this.createItem(Material.LEVER, 0, 1, this.getStringNode("spin", new String[0])), 16);
        for (n = 0; n < 3; ++n) {
            this.spins.put(n, Helper.entryBuilder(1, this.randomSpin()));
        }
        ConfigurationManager.setGameNode(this.getProgramName(), "jackpot", this.getConfigNode("jackpot", Double.class) + this.getConfigNode("cost", Double.class));
        MBG.getInstance().saveConfig();
        this.display();
    }

    public ItemStack getGreen() {
        return MaterialFallback.LIME_STAINED_GLASS_PANE.createItem(0, 1, "&0");
    }

    public void display() {
        int n = 3;
        for (Map.Entry<Integer, Map.Entry<Integer, List<ItemStack>>> entry : this.spins.entrySet()) {
            List<ItemStack> list = entry.getValue().getValue();
            this.sendToAllClients(Helper.glowItem(false, list.get(entry.getValue().getKey() - 1)), n);
            this.sendToAllClients(Helper.glowItem(true, list.get(entry.getValue().getKey())), n + 9);
            this.sendToAllClients(Helper.glowItem(false, list.get(entry.getValue().getKey() + 1)), n + 9 + 9);
            ++n;
        }
        this.setItemWithZeroOrOne(this.createItem(Material.GOLD_NUGGET, 0, Math.min(Ints.checkedCast((long)Math.round(this.getConfigNode("jackpot", Double.class))), 64), this.getStringNode("jackpotmsg", "{amount}:" + String.valueOf(this.getConfigNode("jackpot", Double.class)))), 10, this.singlePlayer);
    }

    public void spin(int n) {
        int n2 = 0;
        for (Map.Entry<Integer, Map.Entry<Integer, List<ItemStack>>> entry : this.spins.entrySet()) {
            if (n2 == n) {
                int n3 = 0;
                n3 = entry.getValue().getKey() == entry.getValue().getValue().size() - 2 ? 1 : entry.getValue().getKey() + 1;
                this.spins.put(n, Helper.entryBuilder(n3, entry.getValue().getValue()));
                this.playSoundToAll(SoundHelper.UI_BUTTON_CLICK, 1.0f, 1.0f);
                return;
            }
            ++n2;
        }
    }

    public void spin(int ... nArray) {
        for (int n : nArray) {
            this.spin(n);
        }
    }

    @Override
    public void loop() {
        if (this.isSpining && !this.end) {
            switch (this.lockIndex) {
                case 0: {
                    this.spin(0, 1, 2);
                    break;
                }
                case 1: {
                    this.spin(1, 2);
                    break;
                }
                case 2: {
                    this.spin(2);
                    break;
                }
                default: {
                    this.end = true;
                    this.end();
                }
            }
            if (this.lockTimer.isFinished()) {
                this.playSoundToAll(SoundHelper.BLOCK_ANVIL_HIT, 1.0f, 1.0f);
                ++this.lockIndex;
                this.lockTimer.start();
            }
            this.display();
        }
    }

    public void end() {
        int[] nArray;
        this.playSound(this.singlePlayer, SoundHelper.ENTITY_ARROW_HIT_PLAYER, 1.0f, 1.0f);
        for (int n : nArray = new int[]{12, 13, 14}) {
            this.incrementStat(this.singlePlayer, this.getStat(this.getItem(this.getSinglePlayer(), n)), 1);
        }
        this.waitTime(new Runnable(){

            @Override
            public void run() {
                if (SlotMachine.this.getItem(SlotMachine.this.singlePlayer, 12).equals((Object)SlotMachine.this.getItem(SlotMachine.this.singlePlayer, 13)) && SlotMachine.this.getItem(SlotMachine.this.singlePlayer, 13).equals((Object)SlotMachine.this.getItem(SlotMachine.this.singlePlayer, 14))) {
                    SlotMachine.this.playSound(SlotMachine.this.singlePlayer, SoundHelper.BLOCK_NOTE_PLING, 1.0f, 1.0f);
                    Helper.spawnFirework(Bukkit.getPlayer((UUID)SlotMachine.this.singlePlayer).getLocation(), 5);
                    SlotMachine.this.sendChatBroadcast(SlotMachine.this.getStringNode("win", "{player}:" + Bukkit.getPlayer((UUID)SlotMachine.this.singlePlayer).getDisplayName(), "{amount}:" + SlotMachine.this.getConfigNode("jackpot", Double.class)));
                    SlotMachine.this.sendTitleAll(SlotMachine.this.getStringNode("selfwin", new String[0]), SlotMachine.this.getStringNode("jackpotmsg", "{amount}:" + SlotMachine.this.getConfigNode("jackpot", Double.class)));
                    SlotMachine.this.incrementStat(SlotMachine.this.singlePlayer, "moneyGained", Ints.checkedCast((long)Math.round(SlotMachine.this.getConfigNode("jackpot", Double.class))));
                    SlotMachine.this.incrementStat(SlotMachine.this.singlePlayer, "win", 1);
                    MBG.econ.depositPlayer((OfflinePlayer)Bukkit.getPlayer((UUID)SlotMachine.this.singlePlayer), SlotMachine.this.getConfigNode("jackpot", Double.class).doubleValue());
                    ConfigurationManager.setGameNode(SlotMachine.this.getProgramName(), "jackpot", 0.0);
                    MBG.getInstance().saveConfig();
                    SlotMachine.this.endGame(true, Bukkit.getPlayer((UUID)SlotMachine.this.singlePlayer));
                } else {
                    SlotMachine.this.playSound(SlotMachine.this.singlePlayer, SoundHelper.BLOCK_NOTE_PLING, 1.0f, 0.0f);
                    SlotMachine.this.sendTitleAll(SlotMachine.this.getStringNode("lose", new String[0]), SlotMachine.this.getStringNode("jackpotmsg", "{amount}:" + SlotMachine.this.getConfigNode("jackpot", Double.class)));
                    SlotMachine.this.incrementStat(SlotMachine.this.singlePlayer, "lose", 1);
                    SlotMachine.this.endGame(true, new Player[0]);
                }
            }
        }, 20L);
    }

    @Override
    public void onPlayerClickOnGUI(InventoryClickEvent inventoryClickEvent) {
        if (inventoryClickEvent.getSlot() == 16 && !this.isSpining) {
            this.incrementStat(this.singlePlayer, "spins", 1);
            Helper.glowItem(true, inventoryClickEvent.getCurrentItem());
            this.playSoundToAll(SoundHelper.BLOCK_WOODEN_DOOR_CLOSE, 1.0f, 1.0f);
            this.lockTimer.start();
            this.isSpining = true;
        }
    }

    public List<ItemStack> randomSpin() {
        ArrayList<ItemStack> arrayList = new ArrayList<ItemStack>();
        for (int i = 0; i < 30; ++i) {
            arrayList.add(this.getItem(Items.values()[new SplittableRandom().nextInt(Items.values().length)]));
        }
        return arrayList;
    }

    public ItemStack getItem(Items items) {
        return this.createItem(items.material, 0, 1, this.getStringNode("items." + items.toString().toLowerCase(), new String[0]));
    }

    @Override
    public String getName() {
        return "SlotMachine";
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
        return new ItemStack(Material.DIAMOND);
    }

    @Override
    public ChatColor getMinigameNameColor() {
        return ChatColor.DARK_AQUA;
    }

    @Override
    public int getGUISize() {
        return 27;
    }

    @Override
    public HashMap<String, Object> registerConfigNodes(HashMap<String, Object> hashMap) {
        for (Items items : Items.values()) {
            hashMap.put("items." + items.toString().toLowerCase(), items.name);
        }
        hashMap.put("jackpot", 0.0);
        hashMap.put("jackpotmsg", "&4JackPot: &6{amount}");
        hashMap.put("spin", "&a&lS&b&lP&c&lI&d&lN");
        hashMap.put("win", "&6{player}&a win &6{amount}&a in Slot Machine!");
        hashMap.put("lose", "&cYou lose!");
        hashMap.put("selfwin", "&aYou win!");
        return hashMap;
    }

    @Override
    public LinkedHashMap<String, String> registerDBStats(LinkedHashMap<String, String> linkedHashMap) {
        for (Items items : Items.values()) {
            linkedHashMap.put(items.rawName, "INT(10)");
        }
        linkedHashMap.put("spins", "INT(10)");
        linkedHashMap.put("moneyGained", "INT(10)");
        linkedHashMap.put("lose", "INT(10)");
        linkedHashMap.put("win", "INT(10)");
        return linkedHashMap;
    }

    public String getStat(ItemStack itemStack) {
        for (Items items : Items.values()) {
            if (!itemStack.getType().equals((Object)items.material)) continue;
            return items.rawName;
        }
        return "";
    }

    @Override
    public String getShortName() {
        return "slotmach";
    }

    @Override
    public String getGameInstructions() {
        return "Spin#Increment jackpot#And win";
    }

    static enum Items {
        DIAMOND(Material.DIAMOND, "diamond", "&bDiamond"),
        EMERALD(Material.EMERALD, "emerald", "&2Emerald"),
        STAR(Material.NETHER_STAR, "star", "&f&l&oStar"),
        IRON(Material.IRON_INGOT, "iron", "&7Iron");

        Material material;
        String rawName;
        String name;

        private Items(Material material, String string2, String string3) {
            this.material = material;
            this.rawName = string2;
            this.name = string3;
        }
    }
}

