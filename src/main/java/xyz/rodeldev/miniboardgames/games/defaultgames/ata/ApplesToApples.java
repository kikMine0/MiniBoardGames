/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.Bukkit
 *  org.bukkit.ChatColor
 *  org.bukkit.DyeColor
 *  org.bukkit.Material
 *  org.bukkit.entity.Player
 *  org.bukkit.event.inventory.InventoryClickEvent
 *  org.bukkit.inventory.ItemStack
 *  org.bukkit.inventory.meta.BannerMeta
 *  org.bukkit.inventory.meta.ItemMeta
 */
package xyz.rodeldev.miniboardgames.games.defaultgames.ata;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.SplittableRandom;
import java.util.UUID;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.DyeColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.BannerMeta;
import org.bukkit.inventory.meta.ItemMeta;
import xyz.rodeldev.miniboardgames.games.InventoryGame;
import xyz.rodeldev.miniboardgames.games.defaultgames.ata.ApplesToApplesCard;
import xyz.rodeldev.miniboardgames.games.defaultgames.ata.ApplesToApplesGreenCards;
import xyz.rodeldev.miniboardgames.games.defaultgames.ata.ApplesToApplesRedCards;
import xyz.rodeldev.miniboardgames.utils.BannerBuilder;
import xyz.rodeldev.miniboardgames.utils.ChronoAPI;
import xyz.rodeldev.miniboardgames.utils.Helper;
import xyz.rodeldev.miniboardgames.utils.MaterialFallback;
import xyz.rodeldev.miniboardgames.utils.SoundHelper;

public class ApplesToApples
extends InventoryGame {
    private List<UUID> uuid = new ArrayList<UUID>();
    private List<ApplesToApplesCard> greenCardDeck = new ArrayList<ApplesToApplesCard>();
    private List<ApplesToApplesCard> redCardDeck = new ArrayList<ApplesToApplesCard>();
    private List<Integer> hand = Arrays.asList(46, 47, 48, 49, 50, 51, 52);
    private List<Integer> show = Arrays.asList(12, 13, 14, 21, 22, 23, 31);
    private HashMap<UUID, Integer> picked = new HashMap();
    private LinkedHashMap<Integer, Integer> pSlots = new LinkedHashMap();
    private HashMap<UUID, Integer> points = new HashMap();
    private UUID judge;
    private Phase phase = Phase.PICK_CARD;
    private HashMap<Integer, Integer> objetive = new HashMap();
    private ChronoAPI chrono = new ChronoAPI();
    private List<String> logs = new ArrayList<String>();

    @Override
    public void onGameStart() {
        this.chrono.start();
        this.pSlots.put(0, 1);
        this.pSlots.put(8, 7);
        this.pSlots.put(9, 10);
        this.pSlots.put(17, 16);
        this.pSlots.put(18, 19);
        this.pSlots.put(26, 25);
        this.pSlots.put(27, 28);
        this.pSlots.put(35, 34);
        this.objetive.put(2, 10);
        this.objetive.put(3, 9);
        this.objetive.put(4, 8);
        this.objetive.put(5, 7);
        this.objetive.put(6, 6);
        this.objetive.put(7, 5);
        this.objetive.put(8, 4);
        for (int i = 0; i < this.getGUISize(); ++i) {
            this.sendToAllClients(this.getCover(), i);
        }
        this.setupCards();
        for (UUID uUID : this.players.keySet()) {
            this.uuid.add(uUID);
            this.regenCards(uUID);
        }
        this.sendToAllClients(this.getRandomCard(ApplesToApplesCard.Apple.GREEN), 4);
        this.judge = this.uuid.get(new SplittableRandom().nextInt(this.uuid.size()));
        this.nextJudge();
        this.updatePhase();
    }

    public void updatePhase() {
        for (UUID uUID : this.players.keySet()) {
            this.setInventoryTitle(uUID, this.getStringNode("titleGUI", "{phase}:" + this.getStringNode("phase." + this.phase.toString().toLowerCase(), new String[0])));
        }
    }

    @Override
    public void onPlayerLeave(Player player) {
        this.uuid.remove(player.getUniqueId());
        if (player.getUniqueId().equals(this.judge)) {
            this.sendToAllClients(this.getCover(), 4);
            this.sendToAllClients(this.getRandomCard(ApplesToApplesCard.Apple.GREEN), 4);
            this.nextJudge();
            this.playSoundToAll(SoundHelper.ENTITY_CHICKEN_DEATH, 1.0f, 1.0f);
            this.phase = Phase.PICK_CARD;
            this.updatePhase();
            for (Map.Entry<UUID, Integer> object : this.picked.entrySet()) {
                this.sendToAllClients(this.getCover(), object.getValue());
            }
            this.picked.clear();
            for (UUID uUID : this.uuid) {
                this.regenCards(uUID);
            }
        }
    }

    @Override
    public void loop() {
        this.sendToAllClients(this.chrono.getItem(), 53);
    }

    /*
     * WARNING - void declaration
     */
    @Override
    public void onPlayerClickOnGUI(final InventoryClickEvent inventoryClickEvent) {
        Object object;
        if (inventoryClickEvent.getWhoClicked().getUniqueId().equals(this.judge) && this.phase == Phase.PICK_WINNER && this.show.contains(inventoryClickEvent.getSlot()) && !this.getCover().equals((Object)inventoryClickEvent.getCurrentItem())) {
            this.phase = Phase.SEE_THE_SCREEN;
            this.updatePhase();
            object = null;
            for (Map.Entry<UUID, Integer> object2 : this.picked.entrySet()) {
                if (inventoryClickEvent.getSlot() == object2.getValue().intValue()) {
                    object = object2.getKey();
                    ItemStack winnerBanner = BannerBuilder.buildCharacter("!", DyeColor.WHITE, DyeColor.BLACK);
                    BannerMeta bannerMeta = (BannerMeta)inventoryClickEvent.getCurrentItem().getItemMeta();
                    BannerMeta bannerMeta2 = (BannerMeta)winnerBanner.getItemMeta();
                    bannerMeta2.setDisplayName(bannerMeta.getDisplayName());
                    bannerMeta2.setLore(bannerMeta.getLore());
                    winnerBanner.setItemMeta((ItemMeta)bannerMeta2);
                    this.sendToAllClients(winnerBanner, inventoryClickEvent.getSlot());
                }
                this.sendToAllClients(Helper.addLore(this.getItem(this.judge, object2.getValue()), this.getStringNode("selected", "{player}:" + Bukkit.getPlayer((UUID)object2.getKey()).getDisplayName())), object2.getValue());
            }
            if (object != null) {
                this.logs.add(inventoryClickEvent.getCurrentItem().getItemMeta().getDisplayName() + "&6=" + this.getItem(this.judge, 4).getItemMeta().getDisplayName());
                if (this.points.containsKey(object)) {
                    this.points.put((UUID)object, this.points.get(object) + 1);
                } else {
                    this.points.put((UUID)object, 1);
                }
                this.incrementStat((UUID)object, "greenAppleCards", 1);
                this.playSoundToAll(SoundHelper.ENTITY_VILLAGER_YES, 1.0f, 1.0f);
                Object object5 = null;
                for (Map.Entry<UUID, Integer> entry : this.points.entrySet()) {
                    for (Map.Entry<Integer, Integer> entry2 : this.objetive.entrySet()) {
                        if (entry2.getKey().intValue() != this.uuid.size() || entry2.getValue() != entry.getValue()) continue;
                        object5 = entry.getKey();
                    }
                }
                int playerIdx = 0;
                for (Map.Entry<Integer, Integer> entry : this.pSlots.entrySet()) {
                    if (this.uuid.size() <= playerIdx) continue;
                    int n = this.points.containsKey(this.uuid.get(playerIdx)) ? this.points.get(this.uuid.get(playerIdx)) : 0;
                    int n2 = n;
                    n = Math.max(n, 1);
                    Player player = Bukkit.getPlayer((UUID)this.uuid.get(playerIdx));
                    this.setItemWithZeroOrOneAll(Helper.setItemLore(Helper.headizer(player.getName(), MaterialFallback.PLAYER_HEAD.createItem(0, n, "&6" + player.getDisplayName())), this.getStringNode("green", "{cards}:" + n2)), entry.getKey());
                    ++playerIdx;
                }
                if (object5 != null) {
                    this.win((UUID)object5);
                } else {
                    this.waitTime(new Runnable(){

                        @Override
                        public void run() {
                            ApplesToApples.this.sendToAllClients(ApplesToApples.this.getCover(), 4);
                            ApplesToApples.this.sendToAllClients(ApplesToApples.this.getRandomCard(ApplesToApplesCard.Apple.GREEN), 4);
                            ApplesToApples.this.sendToAllClients(ApplesToApples.this.getCover(), inventoryClickEvent.getSlot());
                            ApplesToApples.this.nextJudge();
                            ApplesToApples.this.playSoundToAll(SoundHelper.ENTITY_CHICKEN_DEATH, 1.0f, 1.0f);
                            ApplesToApples.this.phase = Phase.PICK_CARD;
                            ApplesToApples.this.updatePhase();
                            for (Map.Entry object : ApplesToApples.this.picked.entrySet()) {
                                ApplesToApples.this.sendToAllClients(ApplesToApples.this.getCover(), (Integer)object.getValue());
                            }
                            ApplesToApples.this.picked.clear();
                            for (UUID uUID : ApplesToApples.this.uuid) {
                                ApplesToApples.this.regenCards(uUID);
                            }
                        }
                    }, 60L);
                }
            }
        }
        if (this.phase == Phase.PICK_CARD && this.hand.contains(inventoryClickEvent.getSlot()) && !this.picked.containsKey(inventoryClickEvent.getWhoClicked().getUniqueId())) {
            java.util.Iterator<Integer> showIterator = this.show.iterator();
            while (showIterator.hasNext()) {
                boolean bl = true;
                int n = showIterator.next();
                if (this.picked.containsValue(n)) continue;
                ItemStack itemStack = this.getItem(inventoryClickEvent.getWhoClicked().getUniqueId(), inventoryClickEvent.getSlot());
                this.sendItem(inventoryClickEvent.getWhoClicked().getUniqueId(), this.getCover(), inventoryClickEvent.getSlot());
                this.sendToAllClients(itemStack, n);
                this.picked.put(inventoryClickEvent.getWhoClicked().getUniqueId(), n);
                boolean bl2 = true;
                for (UUID uUID : this.uuid) {
                    if (this.picked.containsKey(uUID)) continue;
                    bl = false;
                }
                if (!bl) break;
                this.phase = Phase.PICK_WINNER;
                this.updatePhase();
                this.playSoundToAll(SoundHelper.BLOCK_NOTE_PLING, 1.0f, 0.0f);
                break;
            }
        }
    }

    public void win(UUID uUID) {
        for (UUID object : this.uuid) {
            if (object.equals(uUID)) {
                this.incrementStat(object, "wins", 1);
                continue;
            }
            this.incrementStat(object, "lose", 1);
        }
        this.sendTitleAll(this.getStringNode("title.win", "{player}:" + Bukkit.getPlayer((UUID)uUID).getDisplayName()), this.getStringNode("title.sub", new String[0]));
        this.sendChatMessageAll(this.getStringNode("finalcards", new String[0]));
        for (UUID uUID2 : this.uuid) {
            int n = this.points.containsKey(uUID2) ? this.points.get(uUID2) : 0;
            this.sendChatMessageAll(Bukkit.getPlayer((UUID)uUID2).getDisplayName() + "&6: " + this.getStringNode("green", "{cards}:" + n));
        }
        this.sendChatMessageAll(this.getStringNode("combinations", new String[0]));
        for (String string : this.logs) {
            this.sendChatMessageAll(string);
        }
        Helper.spawnFirework(Bukkit.getPlayer((UUID)uUID).getLocation(), 5);
        this.endGame(true, Bukkit.getPlayer((UUID)uUID));
    }

    public void nextJudge() {
        int n = this.uuid.indexOf(this.judge);
        int n2 = n == this.uuid.size() - 1 ? 0 : this.uuid.indexOf(this.judge) + 1;
        this.judge = this.uuid.get(n2);
        this.incrementStat(this.judge, "judgeTimes", 1);
        int n3 = 0;
        for (Map.Entry<Integer, Integer> entry : this.pSlots.entrySet()) {
            if (this.uuid.size() > n3) {
                int n4;
                this.sendToAllClients(this.getCover(), entry.getKey());
                this.sendToAllClients(this.getCover(), entry.getValue());
                Player player = Bukkit.getPlayer((UUID)this.uuid.get(n3));
                if (n2 == n3) {
                    this.setItemWithZeroOrOneAll(MaterialFallback.CACTUS_GREEN.createItem(0, 1, this.getStringNode("judge", "{player}:" + player.getName())), entry.getValue());
                }
                int n5 = n4 = this.points.containsKey(this.uuid.get(n3)) ? this.points.get(this.uuid.get(n3)) : 0;
                if (Bukkit.getVersion().contains("1.11")) {
                    n4 = Math.max(n4, 1);
                }
                this.setItemWithZeroOrOneAll(Helper.setItemLore(Helper.headizer(player.getName(), MaterialFallback.PLAYER_HEAD.createItem(0, n4, "&6" + player.getDisplayName())), this.getStringNode("green", "{cards}:" + n5)), entry.getKey());
            }
            ++n3;
        }
    }

    public void regenCards(UUID uUID) {
        for (int n : this.hand) {
            ItemStack itemStack = this.getItem(uUID, n);
            if (itemStack == null || itemStack.getType().toString().contains("BANNER")) continue;
            this.sendItem(uUID, this.getRandomCard(ApplesToApplesCard.Apple.RED), n);
        }
    }

    public ItemStack getRandomCard(ApplesToApplesCard.Apple apple) {
        if (apple == ApplesToApplesCard.Apple.GREEN) {
            return this.greenCardDeck.get(new SplittableRandom().nextInt(this.greenCardDeck.size())).getItem(apple);
        }
        return this.redCardDeck.get(new SplittableRandom().nextInt(this.redCardDeck.size())).getItem(apple);
    }

    public void setupCards() {
        for (String string : (ArrayList<String>)this.getConfigList("cards.red")) {
            this.redCardDeck.add(ApplesToApplesCard.buildCard(string.split("=:")[0], this.spString(string.split("=:")[1])));
        }
        for (String string : (ArrayList<String>)this.getConfigList("cards.green")) {
            this.greenCardDeck.add(ApplesToApplesCard.buildCard(string.split("=:")[0], string.split("=:")[1].split(" ")));
        }
    }

    public String spString(String string) {
        String string2 = "";
        int n = 0;
        for (char c : string.toCharArray()) {
            String string3 = "";
            if (c == ' ') {
                if (n == 4) {
                    string3 = "\n&c";
                    n = 0;
                } else {
                    ++n;
                    string3 = " ";
                }
            } else {
                string3 = String.valueOf(c);
            }
            string2 = string2 + string3;
        }
        return string2;
    }

    @Override
    public HashMap<String, Object> registerConfigNodes(HashMap<String, Object> hashMap) {
        hashMap.put("judge", "&2Judge &6{player}");
        hashMap.put("selected", "&6By: &a{player}");
        hashMap.put("green", "&2{cards} green apple cards!");
        hashMap.put("finalcards", "&2Final green apple cards:");
        hashMap.put("combinations", "&cCombinations:");
        hashMap.put("title.win", "&c{player} &awins!");
        hashMap.put("title.sub", "&6It's the player with most sense");
        ArrayList<String> arrayList = new ArrayList<String>();
        for (ApplesToApplesCard object : new ApplesToApplesRedCards().setup(new ArrayList<ApplesToApplesCard>())) {
            arrayList.add(object.cardName() + "=:" + object.cardLores()[0]);
        }
        hashMap.put("cards.red", arrayList);
        ArrayList arrayList2 = new ArrayList();
        for (ApplesToApplesCard applesToApplesCard : new ApplesToApplesGreenCards().setup(new ArrayList<ApplesToApplesCard>())) {
            arrayList2.add(applesToApplesCard.cardName() + "=:" + applesToApplesCard.cardLores()[0]);
        }
        hashMap.put("cards.red", arrayList);
        hashMap.put("cards.green", arrayList2);
        hashMap.put("titleGUI", "&cPhase: &a{phase}");
        hashMap.put("phase.pick_winner", "Pick winner");
        hashMap.put("phase.pick_card", "Pick card");
        hashMap.put("phase.see_the_screen", "Waiting...");
        hashMap.put("max_players_judge_select", "8");
        return hashMap;
    }

    @Override
    public LinkedHashMap<String, String> registerDBStats(LinkedHashMap<String, String> linkedHashMap) {
        linkedHashMap.put("wins", "INT(10)");
        linkedHashMap.put("lose", "INT(10)");
        linkedHashMap.put("greenAppleCards", "INT(10)");
        linkedHashMap.put("judgeTimes", "INT(10)");
        return linkedHashMap;
    }

    @Override
    public String getName() {
        return "ApplesToApples";
    }

    @Override
    public int getMinPlayers() {
        return 2;
    }

    @Override
    public int getMaxPlayers() {
        return 8;
    }

    @Override
    public ItemStack getItemIcon() {
        return new ItemStack(Material.APPLE);
    }

    @Override
    public ChatColor getMinigameNameColor() {
        return ChatColor.RED;
    }

    @Override
    public String getGameInstructions() {
        return "One random player is the judge#Now all players have to read the green card#and pick one of their cards#the card have to be some similar to green card#click for select card#When all cards have been submited#the judge go to decide who the winner is#clicking in one card#Then the winner go to get a green apple card#Now the next player go to be de judge#Like this all the time#The game ends when one player reach the objetive##Players | Cards#2 | 10#3 | 9#4 | 8#5 | 7#6 | 6#7 | 5#8 | 4";
    }

    @Override
    public String getShortName() {
        return "apptoapp";
    }

    static enum Phase {
        PICK_CARD,
        PICK_WINNER,
        SEE_THE_SCREEN;

    }
}

