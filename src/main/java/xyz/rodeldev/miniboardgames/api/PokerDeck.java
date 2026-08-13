/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.ChatColor
 *  org.bukkit.DyeColor
 *  org.bukkit.block.banner.Pattern
 *  org.bukkit.block.banner.PatternType
 *  org.bukkit.inventory.ItemStack
 */
package xyz.rodeldev.miniboardgames.api;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.bukkit.ChatColor;
import org.bukkit.DyeColor;
import org.bukkit.block.banner.Pattern;
import org.bukkit.block.banner.PatternType;
import org.bukkit.inventory.ItemStack;
import xyz.rodeldev.miniboardgames.api.PokerCard;
import xyz.rodeldev.miniboardgames.configuration.ConfigurationManager;
import xyz.rodeldev.miniboardgames.utils.BannerBuilder;
import xyz.rodeldev.miniboardgames.utils.Helper;

public class PokerDeck {
    private static final List<PokerCard> DECK = new ArrayList<PokerCard>();
    private List<PokerCard> cards = new ArrayList<PokerCard>();
    public static final Map<PokerCard, ItemStack> CARDS = new HashMap<PokerCard, ItemStack>();

    public static void createCards() {
        CARDS.clear();
        for (PokerCard.Suit suit : PokerCard.Suit.values()) {
            ItemStack itemStack = null;
            switch (suit) {
                case DIAMONDS: {
                    itemStack = BannerBuilder.build(DyeColor.WHITE, new Pattern(DyeColor.RED, PatternType.RHOMBUS));
                    break;
                }
                case HEARTS: {
                    itemStack = BannerBuilder.build(DyeColor.WHITE, new Pattern(DyeColor.RED, PatternType.RHOMBUS), new Pattern(DyeColor.WHITE, PatternType.TRIANGLE_TOP));
                    break;
                }
                case SPADES: {
                    itemStack = BannerBuilder.build(DyeColor.WHITE, new Pattern(DyeColor.BLACK, PatternType.RHOMBUS), new Pattern(DyeColor.WHITE, PatternType.HALF_HORIZONTAL_BOTTOM), new Pattern(DyeColor.BLACK, PatternType.CIRCLE), new Pattern(DyeColor.WHITE, PatternType.TRIANGLE_BOTTOM), new Pattern(DyeColor.BLACK, PatternType.TRIANGLE_BOTTOM), new Pattern(DyeColor.WHITE, PatternType.STRIPE_BOTTOM));
                    break;
                }
                case CLUBS: {
                    itemStack = BannerBuilder.build(DyeColor.BLACK, new Pattern(DyeColor.WHITE, PatternType.STRIPE_TOP), new Pattern(DyeColor.WHITE, PatternType.CURLY_BORDER), new Pattern(DyeColor.WHITE, PatternType.CREEPER), new Pattern(DyeColor.BLACK, PatternType.TRIANGLE_BOTTOM), new Pattern(DyeColor.WHITE, PatternType.STRIPE_BOTTOM), new Pattern(DyeColor.WHITE, PatternType.BORDER));
                }
            }
            for (PokerCard.Rank rank : PokerCard.Rank.values()) {
                String string = null;
                switch (rank) {
                    case ACE: {
                        itemStack.setAmount(1);
                        string = ConfigurationManager.getConfigNode("mbg.cards.rank.ace", String.class);
                        break;
                    }
                    case JACK: {
                        itemStack.setAmount(11);
                        string = ConfigurationManager.getConfigNode("mbg.cards.rank.jack", String.class);
                        break;
                    }
                    case QUEEN: {
                        itemStack.setAmount(12);
                        string = ConfigurationManager.getConfigNode("mbg.cards.rank.queen", String.class);
                        break;
                    }
                    case KING: {
                        itemStack.setAmount(13);
                        string = ConfigurationManager.getConfigNode("mbg.cards.rank.king", String.class);
                        break;
                    }
                    default: {
                        itemStack.setAmount(Integer.valueOf(rank.icon).intValue());
                        string = rank.icon;
                    }
                }
                Helper.setItemName(itemStack, ChatColor.translateAlternateColorCodes((char)'&', (String)ConfigurationManager.getConfigNode("mbg.cards.suit." + suit.name().toLowerCase(), String.class).replace("{rank}", string)));
                CARDS.put(new PokerCard(rank, suit), itemStack.clone());
            }
        }
    }

    public PokerDeck fill() {
        if (DECK.isEmpty()) {
            for (PokerCard.Suit suit : PokerCard.Suit.values()) {
                for (PokerCard.Rank rank : PokerCard.Rank.values()) {
                    DECK.add(new PokerCard(rank, suit));
                }
            }
        }
        this.cards.addAll(DECK);
        return this;
    }

    public PokerDeck shuffle() {
        Collections.shuffle(this.cards);
        return this;
    }

    public PokerCard pop() {
        return this.cards.remove(this.cards.size() - 1);
    }

    public PokerCard random() {
        return this.cards.get(Helper.random.nextInt(this.cards.size()));
    }

    public List<PokerCard> random(int n) {
        ArrayList<PokerCard> arrayList = new ArrayList<PokerCard>();
        for (int i = 0; i < n; ++i) {
            arrayList.add(this.random());
        }
        return arrayList;
    }

    public List<PokerCard> pop(int n) {
        ArrayList<PokerCard> arrayList = new ArrayList<PokerCard>();
        for (int i = 0; i < n; ++i) {
            arrayList.add(this.pop());
        }
        return arrayList;
    }

    public PokerDeck push(PokerCard ... pokerCardArray) {
        this.push(Arrays.asList(pokerCardArray));
        return this;
    }

    public PokerDeck push(List<PokerCard> list) {
        this.cards.addAll(list);
        return this;
    }

    public List<PokerCard> getCards() {
        return this.cards;
    }

    public boolean contains(PokerCard pokerCard) {
        return this.cards.contains(pokerCard);
    }

    public int count(PokerCard.Rank ... rankArray) {
        return (int)this.cards.stream().filter(pokerCard -> {
            for (PokerCard.Rank rank : rankArray) {
                if (pokerCard.getRank() != rank) continue;
                return true;
            }
            return false;
        }).count();
    }

    public String toString() {
        return this.cards.size() + " " + this.cards.stream().map(PokerCard::toString).collect(Collectors.joining(", "));
    }
}

