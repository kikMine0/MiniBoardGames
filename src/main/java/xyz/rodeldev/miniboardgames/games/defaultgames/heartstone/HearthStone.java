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
 *  org.bukkit.event.inventory.InventoryClickEvent
 *  org.bukkit.inventory.ItemFlag
 *  org.bukkit.inventory.ItemStack
 *  org.bukkit.inventory.meta.ItemMeta
 *  org.bukkit.plugin.Plugin
 *  org.bukkit.scheduler.BukkitRunnable
 */
package xyz.rodeldev.miniboardgames.games.defaultgames.heartstone;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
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
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitRunnable;
import xyz.rodeldev.miniboardgames.MBG;
import xyz.rodeldev.miniboardgames.games.InventoryGame;
import xyz.rodeldev.miniboardgames.games.defaultgames.heartstone.HearthStoneCard;
import xyz.rodeldev.miniboardgames.games.defaultgames.heartstone.HearthStoneCards;
import xyz.rodeldev.miniboardgames.utils.BannerBuilder;
import xyz.rodeldev.miniboardgames.utils.Helper;
import xyz.rodeldev.miniboardgames.utils.MaterialFallback;
import xyz.rodeldev.miniboardgames.utils.SoundHelper;

public class HearthStone
extends InventoryGame {
    UUID[] p;
    HashMap<UUID, Map.Entry<Integer, Integer>> heroes = new HashMap();
    List<Integer> special = new ArrayList<Integer>();
    List<Integer> cardSpace = new ArrayList<Integer>();
    List<Integer> turnCards = new ArrayList<Integer>();
    List<Integer> minionSlots = new ArrayList<Integer>();
    ItemStack attack = null;
    int attackSlot = 0;
    HearthStoneCards cardDeck = new HearthStoneCards();
    int turn;
    int maxMana = 1;
    boolean end = false;

    public HearthStone() {
        this.special.addAll(Arrays.asList(4, 49, 2, 47, 6, 51, 53));
        for (int i = 9; i < 37; i += 9) {
            for (int j = 0; j < 9; ++j) {
                int n = i + j;
                this.special.add(n);
                if (i == 9 || i == 36) {
                    this.cardSpace.add(n);
                }
                if (i == 36) {
                    this.turnCards.add(n);
                }
                if (i != 27) continue;
                this.minionSlots.add(n);
            }
        }
    }

    @Override
    public void onGameStart() {
        this.turn = new SplittableRandom().nextInt(1);
        this.p = this.players.keySet().toArray(new UUID[0]);
        this.cardDeck = new HearthStoneCards();
        ArrayList<HearthStoneCard> arrayList = new ArrayList<HearthStoneCard>();
        for (final HearthStoneCard entry : this.cardDeck.cards) {
            String string = entry.getRawName() + ".";
            final String string2 = this.getStringNode(string + "name", new String[0]);
            final int n = this.getConfigNode(string + "mana", Integer.class);
            final int n2 = this.getConfigNode(string + "heal", Integer.class);
            final int n3 = this.getConfigNode(string + "damage", Integer.class);
            arrayList.add(new HearthStoneCard(){

                @Override
                public SoundHelper getSound() {
                    return entry.getSound();
                }

                @Override
                public String getName() {
                    return string2;
                }

                @Override
                public int getMana() {
                    return n;
                }

                @Override
                public int getHeal() {
                    return n2;
                }

                @Override
                public int getDamage() {
                    return n3;
                }

                @Override
                public ItemStack getCard() {
                    return entry.getCard();
                }

                @Override
                public String dbName() {
                    return HearthStoneCards.getDBName(entry.getName());
                }
            });
        }
        this.cardDeck.cards.clear();
        this.cardDeck.cards.addAll(arrayList);
        for (int i = 0; i < this.getGUISize(); ++i) {
            if (!this.special.contains(i)) {
                this.sendToAllClients(this.getCover(), i);
            }
            if (!this.cardSpace.contains(i)) continue;
            this.sendToAllClients(this.getNewCover(), i);
        }
        for (Map.Entry entry : this.players.entrySet()) {
            this.heroes.put((UUID)entry.getKey(), Helper.entryBuilder(Math.min(64, this.getConfigNode("health", Integer.class)), 1));
            this.drawCard((UUID)entry.getKey(), 4);
        }
        this.setHead();
        for (Map.Entry entry : this.players.entrySet()) {
            this.orderCards((UUID)entry.getKey());
        }
        this.fturn();
    }

    @Override
    public void onPlayerClickOnGUI(InventoryClickEvent inventoryClickEvent) {
        HearthStoneCard hearthStoneCard;
        inventoryClickEvent.setCancelled(true);
        if (this.end) {
            return;
        }
        UUID uUID = inventoryClickEvent.getWhoClicked().getUniqueId();
        if (this.p[this.turn].equals(uUID) && inventoryClickEvent.getCurrentItem() != null && inventoryClickEvent.getCurrentItem().getType().name().contains("BANNER") && this.turnCards.contains(inventoryClickEvent.getSlot()) && (hearthStoneCard = this.getCard(inventoryClickEvent.getCurrentItem())) != null && hearthStoneCard.getMana() <= this.heroes.get(inventoryClickEvent.getWhoClicked().getUniqueId()).getValue()) {
            this.incrementStat(uUID, hearthStoneCard.dbName(), 1);
            this.playSoundToAll(hearthStoneCard.getSound(), 1.0f, 1.0f);
            this.getRealCard(inventoryClickEvent.getCurrentItem());
            Map.Entry<Integer, Integer> heroEntry = this.heroes.get(uUID);
            this.heroes.put(uUID, Helper.entryBuilder(heroEntry.getKey(), heroEntry.getValue() - hearthStoneCard.getMana()));
            this.setHead();
            this.addMinion(uUID, 1, inventoryClickEvent.getCurrentItem().clone());
            this.addMinion(uUID == this.p[0] ? this.p[1] : this.p[0], 0, inventoryClickEvent.getCurrentItem().clone());
            this.removeItem(uUID, inventoryClickEvent.getSlot());
            this.orderCards(uUID);
        }
        if (this.p[this.turn].equals(uUID)) {
            if (this.attack == null) {
                if (this.minionSlots.contains(inventoryClickEvent.getSlot()) && inventoryClickEvent.getCurrentItem() != null) {
                    if (this.canAttack(inventoryClickEvent.getCurrentItem())) {
                        this.attack = inventoryClickEvent.getCurrentItem();
                        this.attackSlot = inventoryClickEvent.getSlot();
                    } else {
                        this.playSound(uUID, SoundHelper.ENTITY_VILLAGER_NO, 1.0f, 1.0f);
                    }
                }
            } else {
                if (inventoryClickEvent.getCurrentItem() != null) {
                    hearthStoneCard = this.getRealCard(this.attack);
                    if (inventoryClickEvent.getSlot() == 4) {
                        UUID oppositePlayer = this.getOpposite(uUID);
                        Map.Entry<Integer, Integer> entry = this.heroes.get(oppositePlayer);
                        this.heroes.put(oppositePlayer, Helper.entryBuilder(entry.getKey() - hearthStoneCard.getDamage(), entry.getValue()));
                        this.incrementStat(uUID, "playersDamage", hearthStoneCard.getDamage());
                        this.incrementStat(uUID, "totalDamage", hearthStoneCard.getDamage());
                        this.updateCard(this.getItem(uUID, this.attackSlot), hearthStoneCard.getMana(), hearthStoneCard.getHeal(), hearthStoneCard.getDamage(), false);
                        this.orderMinions();
                        this.setHead();
                        this.playSoundToAll(hearthStoneCard.getSound(), 1.0f, 1.0f);
                    } else if (this.minionSlots.contains(inventoryClickEvent.getSlot() + 9)) {
                        ItemStack targetMinion = inventoryClickEvent.getCurrentItem();
                        HearthStoneCard hearthStoneCard2 = this.getRealCard(this.attack);
                        HearthStoneCard hearthStoneCard3 = this.getRealCard(targetMinion);
                        this.updateCard(this.getItem(uUID, this.attackSlot), hearthStoneCard2.getMana(), hearthStoneCard2.getHeal() - hearthStoneCard3.getDamage(), hearthStoneCard2.getDamage(), false);
                        this.updateCard(this.getItem(this.getOpposite(uUID), inventoryClickEvent.getSlot() + 9), hearthStoneCard3.getMana(), hearthStoneCard3.getHeal() - hearthStoneCard2.getDamage(), hearthStoneCard3.getDamage(), false);
                        this.incrementStat(uUID, "minionsDamage", hearthStoneCard2.getDamage());
                        this.incrementStat(uUID, "totalDamage", hearthStoneCard2.getDamage());
                        if (hearthStoneCard3.getHeal() - hearthStoneCard2.getDamage() <= 0) {
                            this.playSound(uUID, SoundHelper.ENTITY_ITEM_BREAK, 1.0f, 1.0f);
                        }
                        if (hearthStoneCard2.getHeal() - hearthStoneCard3.getDamage() <= 0) {
                            this.playSound(uUID, SoundHelper.ENTITY_ITEM_BREAK, 1.0f, 1.0f);
                        }
                        this.orderMinions();
                        this.playSoundToAll(hearthStoneCard.getSound(), 1.0f, 1.0f);
                    } else {
                        this.playSound(uUID, SoundHelper.ENTITY_VILLAGER_NO, 1.0f, 1.0f);
                    }
                } else {
                    this.playSound(uUID, SoundHelper.ENTITY_VILLAGER_NO, 1.0f, 1.0f);
                }
                this.attack = null;
                this.attackSlot = inventoryClickEvent.getSlot();
            }
        }
        if (this.p[this.turn].equals(uUID) && inventoryClickEvent.getSlot() == 53) {
            this.nextTurn();
        }
    }

    @Override
    public void loop() {
        if (this.attack != null) {
            this.playSound(this.p[this.turn], SoundHelper.BLOCK_NOTE_PLING, 1.0f, 2.0f);
        }
        if (!this.end) {
            for (Map.Entry<UUID, Map.Entry<Integer, Integer>> entry : this.heroes.entrySet()) {
                if (entry.getValue().getKey() > 0) continue;
                this.win(this.getOpposite(entry.getKey()));
            }
        }
    }

    public void win(final UUID uUID) {
        this.end = true;
        final ArrayDeque<SoundHelper> arrayDeque = new ArrayDeque<SoundHelper>();
        arrayDeque.addLast(SoundHelper.ENTITY_ITEM_BREAK);
        arrayDeque.addLast(SoundHelper.ENTITY_LIGHTNING_THUNDER);
        arrayDeque.addLast(SoundHelper.ENTITY_LIGHTNING_THUNDER);
        arrayDeque.addLast(SoundHelper.ENTITY_GENERIC_EXPLODE);
        BukkitRunnable bukkitRunnable = new BukkitRunnable(){

            public void run() {
                if (arrayDeque.size() <= 0) {
                    HearthStone.this.superWin(uUID);
                    this.cancel();
                } else {
                    HearthStone.this.playSoundToAll((SoundHelper)((Object)arrayDeque.pollFirst()), 1.0f, 1.0f);
                }
            }
        };
        bukkitRunnable.runTaskTimer((Plugin)MBG.getInstance(), 0L, 3L);
    }

    public void superWin(UUID uUID) {
        this.incrementStat(uUID, "wins", 1);
        this.incrementStat(this.getOpposite(uUID), "lose", 1);
        this.sendTitleAll(this.getStringNode("win.title", "{player}:" + Bukkit.getPlayer((UUID)uUID).getDisplayName()), this.getStringNode("win.subtitle", "{live1}:" + this.heroes.get(this.p[0]).getKey(), "{live2}:" + this.heroes.get(this.p[1]).getKey()));
        Helper.spawnFirework(Bukkit.getPlayer((UUID)uUID).getLocation(), 5);
        this.endGame(true, Bukkit.getPlayer((UUID)uUID));
    }

    public HearthStoneCard getRealCard(final ItemStack itemStack) {
        int n = 0;
        int n2 = 0;
        int n3 = 0;
        if (itemStack != null && itemStack.getType().name().contains("BANNER")) {
            int n4 = 0;
            for (String string : itemStack.getItemMeta().getLore()) {
                switch (n4) {
                    case 0: {
                        String string2 = ChatColor.stripColor((String)this.getStringNode("mana", new String[0]));
                        string2 = string2.replace("{mana}", "");
                        n = Integer.parseInt(ChatColor.stripColor((String)string).replace(string2, "").replace(" ", ""));
                        break;
                    }
                    case 1: {
                        String string3 = ChatColor.stripColor((String)this.getStringNode("heal", new String[0]));
                        string3 = string3.replace("{heal}", "");
                        n2 = Integer.parseInt(ChatColor.stripColor((String)string).replace(string3, "").replace(" ", ""));
                        break;
                    }
                    case 2: {
                        String string4 = ChatColor.stripColor((String)this.getStringNode("damage", new String[0]));
                        string4 = string4.replace("{damage}", "");
                        n3 = Integer.parseInt(ChatColor.stripColor((String)string).replace(string4, "").replace(" ", ""));
                    }
                }
                ++n4;
            }
            final HearthStoneCard hearthStoneCard = this.getCard(itemStack);
            final int n5 = n;
            final int n6 = n2;
            final int n7 = n3;
            return new HearthStoneCard(){

                @Override
                public SoundHelper getSound() {
                    return hearthStoneCard.getSound();
                }

                @Override
                public String getName() {
                    return hearthStoneCard.getName();
                }

                @Override
                public int getMana() {
                    return n5;
                }

                @Override
                public int getHeal() {
                    return n6;
                }

                @Override
                public int getDamage() {
                    return n7;
                }

                @Override
                public ItemStack getCard() {
                    return itemStack;
                }
            };
        }
        return null;
    }

    public void updateCard(ItemStack itemStack, int n, int n2, int n3, boolean bl) {
        ItemMeta itemMeta = itemStack.getItemMeta();
        ArrayList<String> arrayList = new ArrayList<String>();
        arrayList.add(this.getStringNode("mana", "{mana}:" + n));
        arrayList.add(this.getStringNode("heal", "{heal}:" + n2));
        arrayList.add(this.getStringNode("damage", "{damage}:" + n3));
        arrayList.add(bl ? this.getStringNode("ready", new String[0]) : this.getStringNode("notattack", new String[0]));
        itemMeta.setLore(arrayList);
        itemStack.setItemMeta(itemMeta);
    }

    public void fturn() {
        Iterator iterator = this.players.keySet().iterator();
        while (iterator.hasNext()) {
            UUID uUID = (UUID)iterator.next();
            this.setInventoryTitle(uUID, uUID.equals(this.p[this.turn]) ? this.getStringNode("title.your", new String[0]) : this.getStringNode("title.other", "{player}:" + Bukkit.getPlayer((UUID)this.p[this.turn]).getName()));
        }
    }

    public void nextTurn() {
        HearthStoneCard hearthStoneCard;
        Iterator<Integer> minionIter = this.minionSlots.iterator();
        while (minionIter.hasNext()) {
            int n = minionIter.next();
            ItemStack itemStack = this.getItem(this.p[this.turn], n);
            if (itemStack == null || (hearthStoneCard = this.getRealCard(itemStack)) == null) continue;
            this.updateCard(this.getItem(this.p[this.turn], n), hearthStoneCard.getMana(), hearthStoneCard.getHeal(), hearthStoneCard.getDamage(), false);
        }
        this.turn = this.turn == 0 ? 1 : 0;
        this.maxMana = Math.min(this.maxMana + 1, 10);
        Map.Entry<Integer, Integer> currentHero = this.heroes.get(this.p[this.turn]);
        this.heroes.put(this.p[this.turn], Helper.entryBuilder(currentHero.getKey(), this.maxMana));
        for (int n : this.minionSlots) {
            HearthStoneCard hearthStoneCard2;
            ItemStack minionItem = this.getItem(this.p[this.turn], n);
            if (minionItem == null || (hearthStoneCard2 = this.getRealCard(minionItem)) == null) continue;
            this.updateCard(this.getItem(this.p[this.turn], n), hearthStoneCard2.getMana(), hearthStoneCard2.getHeal(), hearthStoneCard2.getDamage(), true);
        }
        this.playSound(this.p[this.turn], SoundHelper.ENTITY_ARROW_HIT_PLAYER, 1.0f, 1.0f);
        this.drawCard(this.p[this.turn], 1);
        this.setHead();
        this.fturn();
    }

    public void setHead() {
        this.sendToAllClients(this.getCover(), 51);
        this.sendToAllClients(this.getCover(), 6);
        this.sendToAllClients(this.getCover(), 53);
        for (Map.Entry entry : this.players.entrySet()) {
            for (Map.Entry<UUID, Map.Entry<Integer, Integer>> entry2 : this.heroes.entrySet()) {
                this.sendItem((UUID)entry.getKey(), Helper.headizer(entry2.getKey(), MaterialFallback.PLAYER_HEAD.createItem(0, this.heroes.get(entry2.getKey()).getKey(), "&a" + Bukkit.getPlayer((UUID)entry2.getKey()).getDisplayName())), ((UUID)entry.getKey()).equals(entry2.getKey()) ? 49 : 4);
                this.sendItem((UUID)entry.getKey(), MaterialFallback.CYAN_DYE.createItem(0, entry2.getValue().getValue(), this.getStringNode("mana", "{mana}:" + this.heroes.get(entry2.getKey()).getValue())), ((UUID)entry.getKey()).equals(entry2.getKey()) ? 47 : 2);
                UUID uUID = this.p[this.turn];
                ItemStack itemStack = this.createItem(Material.EMERALD, 0, 1, this.getStringNode("turn", "{player}:" + Bukkit.getPlayer((UUID)uUID).getName()));
                this.sendItem((UUID)entry.getKey(), itemStack, uUID.equals(entry.getKey()) ? 51 : 6);
                this.sendItem(uUID, this.createItem(Material.NETHER_STAR, 0, 1, this.getStringNode("endturn", new String[0])), 53);
            }
        }
    }

    public boolean canAttack(ItemStack itemStack) {
        if (itemStack != null && itemStack.hasItemMeta() && itemStack.getItemMeta().getLore() != null && itemStack.getItemMeta().getLore().size() >= 3) {
            return ((String)itemStack.getItemMeta().getLore().get(3)).equals(this.getStringNode("ready", new String[0]));
        }
        return false;
    }

    public UUID getOpposite(UUID uUID) {
        return uUID.equals(this.p[0]) ? this.p[1] : this.p[0];
    }

    public void sendOtherCardPreview(UUID uUID) {
        int n;
        UUID uUID2 = this.p[0] == uUID ? this.p[1] : this.p[0];
        for (n = 9; n < 18; ++n) {
            this.sendItem(uUID, this.getNewCover(), n);
        }
        n = 9;
        for (int i = 0; i < this.getPlayerCards(uUID2).size(); ++i) {
            ItemStack itemStack = Helper.setItemName(BannerBuilder.build(DyeColor.WHITE, new Pattern(DyeColor.ORANGE, PatternType.BORDER), new Pattern(DyeColor.ORANGE, PatternType.CURLY_BORDER), new Pattern(DyeColor.ORANGE, PatternType.CIRCLE)), this.getStringNode("card", "{player}:" + Bukkit.getPlayer((UUID)uUID2).getName()));
            ItemMeta itemMeta = itemStack.getItemMeta();
            itemMeta.addItemFlags(new ItemFlag[]{ItemFlag.HIDE_ADDITIONAL_TOOLTIP});
            itemStack.setItemMeta(itemMeta);
            this.sendItem(uUID, itemStack, n);
            ++n;
        }
    }

    public void unenchat(UUID uUID) {
        for (int i = 0; i < this.getGUISize(); ++i) {
            ItemStack itemStack = this.getItem(uUID, i);
            if (itemStack == null || !itemStack.hasItemMeta()) continue;
            this.sendItem(uUID, Helper.glowItem(false, itemStack), i);
        }
    }

    public void orderMinions() {
        int n;
        HashMap<UUID, List<ItemStack>> hashMap = new HashMap<UUID, List<ItemStack>>();
        for (int i = 0; i <= 1; ++i) {
            hashMap.put(this.p[i], this.getMinionsReal(this.p[i]));
        }
        for (UUID uUID : this.players.keySet()) {
            for (n = 18; n <= 35; ++n) {
                this.removeItem(uUID, n);
            }
        }
        for (UUID uUID : this.players.keySet()) {
            n = 18;
            for (ItemStack oppositeItem : (List<ItemStack>)hashMap.get(this.getOpposite(uUID))) {
                this.sendItem(uUID, oppositeItem, n);
                ++n;
            }
            int n2 = 27;
            Iterator<ItemStack> ownIter = ((List<ItemStack>)hashMap.get(uUID)).iterator();
            while (ownIter.hasNext()) {
                ItemStack itemStack = ownIter.next();
                this.sendItem(uUID, itemStack, n2);
                ++n2;
            }
        }
    }

    public List<ItemStack> getMinions(UUID uUID, int n) {
        n = n == 0 ? 18 : 27;
        ArrayList<ItemStack> arrayList = new ArrayList<ItemStack>();
        for (int i = n; i < n + 8; ++i) {
            if (this.getItem(uUID, i) == null || !this.getItem(uUID, i).getType().name().contains("BANNER") || this.getRealCard(this.getItem(uUID, i)).getHeal() <= 0) continue;
            arrayList.add(this.getItem(uUID, i));
        }
        return arrayList;
    }

    public List<ItemStack> getMinionsReal(UUID uUID) {
        ArrayList<ItemStack> arrayList = new ArrayList<ItemStack>();
        for (int i = 27; i < 35; ++i) {
            if (this.getItem(uUID, i) == null || !this.getItem(uUID, i).getType().name().contains("BANNER") || this.getRealCard(this.getItem(uUID, i)).getHeal() <= 0) continue;
            arrayList.add(this.getItem(uUID, i));
        }
        return arrayList;
    }

    public void addMinion(UUID uUID, int n, ItemStack itemStack) {
        n = n == 0 ? 18 : 27;
        ItemMeta itemMeta = itemStack.getItemMeta();
        ArrayList<String> arrayList = new ArrayList<String>();
        arrayList.addAll(itemMeta.getLore());
        arrayList.add(this.getStringNode("notattack", new String[0]));
        itemMeta.setLore(arrayList);
        itemStack.setItemMeta(itemMeta);
        this.sendItem(uUID, itemStack, n + this.getMinions(uUID, n == 18 ? 0 : 1).size());
    }

    public void orderCards(UUID uUID) {
        int n;
        ArrayList<ItemStack> arrayList = new ArrayList<ItemStack>();
        arrayList.addAll(this.getPlayerCards(uUID));
        for (n = 36; n < 45; ++n) {
            this.sendItem(uUID, this.getNewCover(), n);
        }
        n = 36;
        for (ItemStack itemStack : arrayList) {
            this.sendItem(uUID, itemStack, n);
            ++n;
        }
        this.sendOtherCardPreview(uUID);
    }

    public List<ItemStack> getPlayerCards(UUID uUID) {
        ArrayList<ItemStack> arrayList = new ArrayList<ItemStack>();
        for (int i = 36; i < 45; ++i) {
            if (this.getItem(uUID, i) == null || !this.getItem(uUID, i).getType().name().contains("BANNER")) continue;
            arrayList.add(this.getItem(uUID, i));
        }
        return arrayList;
    }

    public void drawCard(UUID uUID, int n) {
        int n2 = this.getPlayerCards(uUID).size() + 36;
        for (int i = 0; i < n; ++i) {
            this.sendItem(uUID, this.randomCard(), n2);
            ++n2;
        }
        this.orderCards(uUID);
    }

    public ItemStack randomCard() {
        HearthStoneCard hearthStoneCard = this.cardDeck.cards.get(new SplittableRandom().nextInt(this.cardDeck.cards.size()));
        ItemStack itemStack = Helper.setItemName(hearthStoneCard.getCard(), hearthStoneCard.getName());
        ItemMeta itemMeta = itemStack.getItemMeta();
        ArrayList<String> arrayList = new ArrayList<String>();
        arrayList.add(this.getStringNode("mana", "{mana}:" + hearthStoneCard.getMana()));
        arrayList.add(this.getStringNode("heal", "{heal}:" + hearthStoneCard.getHeal()));
        arrayList.add(this.getStringNode("damage", "{damage}:" + hearthStoneCard.getDamage()));
        itemMeta.setLore(arrayList);
        itemMeta.addItemFlags(new ItemFlag[]{ItemFlag.HIDE_ADDITIONAL_TOOLTIP});
        itemStack.setItemMeta(itemMeta);
        return itemStack;
    }

    public HearthStoneCard getCard(ItemStack itemStack) {
        for (HearthStoneCard hearthStoneCard : this.cardDeck.cards) {
            if (!hearthStoneCard.getCard().hasItemMeta() || !hearthStoneCard.getCard().getItemMeta().hasDisplayName() || !itemStack.hasItemMeta() || !itemStack.getItemMeta().hasDisplayName() || !hearthStoneCard.getCard().getItemMeta().getDisplayName().equals(itemStack.getItemMeta().getDisplayName())) continue;
            return hearthStoneCard;
        }
        return null;
    }

    public ItemStack getNewCover() {
        return MaterialFallback.GRAY_STAINED_GLASS_PANE.createItem(0, 1, "&0");
    }

    @Override
    public String getName() {
        return "HearthStone";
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
        return ChatColor.YELLOW;
    }

    @Override
    public HashMap<String, Object> registerConfigNodes(HashMap<String, Object> hashMap) {
        hashMap.put("win.title", "&a{player}&a win!");
        hashMap.put("win.subtitle", "{live1}-{live2}");
        hashMap.put("mana", "&9&l{mana} Mana");
        hashMap.put("heal", "&c&l{heal} Heal");
        hashMap.put("damage", "&6&l{damage} Damage");
        hashMap.put("turn", "&2{player}'s turn");
        hashMap.put("health", 30);
        hashMap.put("card", "&6{player}'s card");
        hashMap.put("ready", "&aReady to attack");
        hashMap.put("notattack", "&cCan't attack");
        hashMap.put("endturn", "&6Click to end turn!");
        hashMap.put("title.other", "&cHearthStone: &a{player}&c turn");
        hashMap.put("title.your", "&cHearthStone: &aYour turn");
        for (HearthStoneCard hearthStoneCard : new HearthStoneCards().cards) {
            hashMap.put(hearthStoneCard.getRawName() + ".name", hearthStoneCard.getName());
            hashMap.put(hearthStoneCard.getRawName() + ".mana", hearthStoneCard.getMana());
            hashMap.put(hearthStoneCard.getRawName() + ".heal", hearthStoneCard.getHeal());
            hashMap.put(hearthStoneCard.getRawName() + ".damage", hearthStoneCard.getDamage());
        }
        return hashMap;
    }

    @Override
    public LinkedHashMap<String, String> registerDBStats(LinkedHashMap<String, String> linkedHashMap) {
        for (HearthStoneCard hearthStoneCard : this.cardDeck.cards) {
            linkedHashMap.put(hearthStoneCard.dbName(), "INT(10)");
        }
        linkedHashMap.put("minionsDamage", "INT(20)");
        linkedHashMap.put("playersDamage", "INT(20)");
        linkedHashMap.put("totalDamage", "INT(20)");
        linkedHashMap.put("wins", "INT(10)");
        linkedHashMap.put("lose", "INT(10)");
        return linkedHashMap;
    }

    @Override
    public ItemStack getItemIcon() {
        return new ItemStack(Material.NETHER_STAR);
    }

    @Override
    public String getGameInstructions() {
        return "This mbg is based in the Blizzard Game#Spawn cards#Hit the other player cards#And hit the other player#The first with heal 0 lose";
    }

    @Override
    public String getShortName() {
        return "hthstone";
    }
}

