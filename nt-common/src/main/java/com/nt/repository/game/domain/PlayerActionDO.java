package com.nt.repository.game.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import com.nt.repository.base.BaseDO;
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
@TableName("nt_game_player_action")
public class PlayerActionDO extends BaseDO {
    @ApiModelProperty("用户ID")
    private Long userId;
    @ApiModelProperty("PlayerId")
    private Long playerId;
    @ApiModelProperty("钱包类型")
    private Integer walletType;
    @ApiModelProperty("gameId")
    private Long gameId;
    @ApiModelProperty("游戏类型")
    private Integer roomType;
    @ApiModelProperty("桌子ID，冗余，为发送消息")
    private Long tableId;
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
