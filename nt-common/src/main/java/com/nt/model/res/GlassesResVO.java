package com.nt.model.res;

import com.nt.model.bo.game.Card;
import com.nt.utils.HandEvaluator;
import com.nt.utils.PokerHand;
import io.swagger.annotations.ApiModel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.jetbrains.annotations.NotNull;

import java.util.List;


@Data
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "GlassesResVO", description = "GlassesResVO")
public class GlassesResVO {

    private List<Player> players;

    @Data
    public static class Player implements Comparable<Player> {

        private Integer rank;
        private List<Card> finalCards;

        private Integer seatNo;

        private Boolean you;

        private boolean allIn;

        private boolean fold;

        @Override
        public int compareTo(@NotNull Player other) {
            HandEvaluator evaluator = new HandEvaluator();
            PokerHand thisHand = evaluator.evaluateHand(this.finalCards);
            PokerHand otherHand = evaluator.evaluateHand(other.getFinalCards());
            return thisHand.compareTo(otherHand);
        }
    }
}
