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
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.SplittableRandom;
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

public class CoinFlip
extends InventoryGame {
    UUID[] p = new UUID[2];
    String[] t = new String[2];
    String[] ht = new String[]{"heads", "tails"};
    String rs = "nil";
    TimerAPI timer = new TimerAPI(20000L);

    @Override
    public void onGameStart() {
        int n = 0;
        Iterator iterator = this.players.keySet().iterator();
        while (iterator.hasNext()) {
            UUID uUID;
            this.p[n] = uUID = (UUID)iterator.next();
            this.t[n] = "nil";
            ++n;
        }
        this.rs = this.ht[new SplittableRandom().nextInt(this.ht.length)];
        this.fillAll(this.getCover());
        this.sendToAllClients(this.generateItem("heads"), 10);
        this.sendToAllClients(this.generateItem("tails"), 16);
        this.sendToAllClients(MaterialFallback.NETHER_WART.createItem(0, 1, this.getStringNode("select", new String[0])), 13);
        this.timer.start();
    }

    @Override
    public void loop() {
        this.sendToAllClients(this.timer.getItemTimer(), 26);
        if (this.timer.isFinished()) {
            for (int i = 0; i < this.t.length; ++i) {
                if (!this.t[i].equals("nill")) continue;
                this.t[i] = this.ht[new SplittableRandom().nextInt(this.ht.length)];
            }
            this.go();
        }
    }

    public void go() {
        boolean bl = this.t[0].equals(this.rs);
        boolean bl2 = this.t[1].equals(this.rs);
        ArrayList<Player> arrayList = new ArrayList<Player>();
        if (bl && bl2) {
            this.sendTitleAll(this.getStringNode("tie.title", new String[0]), this.getStringNode("tie.win", new String[0]));
            this.incrementStat(this.p[0], this.rs + "Winned", 1);
            this.incrementStat(this.p[1], this.rs + "Winned", 1);
            Helper.spawnFirework(Bukkit.getPlayer((UUID)this.p[0]).getLocation(), 3);
            Helper.spawnFirework(Bukkit.getPlayer((UUID)this.p[1]).getLocation(), 3);
            arrayList.add(Bukkit.getPlayer((UUID)this.p[0]));
            arrayList.add(Bukkit.getPlayer((UUID)this.p[1]));
        } else if (!bl && !bl2) {
            this.sendTitleAll(this.getStringNode("tie.title", new String[0]), this.getStringNode("tie.lose", new String[0]));
        } else {
            this.sendTitle(this.getStringNode("win.self", new String[0]), this.getStringNode("result", "{result}:" + this.getStringNode(this.rs, new String[0])), this.p[bl ? 0 : 1]);
            this.sendTitle(this.getStringNode("win.other", "{name}:" + Bukkit.getPlayer((UUID)this.p[bl ? 0 : 1]).getDisplayName()), this.getStringNode("result", "{result}:" + this.getStringNode(this.rs, new String[0])), this.p[bl ? 1 : 0]);
            Helper.spawnFirework(Bukkit.getPlayer((UUID)this.p[bl ? 0 : 1]).getLocation(), 3);
            this.incrementStat(this.p[bl ? 0 : 1], this.rs + "Winned", 1);
            arrayList.add(Bukkit.getPlayer((UUID)this.p[bl ? 0 : 1]));
        }
        this.endGame(true, arrayList.toArray(new Player[0]));
        this.playSoundToAll(SoundHelper.BLOCK_NOTE_PLING, 1.0f, 1.0f);
    }

    @Override
    public void onPlayerClickOnGUI(InventoryClickEvent inventoryClickEvent) {
        int n = this.getPlayer(inventoryClickEvent.getWhoClicked().getUniqueId());
        if (this.t[n].equals("nil")) {
            String string = "nil";
            if (inventoryClickEvent.getSlot() == 10) {
                string = "heads";
            } else if (inventoryClickEvent.getSlot() == 16) {
                string = "tails";
            } else {
                return;
            }
            Helper.glowItem(true, inventoryClickEvent.getCurrentItem());
            this.playSound(inventoryClickEvent.getWhoClicked().getUniqueId(), SoundHelper.ENTITY_ARROW_HIT_PLAYER, 1.0f, 1.0f);
            this.t[n] = string;
            this.incrementStat(inventoryClickEvent.getWhoClicked().getUniqueId(), string + "Bets", 1);
            if (this.t[0] != "nil" && this.t[1] != "nil") {
                this.go();
            }
        }
    }

    public int getPlayer(UUID uUID) {
        return this.p[0].equals(uUID) ? 0 : 1;
    }

    public ItemStack generateSpecial(String string, UUID uUID) {
        return Helper.glowItem(string.equals(this.t[this.getPlayer(uUID)]), this.generateItem(string));
    }

    public ItemStack generateItem(String string) {
        return this.createItem(Material.GOLD_NUGGET, 0, 1, this.getStringNode(string, new String[0]));
    }

    @Override
    public HashMap<String, Object> registerConfigNodes(HashMap<String, Object> hashMap) {
        hashMap.put("select", "&aSelect side");
        hashMap.put("heads", "&6Heads");
        hashMap.put("tails", "&4Tails");
        hashMap.put("win.self", "&aYou win");
        hashMap.put("win.other", "&6{name}&a win!");
        hashMap.put("result", "&aWith {result}");
        hashMap.put("tie.title", "&4Tie");
        hashMap.put("tie.win", "&cBoth wins");
        hashMap.put("tie.lose", "&cBoth lose");
        return hashMap;
    }

    @Override
    public LinkedHashMap<String, String> registerDBStats(LinkedHashMap<String, String> linkedHashMap) {
        linkedHashMap.put("headsWinned", "INT(10)");
        linkedHashMap.put("tailsWinned", "INT(10)");
        linkedHashMap.put("headsBets", "INT(10)");
        linkedHashMap.put("tailsBets", "INT(10)");
        return linkedHashMap;
    }

    @Override
    public String getName() {
        return "CoinFlip";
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
    public ItemStack getItemIcon() {
        return new ItemStack(Material.GOLD_NUGGET);
    }

    @Override
    public ChatColor getMinigameNameColor() {
        return ChatColor.GOLD;
    }

    @Override
    public String getGameInstructions() {
        return "Flip a coin#And test your luck#With your friends";
    }

    @Override
    public int getGUISize() {
        return 27;
    }

    @Override
    public String getShortName() {
        return "coinflip";
    }
}

