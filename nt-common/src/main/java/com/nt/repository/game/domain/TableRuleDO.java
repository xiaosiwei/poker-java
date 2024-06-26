package com.nt.repository.game.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import com.nt.common.enums.game.TableScale;
import com.nt.repository.base.BaseDO;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * 运行中的桌面规则
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@TableName("nt_game_table_rule")
public class TableRuleDO extends BaseDO {
    /**
     * 桌子ID
     */
    // TODO: 这个字段可以去掉 @artist
    @ApiModelProperty("桌子ID")
    private Long tableId;
    /**
     * @see com.nt.common.enums.game.RoomType
     */
    @ApiModelProperty("房间类型")
    private Integer roomType;

    @ApiModelProperty("钱包类型")
    private Integer walletType;

    /**
     * @see TableScale
     */
    @ApiModelProperty("游戏规模类型")
    private Integer tableScale;
    @ApiModelProperty("桌子人数限制")
    private Integer tablePlayerNumLimit;
    /**
     * @see com.nt.model.bo.game.AbstractTableRuleBO
     */
    @ApiModelProperty("最小单次带入")
    private BigDecimal minBuyInAmount;

    @ApiModelProperty("最大单次带入")
    private BigDecimal maxBuyInAmount;

    /**
     * @see com.nt.model.bo.game.holdem.HoldemTableRuleBO
     */
    @ApiModelProperty("业务数据")
    private String bizValue;

    @ApiModelProperty("平台抽水比例")
    private BigDecimal dividendRate;

    @ApiModelProperty("最大抽水金额上限")
    private BigDecimal maxDividendAmount;

    @ApiModelProperty("权重：越大排越前面，计算规则可以在后台异步更新")
    private Integer weight;

}
