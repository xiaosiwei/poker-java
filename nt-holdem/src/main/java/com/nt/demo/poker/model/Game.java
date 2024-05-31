package com.nt.demo.poker.model;

import com.nt.common.enums.game.holdem.HoldemPlayerAction;
import com.nt.common.enums.game.holdem.HoldemGameStageV1;
import com.nt.helper.HandEvaluator;
import com.nt.helper.PokerHand;
import com.nt.model.bo.game.Card;
import lombok.Data;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

@Data
public class Game {
    private final List<Player> players;
    private final List<Card> communityCards;
    private List<Card> deck;
    private int dealerPosition;
    private int smallBlindPosition;
    private int bigBlindPosition;
    private int currentBet;
    private int pot;
    private HoldemGameStageV1 currentStage;
    private int smallBlindAmount;
    private int bigBlindAmount;
    private int minBet;
    private int maxBet;
    private final Random random = new Random();

    public Game(List<Player> players, int smallBlindAmount, int bigBlindAmount, int minBet, int maxBet) {
        this.players = players;
        this.communityCards = new ArrayList<>();
        this.currentBet = 0;
        this.pot = 0;
        this.currentStage = HoldemGameStageV1.PREFLOP;
        this.smallBlindAmount = smallBlindAmount;
        this.bigBlindAmount = bigBlindAmount;
        this.minBet = minBet;
        this.maxBet = maxBet;
        initializeDeck();
        shuffleDeck();
        assignBlindPositions();
    }

    private void initializeDeck() {
        this.deck = new ArrayList<>();
        for (Card.Suit suit : Card.Suit.values()) {
            for (Card.Rank rank : Card.Rank.values()) {
                this.deck.add(new Card(rank, suit));
            }
        }
    }

    private void shuffleDeck() {
        Collections.shuffle(deck);
    }

    private void assignBlindPositions() {
        List<Integer> occupiedSeats = new ArrayList<>();
        for (int i = 0; i < players.size(); i++) {
            if (players.get(i) != null) {
                occupiedSeats.add(i);
            }
        }

        if (occupiedSeats.size() < 2) {
            throw new IllegalArgumentException("At least 2 players are required to start the game.");
        }

        dealerPosition = occupiedSeats.get(0);
        smallBlindPosition = occupiedSeats.get(1 % occupiedSeats.size());
        bigBlindPosition = occupiedSeats.get(2 % occupiedSeats.size());
    }

    public void dealHoleCards() {
        for (Player player : players) {
            if (player != null) {
                player.getHoleCards().clear();
                player.addCard(deck.remove(0));
                player.addCard(deck.remove(0));
            }
        }
    }

    public void placeBlinds() {
        Player smallBlindPlayer = players.get(smallBlindPosition);
        Player bigBlindPlayer = players.get(bigBlindPosition);

        if (smallBlindPlayer != null) {
            smallBlindPlayer.bet(smallBlindAmount); // Place small blind
            pot += smallBlindAmount;
        }

        if (bigBlindPlayer != null) {
            bigBlindPlayer.bet(bigBlindAmount); // Place big blind
            pot += bigBlindAmount;
        }

        currentBet = bigBlindAmount; // The current bet to call is the big blind
    }

    public void advanceStage() {
        switch (currentStage) {
            case PREFLOP:
                currentStage = HoldemGameStageV1.FLOP.FLOP;
                communityCards.add(deck.remove(0));
                communityCards.add(deck.remove(0));
                communityCards.add(deck.remove(0));
                break;
            case FLOP:
                currentStage = HoldemGameStageV1.TURN;
                communityCards.add(deck.remove(0));
                break;
            case TURN:
                currentStage = HoldemGameStageV1.FLOP.RIVER;
                communityCards.add(deck.remove(0));
                break;
            case RIVER:
                currentStage = HoldemGameStageV1.FLOP.SHOWDOWN;
                break;
        }
    }

    public List<Card> getCommunityCards() {
        return new ArrayList<>(communityCards);
    }

    public void determineWinners() {
        HandEvaluator evaluator = new HandEvaluator();
        List<Player> activePlayers = new ArrayList<>();
        for (Player player : players) {
            if (player != null && !player.isFolded() && player.getChipCount() > 0) {
                activePlayers.add(player);
            }
        }

        while (pot > 0 && !activePlayers.isEmpty()) {
            Player winner = null;
            PokerHand bestHand = null;
            int minChipCount = Integer.MAX_VALUE;

            for (Player player : activePlayers) {
                PokerHand hand = evaluator.evaluateHand(player.getHoleCards(), getCommunityCards());
                System.out.println("Player " + player.getUserId() + " hand: " + hand);
                if (bestHand == null || hand.compareTo(bestHand) > 0) {
                    bestHand = hand;
                    winner = player;
                }
                minChipCount = Math.min(minChipCount, player.getChipCount());
            }

            if (winner != null) {
                int potContribution = minChipCount * activePlayers.size();
                int sidePotWinnings = Math.min(pot, potContribution);
                winner.win(sidePotWinnings);
                pot -= sidePotWinnings;
                activePlayers.removeIf(player -> player.getChipCount() == 0);
            }
        }
    }

    public void nextBettingRound() {
        for (Player player : players) {
            if (player == null || player.isFolded() || player.isAllIn()) {
                continue;
            }

            // Simulate a player action (in reality, this should come from player input)
            HoldemPlayerAction action = determinePlayerAction(player);
            executePlayerAction(player, action);
        }

        // Reset current bets after the round
        for (Player player : players) {
            if (player != null) {
                player.resetCurrentBet();
            }
        }
    }

    private HoldemPlayerAction determinePlayerAction(Player player) {
        // This is a placeholder. Replace with logic to get actual player action
        Random random = new Random();
        int actionIndex = random.nextInt(HoldemPlayerAction.values().length);
        return HoldemPlayerAction.values()[actionIndex];
    }

    private void executePlayerAction(Player player, HoldemPlayerAction action) {
        switch (action) {
            case CHECK:
                // No action needed if check is valid
                break;
            case BET:
                int betAmount = Math.min(player.getChipCount(), 20); // Example bet amount
                player.bet(betAmount);
                currentBet = betAmount;
                pot += betAmount;
                break;
            case CALL:
                int callAmount = currentBet - player.getCurrentBet();
                player.call(callAmount);
                pot += callAmount;
                break;
            case RAISE:
                int raiseAmount = Math.min(player.getChipCount(), 40); // Example raise amount
                player.bet(raiseAmount);
                currentBet += raiseAmount;
                pot += raiseAmount;
                break;
            case FOLD:
                player.fold();
                break;
            case ALL_IN:
                int allInAmount = player.getChipCount();
                player.allIn();
                currentBet += allInAmount;
                pot += allInAmount;
                break;
        }
    }
}
