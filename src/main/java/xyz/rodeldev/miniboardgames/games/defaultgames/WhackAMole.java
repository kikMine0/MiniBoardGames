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

public class WhackAMole
extends InventoryGame {
    private TimerAPI timer = new TimerAPI(60000L);
    private List<Integer> slots = new ArrayList<Integer>();
    private int points = 0;
    private UUID player;

    public WhackAMole() {
        this.slots.add(10);
        this.slots.add(12);
        this.slots.add(14);
        this.slots.add(16);
    }

    @Override
    public void onGameStart() {
        for (int i = 0; i < this.getGUISize(); ++i) {
            if (this.slots.contains(i) || i == 22) continue;
            this.sendToAllClients(this.getCover(), i);
        }
        for (Map.Entry entry : this.players.entrySet()) {
            this.player = (UUID)entry.getKey();
        }
        this.timer.start();
        this.fscore();
    }

    public void fscore() {
        this.setInventoryTitle(this.getSinglePlayer(), this.getStringNode("title", "{score}:" + this.points));
    }

    @Override
    public void onPlayerClickOnGUI(InventoryClickEvent inventoryClickEvent) {
        inventoryClickEvent.setCancelled(true);
        inventoryClickEvent.setCursor(new ItemStack(Material.AIR));
        if (inventoryClickEvent.getCurrentItem() != null && inventoryClickEvent.getCurrentItem().hasItemMeta() && inventoryClickEvent.getCurrentItem().getItemMeta().hasDisplayName() && inventoryClickEvent.getCurrentItem().getItemMeta().getDisplayName().equals(this.getStringNode("smash", new String[0])) && this.slots.contains(inventoryClickEvent.getSlot())) {
            this.points += inventoryClickEvent.getCurrentItem().getAmount();
            if (inventoryClickEvent.getCurrentItem().getType() == Material.COOKIE) {
                SoundHelper.ENTITY_ARROW_HIT_PLAYER.play((Player)inventoryClickEvent.getWhoClicked(), 1.0f, 1.0f);
            } else if (inventoryClickEvent.getCurrentItem().getType().name().contains("HEAD") || inventoryClickEvent.getCurrentItem().getType().name().contains("SKULL")) {
                String typeName = inventoryClickEvent.getCurrentItem().getType().name();
                if (typeName.contains("SKELETON") && !typeName.contains("WITHER")) {
                    SoundHelper.ENTITY_SKELETON_DEATH.play((Player)inventoryClickEvent.getWhoClicked(), 1.0f, 1.0f);
                } else if (typeName.contains("WITHER")) {
                    SoundHelper.ENTITY_SKELETON_DEATH.play((Player)inventoryClickEvent.getWhoClicked(), 1.0f, 1.0f);
                } else if (typeName.contains("ZOMBIE")) {
                    SoundHelper.ENTITY_ZOMBIE_DEATH.play((Player)inventoryClickEvent.getWhoClicked(), 1.0f, 1.0f);
                } else if (typeName.contains("PLAYER")) {
                    SoundHelper.ENTITY_ZOMBIE_INFECT.play((Player)inventoryClickEvent.getWhoClicked(), 1.0f, 1.0f);
                } else if (typeName.contains("CREEPER")) {
                    SoundHelper.ENTITY_CREEPER_DEATH.play((Player)inventoryClickEvent.getWhoClicked(), 1.0f, 1.0f);
                }
            }
            this.incrementStat(this.player, "coins", inventoryClickEvent.getCurrentItem().getAmount());
            this.removeItem(this.player, inventoryClickEvent.getSlot());
            this.incrementStat(this.player, "mobsSmashed", 1);
            this.fscore();
        }
    }

    @Override
    public void loop() {
        int n;
        java.util.Iterator<Integer> iter;
        this.sendToAllClients(this.timer.getItemTimer(), 22);
        if (new Random().nextInt(10) == 0) {
            iter = this.slots.iterator();
            while (iter.hasNext()) {
                n = iter.next();
                this.removeItem(this.player, n);
            }
        }
        if (new Random().nextInt(5) == 0) {
            boolean bl;
            iter = this.slots.iterator();
            while (iter.hasNext()) {
                n = iter.next();
                this.removeItem(this.player, n);
            }
            int[] skinIds = new int[]{0, 1, 2, 4};
            MaterialFallback[] materialFallbackArray = new MaterialFallback[]{MaterialFallback.SKELETON_SKULL, MaterialFallback.WITHER_SKELETON_SKULL, MaterialFallback.ZOMBIE_HEAD, MaterialFallback.CREEPER_HEAD};
            int n2 = new Random().nextInt(5);
            if (new Random().nextInt(4) == 0) {
                n2 += new Random().nextInt(3);
            }
            boolean bl2 = Helper.getMonth() == 9;
            boolean bl3 = bl = Helper.getMonth() == 11;
            if (bl) {
                this.sendToAllClients(this.createItem(Material.COOKIE, 0, n2, this.getStringNode("smash", new String[0])), this.slots.get(new Random().nextInt(this.slots.size())));
            } else if (bl2) {
                this.sendToAllClients(Helper.headizer("MHF_Pumpkin", MaterialFallback.PLAYER_HEAD.createItem(0, n2, this.getStringNode("smash", new String[0]))), this.slots.get(new Random().nextInt(this.slots.size())));
            } else {
                int n3 = Helper.random.nextInt(skinIds.length);
                this.sendToAllClients(materialFallbackArray[n3].createItem(skinIds[n3], n2, this.getStringNode("smash", new String[0])), this.slots.get(new Random().nextInt(this.slots.size())));
            }
        }
        if (this.timer.isFinished()) {
            this.end();
        }
        this.sendToAllClients(this.createItem(Material.EGG, 0, Math.min(this.points, 64), this.getStringNode("points", "{points}:" + this.points)), 4);
    }

    public void end() {
        if (this.getConfigNode("broadcast", Boolean.class).booleanValue()) {
            this.sendChatBroadcast(this.getStringNode("broadcastmsg", "{player}:" + Bukkit.getPlayer((UUID)this.player).getName(), "{points}:" + this.points));
        } else {
            this.sendChatMessageAll(this.getStringNode("broadcastmsg", "{player}:" + Bukkit.getPlayer((UUID)this.player).getName(), "{points}:" + this.points));
        }
        this.endGame(true, Bukkit.getPlayer((UUID)this.player));
        Helper.spawnFirework(Bukkit.getPlayer((UUID)this.player).getLocation(), 5);
    }

    @Override
    public String getName() {
        return "WhackAMole";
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
        return new ItemStack(Material.DIAMOND_PICKAXE);
    }

    @Override
    public ChatColor getMinigameNameColor() {
        return ChatColor.DARK_GREEN;
    }

    @Override
    public int getGUISize() {
        return 27;
    }

    @Override
    public HashMap<String, Object> registerConfigNodes(HashMap<String, Object> hashMap) {
        hashMap.put("smash", "&aSmash!");
        hashMap.put("broadcastmsg", "&6{player} wins {points} points in WhackAMole");
        hashMap.put("broadcast", true);
        hashMap.put("points", "&6{points} points!");
        hashMap.put("title", "&cWhackAMole: &aScore: {score}");
        return hashMap;
    }

    @Override
    public LinkedHashMap<String, String> registerDBStats(LinkedHashMap<String, String> linkedHashMap) {
        linkedHashMap.put("mobsSmashed", "INT(10)");
        linkedHashMap.put("coins", "INT(10)");
        return linkedHashMap;
    }

    @Override
    public String getGameInstructions() {
        return "Smash the most possible skulls#in 60 seconds";
    }

    @Override
    public String getShortName() {
        return "whackamo";
    }
}

