package com.nt.utils;

import com.nt.model.bo.game.Card;
import org.apache.commons.collections4.CollectionUtils;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class HandEvaluator {
    public PokerHand evaluateHand(List<Card> holeCards, List<Card> communityCards) {
        List<Card> allCards = new ArrayList<>(holeCards);
        if (CollectionUtils.isEmpty(communityCards)) {
            return evaluateHand(allCards);
        }
        allCards.addAll(communityCards);

        // Evaluate the best hand from all possible 5-card combinations
        PokerHand bestHand = null;
        List<List<Card>> combinations = getCombinations(allCards, 5);
        for (List<Card> combo : combinations) {
            PokerHand hand = new PokerHand(combo, determineHandRank(combo));
            if (bestHand == null || hand.compareTo(bestHand) > 0) {
                bestHand = hand;
            }
        }
        return bestHand;
    }

    public PokerHand evaluateHand(List<Card> fiveCards) {
        return new PokerHand(fiveCards, determineHandRank(fiveCards));
    }

    public static PokerHand.HandRank determineHandRank(List<Card> cards) {
        if (isRoyalFlush(cards)) {
            return PokerHand.HandRank.ROYAL_FLUSH;
        } else if (isStraightFlush(cards)) {
            return PokerHand.HandRank.STRAIGHT_FLUSH;
        } else if (isFourOfAKind(cards)) {
            return PokerHand.HandRank.FOUR_OF_A_KIND;
        } else if (isFullHouse(cards)) {
            return PokerHand.HandRank.FULL_HOUSE;
        } else if (isFlush(cards)) {
            return PokerHand.HandRank.FLUSH;
        } else if (isStraight(cards)) {
            return PokerHand.HandRank.STRAIGHT;
        } else if (isThreeOfAKind(cards)) {
            return PokerHand.HandRank.THREE_OF_A_KIND;
        } else if (isTwoPair(cards)) {
            return PokerHand.HandRank.TWO_PAIR;
        } else if (isOnePair(cards)) {
            return PokerHand.HandRank.ONE_PAIR;
        } else {
            return PokerHand.HandRank.HIGH_CARD;
        }
    }

    private static boolean isRoyalFlush(List<Card> cards) {
        if (isStraightFlush(cards)) {
            List<Card.Rank> ranks = cards.stream().map(Card::getRank).collect(Collectors.toList());
            return ranks.contains(Card.Rank.ACE) && ranks.contains(Card.Rank.KING);
        }
        return false;
    }

    private static boolean isStraightFlush(List<Card> cards) {
        return isFlush(cards) && isStraight(cards);
    }

    private static boolean isFourOfAKind(List<Card> cards) {
        return nOfAKind(cards, 4);
    }

    private static boolean isFullHouse(List<Card> cards) {
        Map<Card.Rank, Long> rankCounts = countRanks(cards);
        return rankCounts.containsValue(3L) && rankCounts.containsValue(2L);
    }

    private static boolean isFlush(List<Card> cards) {
        Map<Card.Suit, Long> suitCounts = countSuits(cards);
        return suitCounts.values().stream().anyMatch(count -> count >= 5);
    }


    private static boolean isStraight(List<Card> cards) {
        List<Card.Rank> ranks = cards.stream().map(Card::getRank).distinct().sorted().collect(Collectors.toList());
        if (ranks.size() < 5) {
            return false;
        }
        for (int i = 0; i < ranks.size() - 1; i++) {
            if (ranks.get(i).ordinal() + 1 != ranks.get(i + 1).ordinal()) {
                return isA2345(ranks);
            }
        }
        return true;
    }
    public static boolean isA2345(List<Card.Rank> ranks){
        //排序
        ranks.sort(Comparator.comparing(Card.Rank::ordinal));
        //头=2，尾=A，
        if (ranks.get(0).equals(Card.Rank.TWO) && ranks.get(ranks.size() - 1).equals(Card.Rank.ACE)) {
            for (int i = 0; i < ranks.size() - 2; i++) {
                if (ranks.get(i).ordinal() + 1 != ranks.get(i + 1).ordinal()) {
                    return false;
                }
            }
            return true;
        }
        return false;
    }

    private static boolean isThreeOfAKind(List<Card> cards) {
        return nOfAKind(cards, 3);
    }

    private static boolean isTwoPair(List<Card> cards) {
        Map<Card.Rank, Long> rankCounts = countRanks(cards);
        return rankCounts.values().stream().filter(count -> count >= 2).count() == 2;
    }

    private static boolean isOnePair(List<Card> cards) {
        return nOfAKind(cards, 2);
    }

    private static boolean nOfAKind(List<Card> cards, int n) {
        Map<Card.Rank, Long> rankCounts = countRanks(cards);
        return rankCounts.containsValue((long) n);
    }

    private static Map<Card.Rank, Long> countRanks(List<Card> cards) {
        return cards.stream().collect(Collectors.groupingBy(Card::getRank, Collectors.counting()));
    }

    private static Map<Card.Suit, Long> countSuits(List<Card> cards) {
        return cards.stream().collect(Collectors.groupingBy(Card::getSuit, Collectors.counting()));
    }


    private List<List<Card>> getCombinations(List<Card> cards, int k) {
        List<List<Card>> combinations = new ArrayList<>();
        getCombinationsHelper(cards, k, 0, new ArrayList<>(), combinations);
        return combinations;
    }

    private void getCombinationsHelper(List<Card> cards, int k, int start, List<Card> current, List<List<Card>> combinations) {
        if (current.size() == k) {
            combinations.add(new ArrayList<>(current));
            return;
        }

        for (int i = start; i < cards.size(); i++) {
            current.add(cards.get(i));
            getCombinationsHelper(cards, k, i + 1, current, combinations);
            current.remove(current.size() - 1);
        }
    }
}
