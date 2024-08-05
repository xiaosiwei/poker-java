package com.nt.model.bo.game.holdem;

import com.nt.model.bo.game.AbstractGameBO;
import com.nt.model.bo.game.Card;
import com.nt.model.bo.game.GameSettlementBO;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class HoldemGameBO extends AbstractGameBO {
    /**
     * @see com.nt.common.enums.game.holdem.HoldemGameStage
     */
    @ApiModelProperty("当前轮次")
    private Integer currentStage;
    /**
     * 保险状态
     *
     * @see com.nt.common.enums.game.holdem.IncrStatus
     */
    private Integer incrStatus;
    /**
     * 保险赔率
     */
    private BigDecimal incrOdds;

    /**
     * 赔付金额
     */
    private BigDecimal oddsAmount;
    /**
     * 保险玩家ID
     */
    private Long incrPlayerId;
    /**
     * 保险金额
     */
    private BigDecimal incrAmount;
    /**
     * @see Card
     */
    @ApiModelProperty("池牌")
    private List<Card> communityCards;
    /**
     * @see Card
     */
    @ApiModelProperty("当前牌堆")
    private List<Card> deck;
    /**
     * @see Card
     */
    @ApiModelProperty("初始牌堆")
    private List<Card> originDeck;
    @ApiModelProperty("庄家位置")
    private Integer dealerPosition;
    @ApiModelProperty("小盲位")
    private Integer smallBlindPosition;
    @ApiModelProperty("大盲位")
    private Integer bigBlindPosition;
    @ApiModelProperty("枪口位")
    private Integer gunPosition;
    @ApiModelProperty("奖池金额")
    private BigDecimal pot = BigDecimal.ZERO;
    @ApiModelProperty("奖池信息")
    private List<HoldemRewardPoolBO> rewardPoolList;
    @ApiModelProperty("当前最大注额")
    private BigDecimal currentBetAmount = BigDecimal.ZERO;
    @ApiModelProperty("当前加注金额")
    private BigDecimal currentRaise = BigDecimal.ZERO;

    @ApiModelProperty("胜者列表")
    List<GameSettlementBO.GameWinnerInfo> winners;
    @ApiModelProperty("当前动作座位号")
    private Integer curSeatNo;
    @ApiModelProperty("当前可执行动作列表")
    private List<Integer> curActs;

    @ApiModelProperty("当前动作ID")
    private Long curActionId;
    @ApiModelProperty("下轮开始座位号")
    private Integer nextRoundStartSeatNo;
}
