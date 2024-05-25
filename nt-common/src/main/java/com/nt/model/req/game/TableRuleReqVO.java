package com.nt.model.req.game;

import com.nt.common.enums.game.TableScale;
import com.nt.model.req.game.holdem.HoldemTableRuleBizReqVO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ApiModel(value = "TableRuleVO", description = "创建密码房规则实体")
public class TableRuleReqVO {
    /**
     * 桌子ID
     */
    private Integer tableId;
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
    @ApiModelProperty("最小单次带入")
    private BigDecimal minBuyInAmount;
    @ApiModelProperty("最大单次带入")
    private BigDecimal maxBuyInAmount;
    @ApiModelProperty("德州具体规则字段")
    private HoldemTableRuleBizReqVO holdemTableRule;
}
