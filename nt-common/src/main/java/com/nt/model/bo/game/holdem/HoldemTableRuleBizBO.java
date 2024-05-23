package com.nt.model.bo.game.holdem;

import com.nt.model.bo.game.AbstractTableRuleBO;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class HoldemTableRuleBizBO extends AbstractTableRuleBO {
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
