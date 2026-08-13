/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.ChatColor
 *  org.bukkit.DyeColor
 *  org.bukkit.Material
 *  org.bukkit.block.banner.Pattern
 *  org.bukkit.block.banner.PatternType
 *  org.bukkit.entity.Player
 *  org.bukkit.event.inventory.InventoryClickEvent
 *  org.bukkit.inventory.ItemStack
 *  org.bukkit.inventory.meta.ItemMeta
 */
package xyz.rodeldev.miniboardgames.games.defaultgames;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Stack;
import java.util.stream.Collectors;
import org.bukkit.ChatColor;
import org.bukkit.DyeColor;
import org.bukkit.Material;
import org.bukkit.block.banner.Pattern;
import org.bukkit.block.banner.PatternType;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import xyz.rodeldev.miniboardgames.MBG;
import xyz.rodeldev.miniboardgames.api.PokerCard;
import xyz.rodeldev.miniboardgames.api.PokerDeck;
import xyz.rodeldev.miniboardgames.configuration.ConfigurationManager;
import xyz.rodeldev.miniboardgames.games.InventoryGame;
import xyz.rodeldev.miniboardgames.utils.BannerBuilder;
import xyz.rodeldev.miniboardgames.utils.ChronoAPI;
import xyz.rodeldev.miniboardgames.utils.Helper;

public class Solitaire
extends InventoryGame {
    private ChronoAPI chrono = new ChronoAPI();
    private ItemStack BLANK_CARD = BannerBuilder.build(DyeColor.WHITE, new Pattern(DyeColor.RED, PatternType.SMALL_STRIPES), new Pattern(DyeColor.RED, PatternType.BORDER));
    private PokerDeck deck = new PokerDeck();
    private PokerCard picking = null;
    private int picking_slot = -1;
    private int picking_column = -1;
    private int moves = 0;
    private Stack<PokerCard> pile = new Stack();
    private int[] hidden_tableau = new int[7];
    private List<List<PokerCard>> tableau = new ArrayList<List<PokerCard>>(7);
    private Stack<PokerCard> hidden_tableau_deck = new Stack();
    private PokerCard[] foundation = new PokerCard[4];
    private Map<Integer, PokerCard> slotCards = new HashMap<Integer, PokerCard>();

    @Override
    public HashMap<String, Object> registerConfigNodes(HashMap<String, Object> hashMap) {
        hashMap.put("draw", "&aDraw card ({cards})");
        hashMap.put("hidden", "&aThere are {amount} hidden card(s)");
        hashMap.put("cards", "&aCards ({amount}):");
        hashMap.put("moves", "&aMoves: {moves}");
        hashMap.put("picking", "&aPicking {card}...");
        hashMap.put("picking_column", "&aPicking column {column}...");
        hashMap.put("no_cards", "&cThere are no cards in this pile");
        hashMap.put("win.title", "&a&dCongratulations");
        hashMap.put("win.subtitle", "&7You completed the solitaire in &6{time}!");
        hashMap.put("broadcast.msg", "&4{player} completed the solitaire &6{time}!");
        hashMap.put("broadcast.enabled", true);
        hashMap.put("record.moves", "&aNew moves record reached: {moves}!");
        hashMap.put("different_suit", false);
        return hashMap;
    }

    public boolean canStack(PokerCard.Suit suit, PokerCard.Suit suit2) {
        if (this.getConfigNode("different_suit", Boolean.class).booleanValue()) {
            return suit == suit2;
        }
        return !suit.sameColor(suit2);
    }

    @Override
    public void onGameStart() {
        int n;
        this.deck.fill();
        this.deck.shuffle();
        this.hidden_tableau_deck.addAll(this.deck.pop(Math.floorDiv(this.hidden_tableau.length * (this.hidden_tableau.length - 1), 2)));
        for (n = 0; n < this.hidden_tableau.length; ++n) {
            this.hidden_tableau[n] = n;
        }
        for (n = 0; n < 7; ++n) {
            ArrayList<PokerCard> arrayList = new ArrayList<PokerCard>(13);
            arrayList.add(this.deck.pop());
            this.tableau.add(arrayList);
        }
        this.chrono.start();
        this.updatePile();
        this.updateTableau();
        this.updateFoundation();
    }

    @Override
    public void loop() {
        this.sendToAllClients(this.chrono.getItem(), 51);
    }

    public void updateTableau() {
        this.slotCards.clear();
        for (int i = 0; i < this.tableau.size(); ++i) {
            List<PokerCard> list = this.tableau.get(i);
            int n = i + 2;
            for (int j = 0; j < 3; ++j) {
                this.removeItem(this.getSinglePlayer(), n + j * 9);
            }
            if (this.hidden_tableau[i] != 0 && list.isEmpty()) {
                int n2 = i;
                this.hidden_tableau[n2] = this.hidden_tableau[n2] - 1;
                list.add(this.hidden_tableau_deck.pop());
            }
            if (this.hidden_tableau[i] > 0) {
                this.sendToAllClients(this.createItem(Material.PAPER, 0, this.hidden_tableau[i], this.getStringNode("hidden", "{amount}:" + this.hidden_tableau[i])), n);
                n += 9;
            }
            if (!list.isEmpty()) {
                if (list.size() > 1) {
                    ItemStack itemStack = this.createItem(Material.SLIME_BALL, 0, list.size(), this.getStringNode("cards", "{amount}:" + list.size()));
                    ItemMeta itemMeta = itemStack.getItemMeta();
                    itemMeta.setLore(list.stream().map(pokerCard -> pokerCard.getItemStack().getItemMeta().getDisplayName()).collect(Collectors.toList()));
                    itemStack.setItemMeta(itemMeta);
                    this.sendToAllClients(itemStack, n);
                    n += 9;
                }
                this.slotCards.put(n, list.get(list.size() - 1));
                this.sendToAllClients(list.get(list.size() - 1).getItemStack(), n);
            }
            if (this.hidden_tableau[i] != 0 || !list.isEmpty()) continue;
            this.sendToAllClients(this.createItem(Material.REDSTONE, 0, 1, this.getStringNode("no_cards", new String[0])), n);
        }
    }

    public void updatePile() {
        this.sendToAllClients(this.createItem(Material.ANVIL, 0, Math.max(1, this.deck.getCards().size()), this.getStringNode("draw", "{cards}:" + this.deck.getCards().size())), 0);
        if (!this.pile.isEmpty()) {
            this.sendToAllClients(((PokerCard)this.pile.lastElement()).getItemStack(), 18);
        } else {
            this.removeItem(this.getSinglePlayer(), 18);
        }
    }

    public void updateFoundation() {
        for (int i = 0; i < 4; ++i) {
            this.sendToAllClients(this.foundation[i] == null ? this.BLANK_CARD : this.foundation[i].getItemStack(), i + 45);
        }
    }

    public void pickCard(PokerCard pokerCard, int n) {
        this.picking_column = -1;
        this.picking = pokerCard;
        this.picking_slot = n;
        this.setInventoryTitleAll(this.getStringNode("picking", "{card}:" + pokerCard.getItemStack().getItemMeta().getDisplayName()));
    }

    public void dropCard() {
        if (this.picking != null) {
            this.picking = null;
            this.setInventoryTitleAll(this.getDisplayName());
        }
    }

    public void dropCard(int n, boolean bl) {
        if (this.picking != null) {
            this.dropCard();
            if (bl) {
                if (this.picking_slot == 18) {
                    this.pile.pop();
                    this.updatePile();
                } else if (this.picking_slot > 44 && this.picking_slot < 49) {
                    int n2 = this.picking_slot - 45;
                    if (this.foundation[n2].getRank() == PokerCard.Rank.ACE) {
                        this.foundation[n2] = null;
                        this.updateFoundation();
                    } else {
                        this.foundation[n2] = new PokerCard(this.foundation[n2].getRank().last(), this.foundation[n2].getSuit());
                        this.updateFoundation();
                    }
                } else {
                    int n3 = this.picking_slot % 9;
                    if (n3 >= 1 && n3 <= 8) {
                        List<PokerCard> list = this.tableau.get(n3 - 2);
                        list.remove(list.size() - 1);
                        this.updateTableau();
                    }
                }
            }
        }
        this.checkWin();
    }

    public void checkWin() {
        long l;
        long l2;
        for (int i = 0; i < 4; ++i) {
            if (this.foundation[i] != null && this.foundation[i].getRank() == PokerCard.Rank.KING) continue;
            return;
        }
        Player player = this.getPlayerSingle();
        Helper.spawnFirework(player.getLocation(), 5);
        long l3 = this.getOnlinePlayerStat(this.getSinglePlayer(), "record");
        long l4 = this.chrono.getSpendedTime();
        LinkedHashMap<String, Object> linkedHashMap = new LinkedHashMap<String, Object>();
        if (l4 < l3 || l3 < 1L) {
            this.sendChatMessageAll(Helper.format(ConfigurationManager.getConfigNode("mbg.recordnew", String.class), "{old}:" + (double)l3 / 1000.0 + "s", "{new}:" + (double)l4 / 1000.0 + "s"));
            linkedHashMap.put("record", l4);
        }
        if ((l2 = (long)this.moves) < (l = (long)this.getOnlinePlayerStat(this.getSinglePlayer(), "best_moves")) || l < 1L) {
            this.sendChatMessageAll(this.getStringNode("record.moves", "{moves}:" + l2));
            linkedHashMap.put("best_moves", l4);
        }
        MBG.getDataBaseManager().updateValues(this.getDBName(), this.getSinglePlayer(), linkedHashMap);
        this.incrementStat(this.getSinglePlayer(), "completed", 1);
        this.incrementStat(this.getSinglePlayer(), "moves", this.moves);
        if (this.getConfigNode("broadcast.enabled", Boolean.class).booleanValue()) {
            this.sendChatBroadcast(this.getStringNodeFixed("broadcast.msg", "{time}::" + this.chrono.getReadableTime(), "{player}::" + this.getPlayerSingle().getName()));
        }
        this.sendTitle(this.getStringNode("win.title", new String[0]), this.getStringNodeFixed("win.subtitle", "{time}::" + this.chrono.getReadableTime()), this.getSinglePlayer());
        this.endGame(true, player);
    }

    public void incrementMove() {
        ++this.moves;
        this.sendToAllClients(this.createItem(Material.IRON_AXE, 0, Helper.clamp(this.moves, 1, 64), this.getStringNode("moves", "{moves}:" + this.moves)), 52);
    }

    @Override
    public void onPlayerClickOnGUI(InventoryClickEvent inventoryClickEvent) {
        Object object;
        if (inventoryClickEvent.getSlot() == 0) {
            this.dropCard();
            if (this.deck.getCards().isEmpty()) {
                if (this.pile.isEmpty()) {
                    return;
                }
                while (!this.pile.isEmpty()) {
                    PokerCard pokerCard = this.pile.pop();
                    this.deck.getCards().add(pokerCard);
                }
                this.pile.clear();
            }
            this.incrementMove();
            this.pile.push(this.deck.pop());
            this.updatePile();
            return;
        }
        if (inventoryClickEvent.getSlot() == 18) {
            this.dropCard();
            if (!this.pile.isEmpty() && this.picking != this.pile.lastElement()) {
                this.pickCard((PokerCard)this.pile.lastElement(), 18);
            }
            return;
        }
        if (inventoryClickEvent.getSlot() > 44 && inventoryClickEvent.getSlot() < 49) {
            int n = inventoryClickEvent.getSlot() - 45;
            if (this.picking != null) {
                if (this.picking.getRank() == PokerCard.Rank.ACE && this.foundation[n] == null) {
                    this.foundation[n] = this.picking;
                    this.dropCard(inventoryClickEvent.getSlot(), true);
                    this.incrementMove();
                } else if (this.foundation[n] != null && this.picking.getSuit() == this.foundation[n].getSuit() && this.picking.getRank().last() == this.foundation[n].getRank()) {
                    this.foundation[n] = this.picking;
                    this.dropCard(inventoryClickEvent.getSlot(), true);
                    this.incrementMove();
                }
                this.updateFoundation();
            } else if (this.foundation[n] != null) {
                this.dropCard();
                this.pickCard(this.foundation[n], inventoryClickEvent.getSlot());
            }
            return;
        }
        if (inventoryClickEvent.getSlot() >= 2 && inventoryClickEvent.getSlot() <= 8) {
            List<PokerCard> tableauColumn = this.tableau.get(inventoryClickEvent.getSlot() - 2);
            if (tableauColumn.isEmpty()) {
            if (this.picking != null && this.picking.getRank() == PokerCard.Rank.KING) {
                tableauColumn.add(this.picking);
                this.dropCard(inventoryClickEvent.getSlot(), true);
                this.incrementMove();
                this.updateTableau();
            } else if (this.picking_column != -1 && !this.tableau.get(this.picking_column).isEmpty() && this.tableau.get(this.picking_column).get(0).getRank() == PokerCard.Rank.KING) {
                tableauColumn.addAll((Collection)this.tableau.get(this.picking_column));
                this.tableau.get(this.picking_column).clear();
                this.setInventoryTitleAll(this.getDisplayName());
                this.picking_column = -1;
                this.incrementMove();
                this.updateTableau();
            }
            return;
            }
        }
        object = this.slotCards.get(inventoryClickEvent.getSlot());
        if (this.picking_column != -1 && (object != null || this.slotCards.get(inventoryClickEvent.getSlot() + 9) != null)) {
            int n = inventoryClickEvent.getSlot() % 9 - 2;
            this.setInventoryTitleAll(this.getDisplayName());
            if (n == this.picking_column) {
                this.picking_column = -1;
                return;
            }
            List<PokerCard> list = this.tableau.get(this.picking_column);
            this.picking_column = -1;
            List<PokerCard> list2 = this.tableau.get(n);
            if (list2.isEmpty()) {
                if (!list.isEmpty() && list.get(0).getRank() == PokerCard.Rank.KING) {
                    list2.addAll(list);
                    list.clear();
                    this.incrementMove();
                    this.updateTableau();
                }
                return;
            }
            PokerCard pokerCard = list2.get(list2.size() - 1);
            PokerCard.Rank rank = pokerCard.getRank().last();
            if (rank == null) {
                return;
            }
            for (int i = 0; i < list.size(); ++i) {
                if (rank != list.get(i).getRank()) continue;
                if (!this.canStack(list.get(i).getSuit(), pokerCard.getSuit())) break;
                for (int j = list.size() - 1; j >= i; --j) {
                    list2.add(list.remove(i));
                }
                break;
            }
            this.incrementMove();
            this.updateTableau();
            return;
        }
        if (inventoryClickEvent.getCurrentItem() != null && inventoryClickEvent.getCurrentItem().getType() == Material.SLIME_BALL) {
            int n = inventoryClickEvent.getSlot() % 9 - 2;
            if (this.picking_column == n) {
                this.setInventoryTitleAll(this.getDisplayName());
                this.picking_column = -1;
            } else {
                this.setInventoryTitleAll(this.getStringNode("picking_column", "{column}:" + (n + 1)));
                this.picking_column = n;
            }
            return;
        }
        if (object != null) {
            if (this.picking != null) {
                PokerCard.Rank rank;
                if (this.picking != object && (rank = ((PokerCard)object).getRank().last()) != null && rank == this.picking.getRank() && this.canStack(this.picking.getSuit(), ((PokerCard)object).getSuit())) {
                    int n = inventoryClickEvent.getSlot() % 9;
                    this.tableau.get(n - 2).add(this.picking);
                    this.incrementMove();
                    this.dropCard(inventoryClickEvent.getSlot(), true);
                    this.updateTableau();
                    return;
                }
                this.dropCard();
            } else {
                this.pickCard((PokerCard)object, inventoryClickEvent.getSlot());
            }
            return;
        }
    }

    @Override
    public ItemStack getItemIcon() {
        return BannerBuilder.build(DyeColor.WHITE, new Pattern(DyeColor.RED, PatternType.STRIPE_LEFT), new Pattern(DyeColor.WHITE, PatternType.HALF_HORIZONTAL), new Pattern(DyeColor.RED, PatternType.STRIPE_BOTTOM), new Pattern(DyeColor.RED, PatternType.STRIPE_RIGHT), new Pattern(DyeColor.WHITE, PatternType.BORDER));
    }

    @Override
    public int getMaxPlayers() {
        return 1;
    }

    @Override
    public int getMinPlayers() {
        return 1;
    }

    @Override
    public ChatColor getMinigameNameColor() {
        return ChatColor.RED;
    }

    @Override
    public String getName() {
        return "Solitaire";
    }

    @Override
    public String getShortName() {
        return "solitare";
    }

    @Override
    public String getGameInstructions() {
        return "Complete the deck!";
    }

    @Override
    public LinkedHashMap<String, String> registerDBStats(LinkedHashMap<String, String> linkedHashMap) {
        linkedHashMap.put("completed", "INT(10)");
        linkedHashMap.put("moves", "INT(10)");
        linkedHashMap.put("best_moves", "BIGINT(10)");
        linkedHashMap.put("record", "BIGINT(32)");
        return linkedHashMap;
    }
}

