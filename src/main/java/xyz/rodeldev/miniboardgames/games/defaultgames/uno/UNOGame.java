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
 *  org.bukkit.event.inventory.InventoryClickEvent
 *  org.bukkit.inventory.ItemFlag
 *  org.bukkit.inventory.ItemStack
 *  org.bukkit.inventory.meta.BannerMeta
 *  org.bukkit.inventory.meta.ItemMeta
 */
package xyz.rodeldev.miniboardgames.games.defaultgames.uno;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.DyeColor;
import org.bukkit.Material;
import org.bukkit.block.banner.Pattern;
import org.bukkit.block.banner.PatternType;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.BannerMeta;
import org.bukkit.inventory.meta.ItemMeta;
import xyz.rodeldev.miniboardgames.games.InventoryGame;
import xyz.rodeldev.miniboardgames.games.defaultgames.uno.UNOCard;
import xyz.rodeldev.miniboardgames.games.defaultgames.uno.UNOCardType;
import xyz.rodeldev.miniboardgames.utils.BannerBuilder;
import xyz.rodeldev.miniboardgames.utils.Helper;
import xyz.rodeldev.miniboardgames.utils.MaterialFallback;
import xyz.rodeldev.miniboardgames.utils.SoundHelper;
import xyz.rodeldev.miniboardgames.utils.TimerAPI;

public class UNOGame
extends InventoryGame {
    private DyeColor[] colors = new DyeColor[]{DyeColor.RED, DyeColor.YELLOW, DyeColor.GREEN, DyeColor.BLUE};
    private List<ItemStack> cardDeck = new ArrayList<ItemStack>();
    private List<Integer> cardSlots = new ArrayList<Integer>();
    private List<Integer> specialSlots = new ArrayList<Integer>();
    private HashMap<Integer, Integer> heads = new HashMap();
    private HashMap<Integer, UUID> turns = new HashMap();
    private boolean normalturn = true;
    private int turn = 0;
    private int finaltime = 10;
    private static final int CENTER_CARD = 13;
    private static final int TURN_TIME = 30000;
    private TimerAPI timer = new TimerAPI(30000L);

    public UNOGame() {
        this.heads.put(0, 0);
        this.heads.put(1, 1);
        this.heads.put(2, 7);
        this.heads.put(3, 8);
        this.specialSlots.add(0);
        this.specialSlots.add(1);
        this.specialSlots.add(9);
        this.specialSlots.add(10);
        this.specialSlots.add(13);
    }

    @Override
    public void onGameStart() {
        int n;
        this.generateCardDeck();
        for (n = 36; n < 54; ++n) {
            this.cardSlots.add(n);
            this.sendToAllClients(this.getCardSlot(n - 35), n);
        }
        this.sendToAllClients(this.nextCard(), 13);
        n = 0;
        for (Map.Entry entry : this.players.entrySet()) {
            this.drawCards((UUID)entry.getKey(), 7);
            this.turns.put(n, (UUID)entry.getKey());
            this.specialSlots.add(this.heads.get(n));
            this.specialSlots.add(this.heads.get(n) + 9);
            this.setPlayer((UUID)entry.getKey());
            ++n;
        }
        this.sendToAllClients(this.createItem(Material.EMERALD, 0, 1, this.getStringNode("turn", "{player}:" + Bukkit.getPlayer((UUID)this.turns.get(this.turn)).getName())), this.heads.get(this.turn) + 9);
        for (int i = 0; i < this.getGUISize(); ++i) {
            if (this.specialSlots.contains(i) || this.cardSlots.contains(i)) continue;
            this.sendToAllClients(this.getCover(), i);
        }
        this.timer.start();
        this.fTurn();
    }

    @Override
    public void onPlayerClickOnGUI(InventoryClickEvent inventoryClickEvent) {
        inventoryClickEvent.setCancelled(true);
        if (inventoryClickEvent == null || inventoryClickEvent.getWhoClicked() == null) {
            return;
        }
        UUID uUID = inventoryClickEvent.getWhoClicked().getUniqueId();
        if (this.turns.get(this.turn).equals(uUID) && this.cardSlots.contains(inventoryClickEvent.getSlot()) || inventoryClickEvent.getSlot() == 22) {
            if (inventoryClickEvent.getCurrentItem() != null && inventoryClickEvent.getCurrentItem().getType().name().contains("BANNER")) {
                UNOCard uNOCard = this.getCardInfo(inventoryClickEvent.getCurrentItem());
                if (this.canSetCard(inventoryClickEvent.getCurrentItem())) {
                    this.playSound(uUID, SoundHelper.BLOCK_CLOTH_PLACE, 1.0f, 0.0f);
                    this.incrementStat(uUID, "cardsPlaced", 1);
                    this.sendToAllClients(inventoryClickEvent.getCurrentItem(), 13);
                    this.sendItem(uUID, this.getCover(), inventoryClickEvent.getSlot());
                    this.orderCards(this.turns.get(this.turn));
                    int n = this.testWin();
                    if (n != -1) {
                        this.win(this.turns.get(n));
                        return;
                    }
                    if (uNOCard.getType() == UNOCardType.DRAW2) {
                        this.drawCards(this.turns.get(this.calculateTurn()), 2);
                    } else if (uNOCard.getType() == UNOCardType.WILDDRAW4) {
                        this.drawCards(this.turns.get(this.calculateTurn()), 4);
                    }
                    if (uNOCard.getType() == UNOCardType.REVERSE && this.players.size() > 2) {
                        boolean bl = this.normalturn = !this.normalturn;
                    }
                    if (uNOCard.getType() == UNOCardType.SKIP || uNOCard.getType() == UNOCardType.REVERSE && this.players.size() == 2) {
                        this.nextTurn();
                    }
                    if (!uNOCard.getType().isWildCard()) {
                        this.nextTurn();
                        return;
                    }
                }
                this.setPlayer(uUID);
            } else if (inventoryClickEvent.getCurrentItem().getType() == Material.CHEST && inventoryClickEvent.getSlot() == 22) {
                this.fTurn();
                this.drawCard(uUID);
                this.setPickCardItem(uUID, false);
                if (!this.canUseCards(uUID)) {
                    this.nextTurn();
                }
            }
        }
    }

    @Override
    public void loop() {
        this.sendToAllClients(this.timer.getItemTimer(), 4);
        if (this.timer.isFinished()) {
            if (!this.canUseCards(this.turns.get(this.turn))) {
                this.drawCard(this.turns.get(this.turn));
            }
            this.nextTurn();
        }
        if (this.finaltime <= 0) {
            this.finaltime = 10;
            this.updateCards();
        } else {
            --this.finaltime;
        }
    }

    public void updateCards() {
        for (Map.Entry entry : this.players.entrySet()) {
            this.setPlayer((UUID)entry.getKey());
        }
    }

    public int testWin() {
        for (Map.Entry<Integer, UUID> entry : this.turns.entrySet()) {
            if (this.getPlayerCards(entry.getValue()).size() != 0) continue;
            return entry.getKey();
        }
        return -1;
    }

    public void win(UUID uUID) {
        this.incrementStat(uUID, "wins", 1);
        for (Map.Entry entry : this.players.entrySet()) {
            if (((UUID)entry.getKey()).equals(uUID)) continue;
            this.incrementStat((UUID)entry.getKey(), "lose", 1);
        }
        this.sendTitleAll(this.getStringNode("win.title", "{player}:" + Bukkit.getPlayer((UUID)uUID).getName()), this.getStringNode("win.sub", new String[0]));
        Helper.spawnFirework(Bukkit.getPlayer((UUID)uUID).getLocation(), 5);
        this.endGame(true, Bukkit.getPlayer((UUID)uUID));
    }

    public void setPlayer(UUID uUID) {
        int n = 0;
        int n2 = this.getPlayerCards(uUID).size();
        for (Map.Entry entry : this.players.entrySet()) {
            if (uUID.equals(entry.getKey())) {
                Player player = Bukkit.getPlayer((UUID)uUID);
                this.sendToAllClients(Helper.headizer(player.getUniqueId(), MaterialFallback.PLAYER_HEAD.createItem(0, n2, this.getStringNode("player", "{player}:" + player.getName(), "{cards}:" + n2))), this.heads.get(n));
            }
            ++n;
        }
    }

    public void setPickCardItem(UUID uUID, boolean bl) {
        if (bl) {
            this.sendItem(uUID, this.createItem(Material.CHEST, 0, 1, this.getStringNode("pick", new String[0])), 22);
        } else {
            this.sendItem(uUID, this.getCover(), 22);
        }
    }

    public void fTurn() {
        Iterator iterator = this.players.keySet().iterator();
        while (iterator.hasNext()) {
            UUID uUID = (UUID)iterator.next();
            this.setInventoryTitle(uUID, uUID.equals(this.turns.get(this.turn)) ? this.getStringNode("title.your", new String[0]) : this.getStringNode("title.other", "{player}:" + Bukkit.getPlayer((UUID)this.turns.get(this.turn)).getName()));
        }
    }

    public void nextTurn() {
        this.sendToAllClients(this.getCover(), 22);
        int n = this.turn;
        this.turn = this.calculateTurn();
        this.mergeItemAll(this.heads.get(n) + 9, this.heads.get(this.turn) + 9, true);
        ItemStack itemStack = this.getItem(this.turns.get(this.turn), this.heads.get(this.turn) + 9);
        Helper.setItemName(itemStack, this.getStringNode("turn", "{player}:" + Bukkit.getPlayer((UUID)this.turns.get(this.turn)).getName()));
        this.sendToAllClients(itemStack, this.heads.get(this.turn) + 9);
        this.fTurn();
        for (Map.Entry entry : this.players.entrySet()) {
            this.playSound((UUID)entry.getKey(), SoundHelper.ENTITY_ARROW_HIT_PLAYER, 0.5f, ((UUID)entry.getKey()).equals(this.turns.get(this.turn)) ? 0.0f : 1.0f);
        }
        if (!this.canUseCards(this.turns.get(this.turn))) {
            this.setPickCardItem(this.turns.get(this.turn), true);
            this.setInventoryTitle(this.turns.get(this.turn), this.getStringNode("title.card", new String[0]));
        }
        this.timer.start();
    }

    public int calculateTurn() {
        int n = this.turn;
        n = this.turn == this.players.size() - 1 && this.normalturn ? 0 : (this.turn == 0 && !this.normalturn ? this.players.size() - 1 : (n += this.normalturn ? 1 : -1));
        return n;
    }

    public boolean canUseCards(UUID uUID) {
        List<ItemStack> list = this.getPlayerCards(uUID);
        for (ItemStack itemStack : list) {
            if (!this.canSetCard(itemStack)) continue;
            return true;
        }
        return false;
    }

    public ItemStack getCenterCard() {
        return this.getItem(this.turns.get(0), 13);
    }

    public boolean canSetCard(ItemStack itemStack) {
        UNOCard uNOCard = this.getCardInfo(this.getCenterCard());
        UNOCard uNOCard2 = this.getCardInfo(itemStack);
        if (uNOCard.getType().isWildCard() && uNOCard2.getType().isWildCard()) {
            return false;
        }
        if (uNOCard.getColor().equals((Object)uNOCard2.getColor()) || uNOCard.getType().isWildCard() || uNOCard2.getType().isWildCard()) {
            return true;
        }
        if (uNOCard.getType() == UNOCardType.NUMBER && uNOCard2.getType() == UNOCardType.NUMBER && uNOCard.getNumber() == uNOCard2.getNumber()) {
            return true;
        }
        return uNOCard.getType() == uNOCard2.getType() && uNOCard.getType() != UNOCardType.NUMBER;
    }

    public void drawCards(UUID uUID, int n) {
        for (int i = 0; i < n; ++i) {
            this.drawCard(uUID);
        }
    }

    public void drawCard(UUID uUID) {
        for (int n : this.cardSlots) {
            if (this.getItem(uUID, n) == null || !this.getItem(uUID, n).getType().name().contains("STAINED_GLASS_PANE")) continue;
            this.sendItem(uUID, this.nextCard(), n);
            return;
        }
    }

    public List<ItemStack> getPlayerCards(UUID uUID) {
        ArrayList<ItemStack> arrayList = new ArrayList<ItemStack>();
        for (int n : this.cardSlots) {
            if (this.getItem(uUID, n) == null || !this.getItem(uUID, n).getType().name().contains("BANNER")) continue;
            arrayList.add(this.getItem(uUID, n));
        }
        return arrayList;
    }

    public void orderCards(UUID uUID) {
        List<ItemStack> list = this.getPlayerCards(uUID);
        for (int n : this.cardSlots) {
            this.sendItem(uUID, this.getCardSlot(n - 35), n);
        }
        for (int n : this.cardSlots) {
            if (list.isEmpty()) {
                this.sendItem(uUID, this.getCardSlot(n - 35), n);
                continue;
            }
            this.sendItem(uUID, list.remove(list.size() - 1), n);
        }
    }

    public ItemStack getCardSlot(int n) {
        return MaterialFallback.GRAY_STAINED_GLASS_PANE.createItem(0, 1, "&7#" + n);
    }

    public void generateCardDeck() {
        for (DyeColor dyeColor : this.colors) {
            int n;
            for (n = 1; n < 10; ++n) {
                this.cardDeck.add(this.getCard(UNOCardType.NUMBER, n, dyeColor));
                this.cardDeck.add(this.getCard(UNOCardType.NUMBER, n, dyeColor));
            }
            for (n = 0; n < 2; ++n) {
                this.cardDeck.add(this.getCard(UNOCardType.SKIP, -1, dyeColor));
                this.cardDeck.add(this.getCard(UNOCardType.REVERSE, -1, dyeColor));
                this.cardDeck.add(this.getCard(UNOCardType.DRAW2, -1, dyeColor));
            }
            this.cardDeck.add(this.getCard(UNOCardType.NUMBER, 0, dyeColor));
            this.cardDeck.add(this.getCard(UNOCardType.WILDCARD, -1, DyeColor.BLACK));
            this.cardDeck.add(this.getCard(UNOCardType.WILDDRAW4, -1, DyeColor.BLACK));
        }
        Collections.shuffle(this.cardDeck);
    }

    public ItemStack nextCard() {
        ItemStack itemStack = this.cardDeck.remove(this.cardDeck.size() - 1);
        ItemMeta itemMeta = itemStack.getItemMeta();
        itemMeta.addItemFlags(new ItemFlag[]{ItemFlag.HIDE_ADDITIONAL_TOOLTIP});
        itemStack.setItemMeta(itemMeta);
        return itemStack;
    }

    public ItemStack getCard(UNOCardType uNOCardType, int n, DyeColor dyeColor) {
        switch (uNOCardType) {
            case NUMBER: {
                return Helper.setItemLore(Helper.setItemName(BannerBuilder.buildCharacter(String.valueOf(n), dyeColor, DyeColor.WHITE), "&" + Helper.getChatColorFromDye(dyeColor) + Helper.upperCaser(this.getNameColor(dyeColor)) + " " + n), this.getStringNode("cards.number.description", new String[0]));
            }
            case DRAW2: {
                return Helper.setItemLore(Helper.setItemName(BannerBuilder.build(dyeColor, new Pattern(DyeColor.WHITE, PatternType.STRIPE_TOP), new Pattern(dyeColor, PatternType.RHOMBUS), new Pattern(DyeColor.WHITE, PatternType.STRIPE_DOWNLEFT), new Pattern(DyeColor.WHITE, PatternType.STRIPE_BOTTOM), new Pattern(DyeColor.GRAY, PatternType.SKULL), new Pattern(dyeColor, PatternType.BORDER)), "&" + Helper.getChatColorFromDye(dyeColor) + Helper.upperCaser(this.getNameColor(dyeColor)) + " " + this.getStringNode("cards.draw2.name", new String[0])), this.getStringNode("cards.draw2.description", new String[0]));
            }
            case REVERSE: {
                return Helper.setItemLore(Helper.setItemName(BannerBuilder.build(dyeColor, new Pattern(DyeColor.WHITE, PatternType.STRIPE_RIGHT), new Pattern(DyeColor.WHITE, PatternType.SQUARE_TOP_RIGHT), new Pattern(DyeColor.WHITE, PatternType.STRIPE_LEFT), new Pattern(DyeColor.WHITE, PatternType.SQUARE_BOTTOM_LEFT), new Pattern(dyeColor, PatternType.BORDER)), "&" + Helper.getChatColorFromDye(dyeColor) + Helper.upperCaser(this.getNameColor(dyeColor)) + " " + this.getStringNode("cards.reverse.name", new String[0])), this.getStringNode("cards.reverse.description", new String[0]));
            }
            case SKIP: {
                return Helper.setItemLore(Helper.setItemName(BannerBuilder.build(dyeColor, new Pattern(DyeColor.WHITE, PatternType.CROSS)), "&" + Helper.getChatColorFromDye(dyeColor) + Helper.upperCaser(this.getNameColor(dyeColor)) + " " + this.getStringNode("cards.skip.name", new String[0])), this.getStringNode("cards.skip.description", new String[0]));
            }
            case WILDCARD: {
                return Helper.setItemLore(Helper.setItemName(BannerBuilder.build(DyeColor.WHITE, new Pattern(DyeColor.LIME, PatternType.DIAGONAL_RIGHT), new Pattern(DyeColor.BLUE, PatternType.DIAGONAL_UP_RIGHT), new Pattern(DyeColor.YELLOW, PatternType.DIAGONAL_LEFT), new Pattern(DyeColor.RED, PatternType.TRIANGLE_TOP), new Pattern(DyeColor.BLACK, PatternType.BORDER)), this.getStringNode("cards.wild.name", new String[0])), this.getStringNode("cards.wild.description", new String[0]));
            }
            case WILDDRAW4: {
                return Helper.setItemLore(Helper.setItemName(BannerBuilder.build(DyeColor.WHITE, new Pattern(DyeColor.LIME, PatternType.DIAGONAL_RIGHT), new Pattern(DyeColor.BLUE, PatternType.DIAGONAL_UP_RIGHT), new Pattern(DyeColor.YELLOW, PatternType.DIAGONAL_LEFT), new Pattern(DyeColor.RED, PatternType.TRIANGLE_TOP), new Pattern(DyeColor.BLACK, PatternType.BORDER), new Pattern(DyeColor.WHITE, PatternType.SKULL)), this.getStringNode("cards.wilddraw4.name", new String[0])), this.getStringNode("cards.wilddraw4.description", new String[0]));
            }
        }
        return null;
    }

    public UNOCard getCardInfo(final ItemStack itemStack) {
        BannerMeta bannerMeta = (BannerMeta)itemStack.getItemMeta();
        UNOCardType uNOCardType = UNOCardType.NUMBER;
        DyeColor dyeColor = DyeColor.WHITE;
        int n = -1;
        if (bannerMeta.getPatterns().contains(new Pattern(DyeColor.WHITE, PatternType.STRIPE_TOP)) && bannerMeta.getPatterns().contains(new Pattern(DyeColor.WHITE, PatternType.STRIPE_DOWNLEFT)) && bannerMeta.getPatterns().contains(new Pattern(DyeColor.WHITE, PatternType.STRIPE_BOTTOM)) && bannerMeta.getPatterns().contains(new Pattern(DyeColor.GRAY, PatternType.SKULL))) {
            uNOCardType = UNOCardType.DRAW2;
            dyeColor = this.getColorName(ChatColor.stripColor((String)itemStack.getItemMeta().getDisplayName()).split(" ")[0]);
        } else if (bannerMeta.getPatterns().contains(new Pattern(DyeColor.WHITE, PatternType.STRIPE_RIGHT)) && bannerMeta.getPatterns().contains(new Pattern(DyeColor.WHITE, PatternType.SQUARE_TOP_RIGHT)) && bannerMeta.getPatterns().contains(new Pattern(DyeColor.WHITE, PatternType.STRIPE_LEFT)) && bannerMeta.getPatterns().contains(new Pattern(DyeColor.WHITE, PatternType.SQUARE_BOTTOM_LEFT))) {
            uNOCardType = UNOCardType.REVERSE;
            dyeColor = this.getColorName(ChatColor.stripColor((String)itemStack.getItemMeta().getDisplayName()).split(" ")[0]);
        } else if (bannerMeta.getPatterns().contains(new Pattern(DyeColor.WHITE, PatternType.CROSS))) {
            uNOCardType = UNOCardType.SKIP;
            dyeColor = this.getColorName(ChatColor.stripColor((String)itemStack.getItemMeta().getDisplayName()).split(" ")[0]);
        } else if (itemStack.getItemMeta().getDisplayName().equals(this.getStringNode("cards.wilddraw4.name", new String[0]))) {
            uNOCardType = UNOCardType.WILDDRAW4;
        } else if (itemStack.getItemMeta().getDisplayName().equals(this.getStringNode("cards.wild.name", new String[0]))) {
            uNOCardType = UNOCardType.WILDCARD;
        } else {
            uNOCardType = UNOCardType.NUMBER;
            dyeColor = this.getColorName(ChatColor.stripColor((String)itemStack.getItemMeta().getDisplayName()).split(" ")[0]);
            n = Integer.parseInt(itemStack.getItemMeta().getDisplayName().split(" ")[1]);
        }
        final UNOCardType uNOCardType2 = uNOCardType;
        final int n2 = n;
        final DyeColor dyeColor2 = dyeColor;
        return new UNOCard(){

            @Override
            public UNOCardType getType() {
                return uNOCardType2;
            }

            @Override
            public int getNumber() {
                return n2;
            }

            @Override
            public DyeColor getColor() {
                return dyeColor2;
            }

            @Override
            public ItemStack getItemStack() {
                return itemStack;
            }
        };
    }

    public String getNameColor(DyeColor dyeColor) {
        switch (dyeColor) {
            case RED: {
                return this.getStringNode("cards.color.red", new String[0]);
            }
            case YELLOW: {
                return this.getStringNode("cards.color.yellow", new String[0]);
            }
            case GREEN: {
                return this.getStringNode("cards.color.green", new String[0]);
            }
            case BLUE: {
                return this.getStringNode("cards.color.blue", new String[0]);
            }
        }
        return "";
    }

    public DyeColor getColorName(String string) {
        if (string.equalsIgnoreCase(this.getStringNode("cards.color.red", new String[0]))) {
            return DyeColor.RED;
        }
        if (string.equalsIgnoreCase(this.getStringNode("cards.color.yellow", new String[0]))) {
            return DyeColor.YELLOW;
        }
        if (string.equalsIgnoreCase(this.getStringNode("cards.color.green", new String[0]))) {
            return DyeColor.GREEN;
        }
        if (string.equalsIgnoreCase(this.getStringNode("cards.color.blue", new String[0]))) {
            return DyeColor.BLUE;
        }
        return DyeColor.WHITE;
    }

    @Override
    public String getName() {
        return "UNO";
    }

    @Override
    public int getMinPlayers() {
        return 2;
    }

    @Override
    public int getMaxPlayers() {
        return 4;
    }

    @Override
    public ChatColor getMinigameNameColor() {
        return ChatColor.RED;
    }

    @Override
    public HashMap<String, Object> registerConfigNodes(HashMap<String, Object> hashMap) {
        hashMap.put("win.title", "&a{player} wins!");
        hashMap.put("win.sub", "&6Has 0 cards!");
        hashMap.put("player", "&7{player} &6{cards} cards");
        hashMap.put("turn", "&6&l{player}'s turn!");
        hashMap.put("pick", "&c&lPick a card from deck!");
        hashMap.put("cards.wild.name", "&4W&6i&2l&1d");
        hashMap.put("cards.wild.description", "&fUse this card and now\n&fyou can set any card\n&7Note: You can't\n&7put 2 wild cards in\n&7one turn");
        hashMap.put("cards.wilddraw4.name", "&4W&6i&2l&1d&6 Draw 4");
        hashMap.put("cards.wilddraw4.description", "&fDraw 4 cards for\n&fthe next player\n&fUse this card and\n&fnow you can set any card\n&7Note: You can't put\n&72 wild cards in\n&7one turn");
        hashMap.put("cards.draw2.name", "Draw 2");
        hashMap.put("cards.draw2.description", "&fDraw 2 cards to the next player");
        hashMap.put("cards.reverse.name", "Reverse");
        hashMap.put("cards.reverse.description", "&fSwitch turn direction\n&7Note: In 2 players this card skip");
        hashMap.put("cards.skip.name", "Skip");
        hashMap.put("cards.skip.description", "&fThe next player misses a turn");
        hashMap.put("cards.number.description", "&fOnly can be used\n&fif has the same color or number\n&fthan center");
        hashMap.put("cards.color.red", "RED");
        hashMap.put("cards.color.yellow", "YELLOW");
        hashMap.put("cards.color.green", "GREEN");
        hashMap.put("cards.color.blue", "BLUE");
        hashMap.put("title.other", "&cUNO: &a{player} &cturn");
        hashMap.put("title.your", "&cUNO: &aYour turn");
        hashMap.put("title.card", "&cUNO: &aPick a card");
        return hashMap;
    }

    @Override
    public LinkedHashMap<String, String> registerDBStats(LinkedHashMap<String, String> linkedHashMap) {
        linkedHashMap.put("cardsPlaced", "INT(10)");
        linkedHashMap.put("wins", "INT(10)");
        linkedHashMap.put("lose", "INT(10)");
        return linkedHashMap;
    }

    @Override
    public ItemStack getItemIcon() {
        return BannerBuilder.buildCharacter("1", DyeColor.RED, DyeColor.WHITE);
    }

    @Override
    public String getGameInstructions() {
        return "The players start with 7 cards#and have to place a card that have#the same color or number#as the card in the center#Or have wild card#You can see the lore of special cards#for chec their actions";
    }

    @Override
    public String getShortName() {
        return "uno";
    }
}

