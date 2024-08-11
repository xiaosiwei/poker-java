package com.nt.model.bo.game.holdem;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class HoldemRewardPoolBO {

    @ApiModelProperty("奖池金额")
    private BigDecimal amount = BigDecimal.ZERO;

    @ApiModelProperty("该奖池应该分红金额")
    private BigDecimal dividendAmount = BigDecimal.ZERO;

    @ApiModelProperty("奖池参与玩家ID列表")
    private List<Long> playerIds = new ArrayList<>();

    @ApiModelProperty("胜者玩家ID列表")
    private List<Long> winnerPlayerIds = new ArrayList<>();

    @ApiModelProperty("奖池编号")
    private int poolNo;

    @ApiModelProperty("玩家注额明细")
    private List<PlayerBet> playerBetList = new ArrayList<>();

    @ApiModelProperty("玩家胜利明细")
    private List<PlayerWin> playerWinList = new ArrayList<>();

    /**
     * 判断两个奖池参与比拼玩家是否想同
     */
    public boolean equalPlayerIds(HoldemRewardPoolBO poolBO) {
        if (this.playerIds.size() != poolBO.getPlayerIds().size()) {
            return false;
        }
        for (Long playerId : playerIds) {
            if (!poolBO.getPlayerIds().contains(playerId)) {
                return false;
            }
        }
        return true;
    }

    public void merge(HoldemRewardPoolBO poolBO) {
        this.amount = this.amount.add(poolBO.getAmount());
        for (PlayerBet playerBet : poolBO.getPlayerBetList()) {
            PlayerBet thisBet = this.getPlayerBet(playerBet.getPlayerId());
            if (null == thisBet) {
                thisBet = new PlayerBet(playerBet.getPlayerId(), playerBet.getAmount());
                this.playerBetList.add(thisBet);
            } else {
                thisBet.setAmount(thisBet.getAmount().add(playerBet.getAmount()));
            }
        }
    }

    public BigDecimal getPlayerBetAmount(Long playerId) {
        PlayerBet playerBet = this.getPlayerBet(playerId);
        return null == playerBet ? BigDecimal.ZERO : playerBet.getAmount();
    }

    public PlayerBet getPlayerBet(Long playerId) {
        for (PlayerBet playerBet : playerBetList) {
            if (playerBet.getPlayerId().compareTo(playerId) == 0) {
                return playerBet;
            }
        }
        return null;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PlayerBet {

        private Long playerId;

        private BigDecimal amount;

    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PlayerWin {

        private Long playerId;

        private BigDecimal amount;

    }

}
