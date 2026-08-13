/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.Bukkit
 *  org.bukkit.ChatColor
 *  org.bukkit.DyeColor
 *  org.bukkit.Material
 *  org.bukkit.block.banner.Pattern
 *  org.bukkit.block.banner.PatternType
 *  org.bukkit.entity.Player
 *  org.bukkit.event.inventory.InventoryAction
 *  org.bukkit.event.inventory.InventoryClickEvent
 *  org.bukkit.inventory.ItemStack
 */
package xyz.rodeldev.miniboardgames.games.defaultgames;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.List;
import java.util.Map;
import java.util.SplittableRandom;
import java.util.UUID;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.DyeColor;
import org.bukkit.Material;
import org.bukkit.block.banner.Pattern;
import org.bukkit.block.banner.PatternType;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryAction;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;
import xyz.rodeldev.miniboardgames.configuration.ConfigurationManager;
import xyz.rodeldev.miniboardgames.games.InventoryGame;
import xyz.rodeldev.miniboardgames.utils.BannerBuilder;
import xyz.rodeldev.miniboardgames.utils.ChronoAPI;
import xyz.rodeldev.miniboardgames.utils.Helper;
import xyz.rodeldev.miniboardgames.utils.SoundHelper;

public class Minesweeper
extends InventoryGame {
    double bp = 0.2;
    int rbombs = 10;
    Mode mode = Mode.NONE;
    boolean canInteract = true;
    HashMap<Integer, Boolean> board = new HashMap();
    UUID player;
    ChronoAPI chrono = new ChronoAPI();
    boolean generated = false;
    SplittableRandom random = new SplittableRandom();

    @Override
    public void onGameStart() {
        int n;
        this.chrono.start();
        for (Object object : this.players.keySet()) {
            this.player = (UUID) object;
        }
        for (n = 0; n < this.getGUISize(); ++n) {
            if (n == 8 || n == 17 || n == 26 || n == 35 || n == 44) continue;
            this.board.put(n, false);
        }
        for (n = 0; n < this.getGUISize(); ++n) {
            if (n == 8 || n == 17 || n == 26 || n == 35 || n == 44) continue;
            this.sendToAllClients(this.getCover(), n);
        }
        ItemStack itemStack = this.createItem(Material.OAK_SIGN, 0, 1, this.getStringNode("help.title", new String[0]));
        Helper.glowItem(true, itemStack);
        for (String string : (List<String>) this.getConfigList("help.body")) {
            Helper.addLore(itemStack, string);
        }
        this.sendToAllClients(itemStack, 26);
        this.setInventoryTitle(this.getSinglePlayer(), this.getStringNode("title", "{unlocked}:0", "{total}:30"));
    }

    @Override
    public void onPlayerClickOnGUI(InventoryClickEvent inventoryClickEvent) {
        if (!this.generated) {
            while (this.rbombs > 0) {
                for (Map.Entry<Integer, Boolean> entry : this.board.entrySet()) {
                    if (entry.getValue().booleanValue() || !(this.random.nextDouble() < this.bp) || this.rbombs <= 0 || entry.getKey().intValue() == inventoryClickEvent.getSlot()) continue;
                    this.board.put(entry.getKey(), true);
                    --this.rbombs;
                }
            }
            this.generated = true;
        }
        inventoryClickEvent.setCancelled(true);
        if (this.canInteract) {
            if (inventoryClickEvent.getAction() == InventoryAction.NOTHING || inventoryClickEvent.getAction() == InventoryAction.CLONE_STACK) {
                inventoryClickEvent.setCursor(null);
                if (this.getQuestion().equals((Object)inventoryClickEvent.getCurrentItem())) {
                    this.sendToAllClients(this.getCover(), inventoryClickEvent.getSlot());
                } else if (this.getFlag().equals((Object)inventoryClickEvent.getCurrentItem())) {
                    this.sendToAllClients(this.getQuestion(), inventoryClickEvent.getSlot());
                } else if (this.getCover().equals((Object)inventoryClickEvent.getCurrentItem())) {
                    this.sendToAllClients(this.getFlag(), inventoryClickEvent.getSlot());
                    this.incrementStat(this.player, "flags", 1);
                }
            } else if (this.board.containsKey(inventoryClickEvent.getSlot())) {
                if (this.board.get(inventoryClickEvent.getSlot()).booleanValue()) {
                    this.lose();
                } else {
                    this.unlock(inventoryClickEvent.getSlot());
                }
            }
        }
        this.testWin();
    }

    @Override
    public void loop() {
        this.sendToAllClients(this.chrono.getItem(), 44);
    }

    public void showAll() {
        for (Map.Entry<Integer, Boolean> entry : this.board.entrySet()) {
            if (this.getFlag().equals((Object)this.getItem(this.player, entry.getKey()))) {
                this.sendToAllClients(this.getCover(), entry.getKey());
            }
            if (entry.getValue().booleanValue()) {
                this.sendToAllClients(this.getBomb(), entry.getKey());
                continue;
            }
            if (!this.getCover().equals((Object)this.getItem(this.player, entry.getKey()))) continue;
            this.unlock(entry.getKey());
        }
    }

    public List<ItemStack> getNearby(int n) {
        ArrayList<ItemStack> arrayList = new ArrayList<ItemStack>();
        for (int n2 : this.getNear(n)) {
            if (!this.board.containsKey(n2)) continue;
            arrayList.add(this.getItem(this.player, n2));
        }
        return arrayList;
    }

    public List<Integer> getNear(int n) {
        ArrayList<Integer> arrayList = new ArrayList<Integer>();
        arrayList.add(n - 10);
        arrayList.add(n - 8);
        arrayList.add(n - 9);
        arrayList.add(n - 1);
        arrayList.add(n + 1);
        arrayList.add(n + 8);
        arrayList.add(n + 9);
        arrayList.add(n + 10);
        return arrayList;
    }

    public void testWin() {
        if (this.canInteract) {
            int n = 0;
            int n2 = 0;
            boolean bl = true;
            for (Map.Entry<Integer, Boolean> entry : this.board.entrySet()) {
                if (!entry.getValue().booleanValue() && this.getCover().equals((Object)this.getItem(this.player, entry.getKey())) || !entry.getValue().booleanValue() && this.getFlag().equals((Object)this.getItem(this.player, entry.getKey()))) {
                    bl = false;
                }
                if (entry.getValue().booleanValue()) continue;
                ++n;
                if (!this.getCover().equals((Object)this.getItem(this.player, entry.getKey())) && !this.getFlag().equals((Object)this.getItem(this.player, entry.getKey()))) continue;
                ++n2;
            }
            this.setInventoryTitle(this.getSinglePlayer(), this.getStringNode("title", "{unlocked}:" + (n - n2), "{total}:" + n));
            if (bl) {
                this.win();
            }
        }
    }

    public void win() {
        this.playSoundToAll(SoundHelper.ENTITY_PLAYER_LEVELUP, 1.0f, 1.0f);
        this.canInteract = false;
        this.showAll();
        this.displayBoard();
        long l = this.getOnlinePlayerStat(this.player, "record");
        long l2 = this.chrono.getSpendedTime();
        if (l2 < l || l < 1L) {
            this.sendChatMessageAll(Helper.format(ConfigurationManager.getConfigNode("mbg.recordnew", String.class), "{old}:" + (double)l / 1000.0 + "s", "{new}:" + (double)l2 / 1000.0 + "s"));
            this.setRecord(this.player, l2);
        }
        this.incrementStat(this.player, "wins", 1);
        if (this.getConfigNode("win.broadcast", Boolean.class).booleanValue()) {
            this.sendChatBroadcast(this.getStringNodeFixed("win.message", "{time}::" + this.chrono.getReadableTime(), "{player}::" + Bukkit.getPlayer((UUID)this.player).getName()));
        }
        Helper.spawnFirework(Bukkit.getPlayer((UUID)this.player).getLocation(), 8);
        this.waitTime(new Runnable(){

            @Override
            public void run() {
                Minesweeper.this.endGame(true, Bukkit.getPlayer((UUID)Minesweeper.this.player));
            }
        }, 60L);
    }

    public void lose() {
        this.playSoundToAll(SoundHelper.ENTITY_GENERIC_EXPLODE, 1.0f, 2.0f);
        this.canInteract = false;
        this.incrementStat(this.player, "lose", 1);
        this.showAll();
        this.displayBoard();
        this.waitTime(new Runnable(){

            @Override
            public void run() {
                Minesweeper.this.endGame(true, new Player[0]);
            }
        }, 60L);
    }

    public void displayBoard() {
        for (int i = 0; i < 37; i += 9) {
            String string = "";
            for (int j = 0; j < 9; ++j) {
                int n = i + j;
                if (!this.board.containsKey(n)) continue;
                ItemStack itemStack = this.getItem(this.player, n);
                string = this.getBomb().equals((Object)itemStack) ? string + "&8\u2739" : (this.getFlag().equals((Object)itemStack) ? string + "&2\u261f" : string + itemStack.getItemMeta().getDisplayName());
            }
            this.sendChatMessageAll(string);
        }
    }

    public void unlock(int n) {
        int n2 = 0;
        for (int n3 : this.getNear(n)) {
            if (!this.board.containsKey(n3) || !this.board.get(n3).booleanValue()) continue;
            ++n2;
        }
        if (n2 == 0) {
            this.sendToAllClients(this.getNumber(0), n);
            for (int n3 : this.getNear(n)) {
                if (!this.board.containsKey(n3)) continue;
                ItemStack itemStack = this.getItem(this.player, n3);
                if (!this.getCover().equals((Object)itemStack)) continue;
                this.unlock(n3);
            }
        } else {
            this.sendToAllClients(this.getNumber(n2), n);
        }
        this.incrementStat(this.player, "clicks", 1);
    }

    public boolean isZero(ItemStack itemStack) {
        return itemStack != null && itemStack.getType().name().contains("BANNER") && itemStack.hasItemMeta() && itemStack.getItemMeta().hasDisplayName() && itemStack.getItemMeta().getDisplayName().contains("0");
    }

    public ItemStack getFlag() {
        return Helper.setItemName(BannerBuilder.build(Helper.getSilverDye(), new Pattern(DyeColor.RED, PatternType.SQUARE_TOP_LEFT), new Pattern(DyeColor.RED, PatternType.STRIPE_CENTER), new Pattern(DyeColor.BLACK, PatternType.TRIANGLE_BOTTOM), new Pattern(Helper.getSilverDye(), PatternType.BORDER)), this.getStringNode("flag", new String[0]));
    }

    public ItemStack getQuestion() {
        return Helper.setItemName(BannerBuilder.buildCharacter("?", DyeColor.WHITE, DyeColor.BLACK), this.getStringNode("question", new String[0]));
    }

    public ItemStack getTile() {
        return Helper.setItemName(BannerBuilder.build(Helper.getSilverDye(), new Pattern[0]), this.getStringNode("tile", new String[0]));
    }

    public ItemStack getBomb() {
        return this.createItem(Material.TNT, 0, 1, this.getStringNode("bomb", new String[0]));
    }

    public ItemStack getNumber(int n) {
        return Helper.setItemName(BannerBuilder.buildCharacter(String.valueOf(n), Helper.getSilverDye(), NumberColor.getFromNumber((int)n).color), "&" + Helper.getChatColorFromDye(NumberColor.getFromNumber((int)n).color) + String.valueOf(n));
    }

    @Override
    public String getName() {
        return "Minesweeper";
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
        return ChatColor.DARK_GRAY;
    }

    @Override
    public HashMap<String, Object> registerConfigNodes(HashMap<String, Object> hashMap) {
        hashMap.put("help.title", "&6&lControls");
        hashMap.put("help.body", new String[]{"&cClick for hunt mine", "&cMouse Wheel for flag"});
        hashMap.put("flag", "&2Flag");
        hashMap.put("question", "&dTemp");
        hashMap.put("bomb", "&4Bomb");
        hashMap.put("tile", "&7Tile");
        hashMap.put("win.broadcast", true);
        hashMap.put("win.message", "{player} wins on Minesweeper in {time}");
        hashMap.put("title", "&cMinesweeper: &a{unlocked}/{total}");
        return hashMap;
    }

    @Override
    public LinkedHashMap<String, String> registerDBStats(LinkedHashMap<String, String> linkedHashMap) {
        linkedHashMap.put("flags", "INT(10)");
        linkedHashMap.put("clicks", "INT(10)");
        linkedHashMap.put("wins", "INT(10)");
        linkedHashMap.put("lose", "INT(10)");
        linkedHashMap.put("record", "BIGINT(32)");
        return linkedHashMap;
    }

    @Override
    public boolean isRecordTime() {
        return true;
    }

    @Override
    public int getGUISize() {
        return 45;
    }

    @Override
    public ItemStack getItemIcon() {
        return new ItemStack(Material.TNT);
    }

    @Override
    public String getGameInstructions() {
        return "Start finding mines#The numbers mark the#mines around (1)#in all directions#included diagonal#then you need to find#the slots are not mine#you can use central mouse button#for add flag#When you have all no-mine slots finded#you win!";
    }

    @Override
    public String getShortName() {
        return "mineswee";
    }

    static enum Mode {
        NONE,
        SMALL,
        BIG;

    }

    static enum NumberColor {
        ZERO(0, Helper.getSilverDye()),
        ONE(1, DyeColor.LIGHT_BLUE),
        TWO(2, DyeColor.GREEN),
        THREE(3, DyeColor.RED),
        FOUR(4, DyeColor.BLUE),
        FIVE(5, DyeColor.ORANGE),
        SIX(6, DyeColor.CYAN),
        SEVEN(7, DyeColor.BLACK),
        EIGHT(8, DyeColor.GRAY);

        int number;
        DyeColor color;

        private NumberColor(int n2, DyeColor dyeColor) {
            this.number = n2;
            this.color = dyeColor;
        }

        public static NumberColor getFromNumber(int n) {
            for (NumberColor numberColor : NumberColor.values()) {
                if (numberColor.number != n) continue;
                return numberColor;
            }
            return null;
        }
    }
}

