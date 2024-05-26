package com.nt.demo.poker;

import com.nt.common.enums.game.holdem.HoldemGameStageV1;
import com.nt.demo.poker.model.*;

import java.util.ArrayList;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        // Initialize players
        List<Player> players = new ArrayList<>();
        players.add(new Player(1, "telegramId1", "username1", 1000));
        players.add(new Player(2, "telegramId2", "username2", 1000));
        players.add(null); // Empty seat
        players.add(new Player(4, "telegramId4", "username4", 1000));
        players.add(null); // Empty seat
        players.add(new Player(6, "telegramId6", "username6", 1000));
        players.add(new Player(7, "telegramId7", "username7", 1000));
        players.add(null); // Empty seat

        int smallBlindAmount = 10; // Small blind amount
        int bigBlindAmount = 20; // Big blind amount
        int minBet = 20; // Minimum bet amount
        int maxBet = 100; // Maximum bet amount

        // Run games with rotating dealer position
        for (int gameNum = 1; gameNum <= 8; gameNum++) {
            try {
                Game game = new Game(players, smallBlindAmount, bigBlindAmount, minBet, maxBet);
                System.out.println("Starting Game #" + gameNum);

                // Deal hole cards to each player
                game.dealHoleCards();
                System.out.println("Hole Cards:");
                for (Player player : players) {
                    if (player != null) {
                        System.out.println("Player " + player.getUserId() + ": " + player.getHoleCards());
                    }
                }

                // Place blinds
                game.placeBlinds();

                // Simulate betting rounds and card dealing stages
                while (game.getCurrentStage() != HoldemGameStageV1.SHOWDOWN) {
                    System.out.println("\n" + game.getCurrentStage() + " betting round:");
                    game.nextBettingRound();
                    game.advanceStage();

                    if (game.getCurrentStage() != HoldemGameStageV1.SHOWDOWN) {
                        System.out.println("Community Cards: " + game.getCommunityCards());
                    }
                }

                // Determine the best hands and winners
                game.determineWinners();

                System.out.println();

                // Reset game state for the next game
                for (Player player : players) {
                    if (player != null) {
                        player.setFolded(false);
                        player.getHoleCards().clear();
                    }
                }
            } catch (IllegalArgumentException e) {
                System.out.println("Game #" + gameNum + " cannot start: " + e.getMessage());
            }
        }
    }
}
