package com.nt.model.bo.game;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.jetbrains.annotations.NotNull;

import java.util.Objects;

@Data
@NoArgsConstructor
@AllArgsConstructor
@ApiModel("卡牌")
public class Card implements Comparable<Card> {

    @Override
    public int compareTo(@NotNull Card other) {
        int x = this.rank.ordinal() - other.rank.ordinal();
        if (x == 0) {
            return this.suit.ordinal() - other.suit.ordinal();
        }
        return x;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Card card = (Card) o;
        return rank == card.rank && suit == card.suit;
    }

    @Override
    public int hashCode() {
        return Objects.hash(rank, suit);
    }

    public enum Suit {
        HEARTS, DIAMONDS, CLUBS, SPADES
    }

    public enum Rank {
        TWO, THREE, FOUR, FIVE, SIX, SEVEN, EIGHT, NINE, TEN, JACK, QUEEN, KING, ACE
    }

    @ApiModelProperty("牌值")
    private Rank rank;
    @ApiModelProperty("花色")
    private Suit suit;

    @Override
    public String toString() {
        return rank + " of " + suit;
    }
}
