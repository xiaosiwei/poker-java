package com.nt.model.bo.game.holdem;

import com.nt.model.bo.game.AbstractTableRuleBO;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class HoldemTableRuleBO extends AbstractTableRuleBO {
    @ApiModelProperty("小盲金额")
    private BigDecimal smallBlindAmount;
    @ApiModelProperty("大盲金额")
    private BigDecimal bigBlindAmount;
    @ApiModelProperty("枪口金额")
    private BigDecimal gunAmount;
    @ApiModelProperty("最小加注")
    private BigDecimal minRaiseAmount;
    // TODO: artist需要适配逻辑
    @ApiModelProperty("最大加注")
    private BigDecimal maxRaiseAmount;
    @ApiModelProperty("前注")
    private BigDecimal ante;
}
