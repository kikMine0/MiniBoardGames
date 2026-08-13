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

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedList;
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

public class MasterMind
extends InventoryGame {
    private int currentSlot = 45;
    private int attempt = 0;
    private int[] colors = new int[]{10, 11, 14, 4, 5};
    private List<Integer> playable = new ArrayList<Integer>();
    private List<Integer> resultZone = new ArrayList<Integer>();
    private LinkedList<Integer> primary = new LinkedList();
    private HashMap<Integer, Integer> clickColor = new HashMap();
    private UUID p;

    private static String colorToGlassPaneName(int colorId) {
        switch (colorId) {
            case 0: return "WHITE_STAINED_GLASS_PANE";
            case 4: return "YELLOW_STAINED_GLASS_PANE";
            case 5: return "LIME_STAINED_GLASS_PANE";
            case 7: return "GRAY_STAINED_GLASS_PANE";
            case 8: return "LIGHT_GRAY_STAINED_GLASS_PANE";
            case 10: return "PURPLE_STAINED_GLASS_PANE";
            case 11: return "BLUE_STAINED_GLASS_PANE";
            case 14: return "RED_STAINED_GLASS_PANE";
            case 15: return "BLACK_STAINED_GLASS_PANE";
            default: return "GRAY_STAINED_GLASS_PANE";
        }
    }

    private static int glassPaneToColorId(ItemStack item) {
        if (item == null) return -1;
        String name = item.getType().name();
        if (name.contains("WHITE_STAINED")) return 0;
        if (name.contains("YELLOW_STAINED")) return 4;
        if (name.contains("LIME_STAINED")) return 5;
        if (name.contains("GRAY_STAINED") && !name.contains("LIGHT_GRAY")) return 7;
        if (name.contains("LIGHT_GRAY_STAINED")) return 8;
        if (name.contains("PURPLE_STAINED")) return 10;
        if (name.contains("BLUE_STAINED") && !name.contains("LIGHT_BLUE")) return 11;
        if (name.contains("RED_STAINED")) return 14;
        if (name.contains("BLACK_STAINED")) return 15;
        if (name.contains("BROWN_STAINED")) return 12;
        return -1;
    }

    private static String dyeNameFromColorId(int colorId) {
        switch (colorId) {
            case 0: return "WHITE";
            case 4: return "YELLOW";
            case 5: return "LIME";
            case 7: return "GRAY";
            case 8: return "LIGHT_GRAY";
            case 10: return "PURPLE";
            case 11: return "BLUE";
            case 14: return "RED";
            case 15: return "BLACK";
            default: return "GRAY";
        }
    }

    private static String getChatColorFromColorId(int colorId) {
        switch (colorId) {
            case 0: return "f";
            case 4: return "e";
            case 5: return "a";
            case 7: return "7";
            case 8: return "8";
            case 10: return "5";
            case 11: return "9";
            case 14: return "c";
            case 15: return "0";
            default: return "7";
        }
    }

    public MasterMind() {
        for (int i = 0; i < 3; ++i) {
            int n;
            for (n = 0; n < 46; n += 9) {
                this.playable.add(n + i);
            }
            for (n = 4; n < 50; n += 9) {
                this.resultZone.add(n + i);
            }
        }
    }

    @Override
    public void onGameStart() {
        int n;
        for (Map.Entry entry : this.players.entrySet()) {
            this.p = (UUID)entry.getKey();
        }
        while (this.primary.size() != 3) {
            int n2 = this.getColor();
            if (this.primary.contains(n2)) continue;
            this.primary.add(n2);
        }
        int n3 = 6;
        for (n = 3; n < 49; n += 9) {
            this.sendToAllClients(MaterialFallback.LIGHT_GRAY_STAINED_GLASS_PANE.createItem(0, n3, "&0"), n);
            --n3;
        }
        for (n = 0; n < this.getGUISize(); ++n) {
            if (!this.playable.contains(n) && !this.resultZone.contains(n)) continue;
            this.sendToAllClients(MaterialFallback.GRAY_STAINED_GLASS_PANE.createItem(0, 1, "&0"), n);
        }
        for (n = 7; n < 53; n += 9) {
            this.sendToAllClients(MaterialFallback.BROWN_STAINED_GLASS_PANE.createItem(0, 1, "&0"), n);
        }
        n = 0;
        for (int i = 8; i < 54; i += 9) {
            if (i == 53) {
                this.sendToAllClients(MaterialFallback.BROWN_STAINED_GLASS_PANE.createItem(0, 1, "&0"), i);
            } else {
                this.sendToAllClients(this.createItem(Helper.getMaterialFallback2(colorToGlassPaneName(this.colors[n])), 0, 1, this.getStringNode("place", "{color}:" + this.getColorName(this.colors[n]))), i);
                this.clickColor.put(i, this.colors[n]);
            }
            ++n;
        }
    }

    @Override
    public void onPlayerClickOnGUI(InventoryClickEvent inventoryClickEvent) {
        inventoryClickEvent.setCancelled(true);
        if (this.clickColor.containsKey(inventoryClickEvent.getSlot())) {
            int n;
            int n2 = this.clickColor.get(inventoryClickEvent.getSlot());
            boolean bl = false;
            int n3 = 0;
            for (n = this.currentSlot; n < this.currentSlot + 3; ++n) {
                if (glassPaneToColorId(this.getItem(this.p, n)) == n2) {
                    bl = true;
                    break;
                }
                if (MaterialFallback.GRAY_STAINED_GLASS_PANE.compare(this.getItem(this.p, n))) break;
                ++n3;
            }
            if (!bl) {
                n = this.currentSlot + n3;
                this.sendToAllClients(this.createItem(Helper.getMaterialFallback2(colorToGlassPaneName(n2)), 0, 1, this.getStringNode("place", "{color}:" + this.getColorName(n2))), n);
                this.playSoundToAll(SoundHelper.UI_BUTTON_CLICK, 1.0f, 0.0f);
                this.incrementStat(this.p, this.getRawColorName(n2) + "Placed", 1);
                if (n3 == 2) {
                    this.playSoundToAll(SoundHelper.ENTITY_ARROW_HIT_PLAYER, 1.0f, 1.0f);
                    this.incrementStat(this.p, "linesCompleted", 1);
                    if (!this.check()) {
                        this.currentSlot -= 9;
                        n3 = 0;
                        if (this.currentSlot == -9) {
                            this.end(false);
                        }
                    }
                }
            }
        }
    }

    public boolean check() {
        int n;
        LinkedList<Integer> linkedList = new LinkedList<Integer>();
        for (int i = this.currentSlot; i < this.currentSlot + 3; ++i) {
            linkedList.add(glassPaneToColorId(this.getItem(this.p, i)));
        }
        ArrayList<Integer> arrayList = new ArrayList<Integer>();
        for (n = 0; n < 3; ++n) {
            if (this.primary.get(n) == linkedList.get(n)) {
                arrayList.add(15);
                continue;
            }
            if (this.primary.contains(linkedList.get(n))) {
                arrayList.add(0);
                continue;
            }
            arrayList.add(7);
        }
        n = this.currentSlot + 4;
        Collections.shuffle(arrayList);
        int[] nArray = new int[3];
        int[] nArray2 = new int[]{0, 7, 15};
        boolean bl = true;
        Iterator iterator = arrayList.iterator();
        while (iterator.hasNext()) {
            int n2 = (Integer)iterator.next();
            switch (n2) {
                case 0: {
                    nArray[0] = nArray[0] + 1;
                    break;
                }
                case 7: {
                    nArray[1] = nArray[1] + 1;
                    break;
                }
                case 15: {
                    nArray[2] = nArray[2] + 1;
                }
            }
            if (n2 == 15) continue;
            bl = false;
        }
        for (int i = 0; i < nArray.length; ++i) {
            if (nArray2[i] == 7 || nArray[i] == 0) continue;
            this.setItemWithZeroOrOneAll(this.createItem(Helper.getMaterialFallback2(colorToGlassPaneName(nArray2[i])), 0, nArray[i], "&0"), n);
            ++n;
        }
        ++this.attempt;
        if (bl) {
            this.end(true);
        }
        return bl;
    }

    public void end(boolean bl) {
        if (bl) {
            this.sendTitleAll(this.getStringNode("win.title", new String[0]), this.getStringNode("win.sub", "{attempt}:" + this.attempt));
            this.incrementStat(this.p, "wins", 1);
            Helper.spawnFirework(Bukkit.getPlayer((UUID)this.p).getLocation(), 5);
        } else {
            this.sendTitleAll(this.getStringNode("lose.title", new String[0]), this.getStringNode("lose.sub", new String[0]));
            this.incrementStat(this.p, "lose", 1);
        }
        this.sendChatMessageAll(this.getStringNode("end.code", new String[0]));
        String string = "";
        Iterator iterator = this.primary.iterator();
        while (iterator.hasNext()) {
            int n = (Integer)iterator.next();
            string = string + "&" + getChatColorFromColorId(n) + "\u2588";
        }
        this.sendChatMessageAll(string);
        this.sendChatMessageAll(this.getStringNode("end.board", new String[0]));
        for (int i = 0; i < 46; i += 9) {
            String string2 = "";
            for (int j = 0; j < 7; ++j) {
                ItemStack itemStack = this.getItem(this.p, i + j);
                int s = glassPaneToColorId(itemStack);
                string2 = s == 8 ? string2 + " " : (s == 0 || s == 15 ? string2 + "&" + (s == 15 ? "7" : getChatColorFromColorId(s)) + "" + this.getItem(this.p, i + j).getAmount() : string2 + "&" + getChatColorFromColorId(s) + "\u2588");
            }
            this.sendChatMessageAll(string2);
        }
        if (bl) {
            this.endGame(true, Bukkit.getPlayer((UUID)this.p));
        } else {
            this.endGame(true, new Player[0]);
        }
    }

    public String getColorName(int n) {
        switch (n) {
            case 10: {
                return this.getStringNode("colors.purple", new String[0]);
            }
            case 11: {
                return this.getStringNode("colors.blue", new String[0]);
            }
            case 14: {
                return this.getStringNode("colors.red", new String[0]);
            }
            case 4: {
                return this.getStringNode("colors.yellow", new String[0]);
            }
            case 5: {
                return this.getStringNode("colors.green", new String[0]);
            }
        }
        return "";
    }

    public String getRawColorName(int n) {
        switch (n) {
            case 10: {
                return "purple";
            }
            case 11: {
                return "blue";
            }
            case 14: {
                return "red";
            }
            case 4: {
                return "yellow";
            }
            case 5: {
                return "green";
            }
        }
        return "";
    }

    public int getColor() {
        return this.colors[new Random().nextInt(this.colors.length)];
    }

    @Override
    public String getName() {
        return "MasterMind";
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
        return ChatColor.BLUE;
    }

    @Override
    public int getGUISize() {
        return 54;
    }

    @Override
    public HashMap<String, Object> registerConfigNodes(HashMap<String, Object> hashMap) {
        hashMap.put("colors.purple", "&d&lPurple");
        hashMap.put("colors.blue", "&9&lBlue");
        hashMap.put("colors.red", "&c&lRed");
        hashMap.put("colors.yellow", "&e&lYellow");
        hashMap.put("colors.green", "&a&lGreen");
        hashMap.put("place", "&6Place &r{color} &6code!");
        hashMap.put("win.title", "&aYou win!");
        hashMap.put("win.sub", "&6In {attempt} attempts");
        hashMap.put("lose.title", "&aYou lose!");
        hashMap.put("lose.sub", "");
        hashMap.put("end.code", "&6Code:");
        hashMap.put("end.board", "&6Board:");
        return hashMap;
    }

    @Override
    public LinkedHashMap<String, String> registerDBStats(LinkedHashMap<String, String> linkedHashMap) {
        linkedHashMap.put("wins", "INT(10)");
        linkedHashMap.put("lose", "INT(10)");
        linkedHashMap.put("purplePlaced", "INT(10)");
        linkedHashMap.put("bluePlaced", "INT(10)");
        linkedHashMap.put("redPlaced", "INT(10)");
        linkedHashMap.put("yellowPlaced", "INT(10)");
        linkedHashMap.put("greenPlaced", "INT(10)");
        linkedHashMap.put("linesCompleted", "INT(10)");
        return linkedHashMap;
    }

    @Override
    public ItemStack getItemIcon() {
        return new ItemStack(Material.ROTTEN_FLESH);
    }

    @Override
    public String getGameInstructions() {
        return "One random code generates#Then you need to guess it#When you complete one code#it go to be checked#and you go to get the results#&8Black Mark: one color is in the same position#&fWhite Mark: one color is in the code#&fbut no in the position#&7Gray: the color isn't in the code#Note: the result don't have order#Note: The colors can't be repeated";
    }

    @Override
    public String getShortName() {
        return "mastermd";
    }
}

