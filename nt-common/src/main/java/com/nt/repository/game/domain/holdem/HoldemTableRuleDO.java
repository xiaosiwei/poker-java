package com.nt.repository.game.domain.holdem;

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
@TableName("nt_game_holdem_table_rule")
public class HoldemTableRuleDO extends BaseDO {
    @ApiModelProperty("房间类型")
    private Integer roomType;
    @ApiModelProperty("桌子类型")
    private Integer tableType;
    @ApiModelProperty("本桌游戏规模")
    private Integer tableScale;
    @ApiModelProperty("小盲金额")
    private BigDecimal smallBlindAmount;
    @ApiModelProperty("大盲金额")
    private BigDecimal bigBlindAmount;
    @ApiModelProperty("最小跟注")
    private BigDecimal minFollowAmount;
    @ApiModelProperty("最小注额")
    private BigDecimal minBetAmount;
    @ApiModelProperty("最大注额")
    private BigDecimal maxBetAmount;
    @ApiModelProperty("前注")
    private BigDecimal ante;
}
