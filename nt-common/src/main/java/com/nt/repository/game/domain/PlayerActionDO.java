package com.nt.repository.game.domain;

import com.nt.common.enums.game.holdem.HoldemGameStage;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class PlayerActionDO {
    @ApiModelProperty("用户ID")
    private Long userId;
    @ApiModelProperty("PlayerId")
    private Long playerId;
    @ApiModelProperty("gameId")
    private Long gameId;
    @ApiModelProperty("桌子类型")
    private Integer roomType;
    @ApiModelProperty("操作注额")
    private BigDecimal opChipAmount;
    @ApiModelProperty("玩家操作之前剩余可用注额")
    private BigDecimal beforePlayerChipAmount;
    @ApiModelProperty("玩家操作之后剩余可用注额")
    private BigDecimal afterPlayerChipAmount;
    @ApiModelProperty("业务数据")
    private String bizValue;
    /**
     * @see com.nt.common.enums.game.TableAction
     */
    @ApiModelProperty("桌子动作")
    private Integer tableAction;
    @ApiModelProperty("action状态")
    private Integer status;
}
