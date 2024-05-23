package com.nt.model.bo.game.holdem;

import lombok.Data;

@Data
public class HoldemCardBO {
    public enum Suit {
        HEARTS, DIAMONDS, CLUBS, SPADES
    }

    public enum Rank {
        TWO, THREE, FOUR, FIVE, SIX, SEVEN, EIGHT, NINE, TEN, JACK, QUEEN, KING, ACE
    }

    private final Rank rank;
    private final Suit suit;

    @Override
    public String toString() {
        return rank + " of " + suit;
    }
}
