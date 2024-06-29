package com.nt.repository.game.domain.holdem;

import com.baomidou.mybatisplus.annotation.TableName;
import com.nt.common.enums.game.TableScale;
import com.nt.repository.base.BaseDO;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@TableName("nt_game_holdem_table_rule_template")
public class HoldemTableRuleTemplateDO extends BaseDO {
    @ApiModelProperty("桌子类型")
    private Integer tableType;
    @ApiModelProperty("本桌游戏规模")
    private Integer tableScale;
    @ApiModelProperty("钱包类型")
    private Integer walletType;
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
    @ApiModelProperty("桌子人数限制")
    private Integer tablePlayerNumLimit;
    @ApiModelProperty("最小单次带入")
    private BigDecimal minBuyInAmount;
    @ApiModelProperty("最大单次带入")
    private BigDecimal maxBuyInAmount;
    @ApiModelProperty("代理抽水比例")
    private BigDecimal dividendRate;
    /**
     * 需要从 Map<Integer, BigDecimal>反序列化出来
     */
    @ApiModelProperty("最大抽水金额上限")
    private String maxDividendAmount;
}
