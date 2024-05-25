package com.nt.model.res.Holdem;

import com.nt.common.enums.game.holdem.HoldemGameStage;
import com.nt.repository.game.domain.PlayerActionDO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@ApiModel(value = "HoldemPlayerResVO", description = "返回玩家信息实体")
public class HoldemPlayerActionResVO extends PlayerActionDO {
    /**
     * @see HoldemGameStage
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
