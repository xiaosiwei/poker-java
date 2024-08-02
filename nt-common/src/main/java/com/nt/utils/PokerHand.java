package com.nt.utils;

import com.google.common.collect.Lists;
import com.nt.model.bo.game.Card;
import io.lettuce.core.ScriptOutputType;
import jodd.util.MathUtil;
import lombok.Data;

import java.util.*;
import java.util.stream.Collectors;

@Data
public class PokerHand implements Comparable<PokerHand> {
    private final List<Card> cards;
    private final HandRank rank;

    public enum HandRank {
        HIGH_CARD, ONE_PAIR, TWO_PAIR, THREE_OF_A_KIND, STRAIGHT, FLUSH, FULL_HOUSE, FOUR_OF_A_KIND, STRAIGHT_FLUSH, ROYAL_FLUSH
    }

    @Override
    public int compareTo(PokerHand other) {
        // First compare hand ranks
        int rankComparison = this.rank.compareTo(other.rank);
        if (rankComparison != 0) {
            return rankComparison;
        }

        // Handle specific comparison logic based on hand rank
        switch (this.rank) {
            case ROYAL_FLUSH:
            case STRAIGHT_FLUSH:
            case FLUSH:
            case STRAIGHT:
                // For these ranks, compare the highest card
                return compareHighestCard(this.cards, other.cards);
            case FOUR_OF_A_KIND:
                // For Four of a Kind, compare the rank of the four cards
                return compareFourOfAKind(this.cards, other.cards);
            case FULL_HOUSE:
                // For Full House, compare the rank of the three cards forming the set
                return compareFullHouse(this.cards, other.cards);
            case THREE_OF_A_KIND:
                // For Three of a Kind, compare the rank of the three cards forming the set
                return compareThreeOfAKind(this.cards, other.cards);
            case TWO_PAIR:
                // For Two Pair, compare the ranks of the higher pairs first, then lower pairs, and then kickers
                return compareTwoPair(this.cards, other.cards);
            case ONE_PAIR:
                // For One Pair, compare the rank of the pair, then kickers
                return compareOnePair(this.cards, other.cards);
            case HIGH_CARD:
                // For High Card, compare the highest card
                return compareHighestCard(this.cards, other.cards);
            default:
                return 0;
        }
    }

    private int compareHighestCard(List<Card> thisCards, List<Card> otherCards) {
        List<Card.Rank> thisRanks = getSortedRanks(thisCards);
        List<Card.Rank> otherRanks = getSortedRanks(otherCards);

        Boolean thisA2345 = HandEvaluator.isA2345(thisRanks);
        Boolean otherA2345 = HandEvaluator.isA2345(otherRanks);

        if (thisA2345 || otherA2345) {
            if (!otherA2345) {
                return -1;
            }
            if (!thisA2345) {
                return 1;
            }
            return 0;
        }

        for (int i = 0; i < thisRanks.size(); i++) {
            int rankComparison = thisRanks.get(i).compareTo(otherRanks.get(i));
            if (rankComparison != 0) {
                return rankComparison;
            }
        }
        return 0; // If all ranks are equal, it's a tie
    }

    private int compareFourOfAKind(List<Card> thisCards, List<Card> otherCards) {
        int thisFourRank = findNOfAKindRank(thisCards, 4);
        int otherFourRank = findNOfAKindRank(otherCards, 4);
        if (thisFourRank != otherFourRank) {
            return Integer.compare(thisFourRank, otherFourRank);
        }
        return compareHighKicker(thisCards, otherCards, Arrays.asList(thisFourRank), Arrays.asList(otherFourRank));
    }

    private int compareFullHouse(List<Card> thisCards, List<Card> otherCards) {
        int thisThreeRank = findNOfAKindRank(thisCards, 3);
        int otherThreeRank = findNOfAKindRank(otherCards, 3);

        // 三条不相等
        if (thisThreeRank != otherThreeRank) {
            return Integer.compare(thisThreeRank, otherThreeRank);
        }

        // 判断两条
        int thisTwoRank = findNOfAKindRank(thisCards, 2, thisThreeRank);
        int otherTwoRank = findNOfAKindRank(otherCards, 2, otherThreeRank);
        return Integer.compare(thisTwoRank, otherTwoRank);
    }

    private int compareThreeOfAKind(List<Card> thisCards, List<Card> otherCards) {
        int thisThreeRank = findNOfAKindRank(thisCards, 3);
        int otherThreeRank = findNOfAKindRank(otherCards, 3);
        if (thisThreeRank != otherThreeRank) {
            return Integer.compare(thisThreeRank, otherThreeRank);
        }

        return compareHighKicker(thisCards, otherCards, Arrays.asList(thisThreeRank), Arrays.asList(otherThreeRank));
    }

    private int compareHighKicker(List<Card> thisCards, List<Card> otherCards,
                                  List<Integer> thisRanks, List<Integer> otherRanks) {
        // If both Two Pairs have the same ranks for both pairs, compare the kickers
        List<Card.Rank> thisKickers = getKickers(getSortedRanks(thisCards), thisRanks);
        List<Card.Rank> otherKickers = getKickers(getSortedRanks(otherCards), otherRanks);

        for (int i = 0; i < thisKickers.size(); i++) {
            int kickerComparison = thisKickers.get(i).compareTo(otherKickers.get(i));
            if (kickerComparison != 0) {
                return kickerComparison;
            }
        }

        return 0;
    }

    private int compareTwoPair(List<Card> thisCards, List<Card> otherCards) {
        // 先暂时这样写，有点low
        Integer tmpRank;
        int thisHigherPairRank = findNOfAKindRank(thisCards, 2);
        int thisLowerPairRank = findNOfAKindRank(thisCards, 2, thisHigherPairRank);
        if (thisHigherPairRank < thisLowerPairRank) {
            tmpRank = thisHigherPairRank;
            thisHigherPairRank = thisLowerPairRank;
            thisLowerPairRank = tmpRank;
        }

        int otherHigherPairRank = findNOfAKindRank(otherCards, 2);
        int otherLowerPairRank = findNOfAKindRank(otherCards, 2, otherHigherPairRank);
        if (otherHigherPairRank < otherLowerPairRank) {
            tmpRank = otherHigherPairRank;
            otherHigherPairRank = otherLowerPairRank;
            otherLowerPairRank = tmpRank;
        }

        // Compare higher pairs first
        int higherPairComparison = Integer.compare(thisHigherPairRank, otherHigherPairRank);
        if (higherPairComparison != 0) {
            return higherPairComparison;
        }

        // If higher pairs are equal, compare lower pairs
        int lowerPairComparison = Integer.compare(thisLowerPairRank, otherLowerPairRank);
        if (lowerPairComparison != 0) {
            return lowerPairComparison;
        }

        // If both Two Pairs have the same ranks for both pairs, compare the kickers
        return compareHighKicker(thisCards, otherCards,
                Arrays.asList(thisHigherPairRank, thisLowerPairRank), Arrays.asList(otherHigherPairRank, otherLowerPairRank));
    }

//    public static void main(String[] args) {
//        List<Card> comCards = Lists.newArrayList();
//        comCards.add(new Card(Card.Rank.JACK, Card.Suit.HEARTS));
//        comCards.add(new Card(Card.Rank.EIGHT, Card.Suit.CLUBS));
//        comCards.add(new Card(Card.Rank.EIGHT, Card.Suit.SPADES));
//        comCards.add(new Card(Card.Rank.EIGHT, Card.Suit.CLUBS));
//        comCards.add(new Card(Card.Rank.EIGHT, Card.Suit.CLUBS));
//
//        List<Card> thisCards = Lists.newArrayList();
//        thisCards.add(new Card(Card.Rank.KING, Card.Suit.HEARTS));
//        thisCards.add(new Card(Card.Rank.SIX, Card.Suit.HEARTS));
//        thisCards.addAll(comCards);
//
//        List<Card> otherCards = Lists.newArrayList();
//        otherCards.add(new Card(Card.Rank.ACE, Card.Suit.SPADES));
//        otherCards.add(new Card(Card.Rank.QUEEN, Card.Suit.DIAMONDS));
//        otherCards.addAll(comCards);
//
//        PokerHand thisHand = new PokerHand(thisCards, HandRank.FOUR_OF_A_KIND);
//        PokerHand otherHand = new PokerHand(otherCards, HandRank.FOUR_OF_A_KIND);
//        System.out.println(thisHand.compareTo(otherHand));
//    }


    private int compareOnePair(List<Card> thisCards, List<Card> otherCards) {
        int thisPairRank = findNOfAKindRank(thisCards, 2);
        int otherPairRank = findNOfAKindRank(otherCards, 2);
        if (thisPairRank != otherPairRank) {
            return Integer.compare(thisPairRank, otherPairRank);
        }

        return compareHighKicker(thisCards, otherCards, Arrays.asList(thisPairRank), Arrays.asList(otherPairRank));
    }


    private List<Card.Rank> getSortedRanks(List<Card> cards) {
        return cards.stream()
                .map(Card::getRank)
                .sorted(Comparator.reverseOrder())
                .collect(Collectors.toList());
    }

    private int findNOfAKindRank(List<Card> cards, int n) {
        return findNOfAKindRank(cards, n, -1);
    }

    private int findNOfAKindRank(List<Card> cards, int n, int excludeRank) {
        Map<Card.Rank, Long> rankCounts = cards.stream()
                .filter(card -> card.getRank().ordinal() != excludeRank)
                .collect(Collectors.groupingBy(Card::getRank, Collectors.counting()));

        for (Map.Entry<Card.Rank, Long> entry : rankCounts.entrySet()) {
            if (entry.getValue() == n) {
                return entry.getKey().ordinal();
            }
        }
        return -1; // No set of n found
    }

    private List<Card.Rank> getKickers(List<Card.Rank> ranks, List<Integer> excludedRanks) {
        Set<Integer> excludedSet = excludedRanks.stream().collect(Collectors.toSet());
        return ranks.stream()
                .filter(rank -> !excludedSet.contains(rank.ordinal()))
                .limit(3) // Limit to 3 kickers
                .collect(Collectors.toList());
    }
}
