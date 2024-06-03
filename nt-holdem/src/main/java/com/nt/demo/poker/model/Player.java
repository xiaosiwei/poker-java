package com.nt.demo.poker.model;

import com.nt.model.bo.game.Card;
import lombok.Data;
import java.util.ArrayList;
import java.util.List;

@Data
public class Player {
    private final int userId;
    private final String telegramId;
    private final String username;
    private int chipCount;
    private boolean folded;
    private final List<Card> holeCards;
    private int currentBet;

    public Player(int userId, String telegramId, String username, int initialChips) {
        this.userId = userId;
        this.telegramId = telegramId;
        this.username = username;
        this.chipCount = initialChips;
        this.folded = false;
        this.holeCards = new ArrayList<>();
        this.currentBet = 0;
    }

    public void addCard(Card card) {
        holeCards.add(card);
    }

    public void bet(int amount) {
        chipCount -= amount;
        currentBet += amount;
    }

    public void allIn() {
        currentBet += chipCount;
        chipCount = 0;
    }

    public void win(int amount) {
        chipCount += amount;
    }

    public boolean canBet(int amount) {
        return chipCount >= amount;
    }

    public boolean isAllIn() {
        return chipCount == 0;
    }

    public void fold() {
        this.folded = true;
    }

    public boolean isFolded() {
        return this.folded;
    }

    public void call(int amountToCall) {
        bet(amountToCall);
    }

    public void resetCurrentBet() {
        this.currentBet = 0;
    }
}
