package com.nt.model.res.Holdem;

import com.nt.model.bo.game.Card;
import com.nt.model.bo.game.holdem.HoldemRewardPoolBO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;


@Data
@ApiModel(value = "HoldemGameResVO", description = "返回游戏信息实体")
public class HoldemGameResVO {

    @ApiModelProperty("游戏ID")
    private Long id;
    /**
     * @see com.nt.common.enums.game.GameStatus
     */
    @ApiModelProperty("游戏状态")
    private Integer status;
    @ApiModelProperty("当前轮次")
    private Integer currentStage;
    @ApiModelProperty("池牌")
    private List<Card> communityCards;
    @ApiModelProperty("庄家位置")
    private Integer dealerPosition;
    @ApiModelProperty("小盲位")
    private Integer smallBlindPosition;
    @ApiModelProperty("大盲位")
    private Integer bigBlindPosition;
    @ApiModelProperty("奖池金额")
    private BigDecimal pot;
    @ApiModelProperty("当前最大注额")
    private BigDecimal currentBetAmount = BigDecimal.ZERO;
    @ApiModelProperty("当前加注金额")
    private BigDecimal currentRaise = BigDecimal.ZERO;

    @ApiModelProperty("当前奖池列表")
    private List<HoldemRewardPoolBO> pools;
}
