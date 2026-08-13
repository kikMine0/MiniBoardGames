/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.inventory.ItemStack
 */
package xyz.rodeldev.miniboardgames.api;

import java.util.Objects;
import org.bukkit.inventory.ItemStack;
import xyz.rodeldev.miniboardgames.api.PokerDeck;

public class PokerCard {
    private Rank rank;
    private Suit suit;

    public PokerCard(Rank rank, Suit suit) {
        this.rank = rank;
        this.suit = suit;
    }

    public ItemStack getItemStack() {
        if (PokerDeck.CARDS.isEmpty()) {
            PokerDeck.createCards();
        }
        return PokerDeck.CARDS.get(this);
    }

    public Rank getRank() {
        return this.rank;
    }

    public Suit getSuit() {
        return this.suit;
    }

    public String toString() {
        return (Object)((Object)this.rank) + " " + (Object)((Object)this.suit);
    }

    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }
        if (object == null || this.getClass() != object.getClass()) {
            return false;
        }
        PokerCard pokerCard = (PokerCard)object;
        return this.rank == pokerCard.rank && this.suit == pokerCard.suit;
    }

    public int hashCode() {
        return Objects.hash(new Object[]{this.rank, this.suit});
    }

    public static enum Rank {
        ACE("A", false),
        TWO("2", false),
        THREE("3", false),
        FOUR("4", false),
        FIVE("5", false),
        SIX("6", false),
        SEVEN("7", false),
        EIGHT("8", false),
        NINE("9", false),
        TEN("10", false),
        JACK("J", true),
        QUEEN("Q", true),
        KING("K", true);

        public String icon;
        public boolean face;

        private Rank(String string2, boolean bl) {
            this.icon = string2;
            this.face = bl;
        }

        public Rank last() {
            int n = this.ordinal() - 1;
            return n == -1 ? null : Rank.values()[n];
        }
    }

    public static enum Suit {
        CLUBS('\u2663'),
        DIAMONDS('\u2666'),
        HEARTS('\u2665'),
        SPADES('\u2660');

        public char icon;

        private Suit(char c) {
            this.icon = c;
        }

        public boolean sameColor(Suit suit) {
            return (this == CLUBS || this == SPADES) == (suit == CLUBS || suit == SPADES);
        }
    }
}

