package com.nt.model.res.Holdem;

import com.nt.repository.game.domain.TableRuleDO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

@Data
@ApiModel(value = "HoldemTableRuleResVO", description = "规则详情实体")
public class HoldemTableRuleResVO extends TableRuleDO {
    @ApiModelProperty("小盲金额")
    private BigDecimal smallBlindAmount;
    @ApiModelProperty("大盲金额")
    private BigDecimal bigBlindAmount;
    @ApiModelProperty("最小加注")
    private BigDecimal minRaiseAmount;
    @ApiModelProperty("最大加注")
    private BigDecimal maxRaiseAmount;
    @ApiModelProperty("前注")
    private BigDecimal ante;
    @ApiModelProperty("枪口必下金额")
    private BigDecimal gunAmount;
}
