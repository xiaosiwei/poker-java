package com.nt.model.bo.game.holdem;

import com.nt.common.enums.game.holdem.HoldemGameStageV1;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class HoldemPlayerActionBO {
    /**
     * @see com.nt.common.enums.game.holdem.HoldemGameStage
     */
    @ApiModelProperty("游戏轮次")
    private Integer gameStage;
    /**
     * @see com.nt.common.enums.game.holdem.HoldemPlayerAction
     */
    @ApiModelProperty("玩家动作")
    private Integer action;
    @ApiModelProperty("操作前池中注额")
    private BigDecimal beforeGameBet;
    @ApiModelProperty("操作后池中注额")
    private BigDecimal afterGameBet;
}
