package com.nt.model.bo.game.holdem;

import com.nt.common.enums.game.holdem.HoldemGameStageV1;
import com.nt.model.bo.game.AbstractGameBO;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class HoldemGameBO extends AbstractGameBO {
    /**
     * @see HoldemGameStageV1
     */
    @ApiModelProperty("当前轮次")
    private Integer currentStage;
    /**
     * @see HoldemCardBO
     */
    @ApiModelProperty("池牌")
    private List<HoldemCardBO> communityCards;
    /**
     * @see HoldemCardBO
     */
    @ApiModelProperty("当前牌堆")
    private List<HoldemCardBO> deck;
    /**
     * @see HoldemCardBO
     */
    @ApiModelProperty("初始牌堆")
    private List<HoldemCardBO> originDeck;
    @ApiModelProperty("庄家位置")
    private Integer dealerPosition;
    @ApiModelProperty("小盲位")
    private Integer smallBlindPosition;
    @ApiModelProperty("大盲位")
    private Integer bigBlindPosition;
    @ApiModelProperty("枪口位")
    private Integer gunPosition;
    @ApiModelProperty("奖池金额")
    private BigDecimal pot;
    @ApiModelProperty("当前最大注额")
    private BigDecimal currentBetAmount;
    @ApiModelProperty("赢家playerId")
    private Long winnerPlayerId;
    @ApiModelProperty("当前动作座位号")
    private Integer curSeatNo;
    @ApiModelProperty("下轮开始座位号")
    private Integer nextRoundStartSeatNo;
}
