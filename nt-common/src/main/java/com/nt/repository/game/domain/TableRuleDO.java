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
     * @see com.nt.common.enums.game.RoomType
     */
    @ApiModelProperty("房间类型")
    private Integer roomType;
    /**
     * @see TableScale
     */
    @ApiModelProperty("游戏规模类型")
    private Integer gameScale;
    @ApiModelProperty("桌子人数限制")
    private Integer tablePlayerNumLimit;
    /**
     * @see com.nt.model.bo.game.AbstractTableRuleBO
     */
    @ApiModelProperty("业务数据")
    private BigDecimal bizValue;
    @ApiModelProperty("最小单次带入")
    private BigDecimal minBuyInAmount;
    @ApiModelProperty("最大单次带入")
    private BigDecimal maxBuyInAmount;
}
