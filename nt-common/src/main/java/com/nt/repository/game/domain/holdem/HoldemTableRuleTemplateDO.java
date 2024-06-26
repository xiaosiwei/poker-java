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
    @ApiModelProperty("最小跟注")
    private BigDecimal minFollowAmount;
    @ApiModelProperty("最小注额")
    private BigDecimal minBetAmount;
    @ApiModelProperty("最大注额")
    private BigDecimal maxBetAmount;
    @ApiModelProperty("前注")
    private BigDecimal ante;
    @ApiModelProperty("桌子人数限制")
    private Integer tablePlayerNumLimit;
    @ApiModelProperty("最小单次带入")
    private BigDecimal minBuyInAmount;
    @ApiModelProperty("最大单次带入")
    private BigDecimal maxBuyInAmount;
    @ApiModelProperty("平台抽水比例")
    private BigDecimal dividendRate;
    /**
     * 需要从 Map<Integer, BigDecimal>反序列化出来
     */
    @ApiModelProperty("最大抽水金额上限")
    private String maxDividendAmount;
}
