/*
 * Decompiled with CFR 0.152.
 */
package xyz.rodeldev.miniboardgames.games.defaultgames.casino.blackjack;

import xyz.rodeldev.miniboardgames.api.PokerCard;
import xyz.rodeldev.miniboardgames.api.PokerDeck;
import xyz.rodeldev.miniboardgames.utils.Helper;

public class BlackJackDeck
extends PokerDeck {
    protected double bet;
    protected boolean locked;
    protected boolean busted;

    public BlackJackDeck setBet(double d) {
        this.bet = d;
        return this;
    }

    public BlackJackDeck incrementBet(double d) {
        this.bet += d;
        return this;
    }

    public BlackJackDeck draw() {
        PokerCard pokerCard;
        do {
            pokerCard = Helper.publicDeck.random();
        } while (this.getCards().contains(pokerCard));
        this.push(pokerCard);
        return this;
    }

    public int eval() {
        int n = 0;
        int n2 = 0;
        for (PokerCard pokerCard : this.getCards()) {
            if (pokerCard.getRank() == PokerCard.Rank.ACE) {
                ++n2;
                continue;
            }
            n += pokerCard.getRank().face ? 10 : pokerCard.getRank().ordinal() + 1;
        }
        for (int i = 0; i < n2; ++i) {
            n += n > 10 ? 1 : 11;
        }
        return n;
    }
}

