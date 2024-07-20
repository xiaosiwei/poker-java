package com.nt.repository.game.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import com.nt.common.enums.game.TableStatus;
import com.nt.repository.base.BaseDO;
import com.nt.utils.HexUtils;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@TableName("nt_game_table")
public class TableDO extends BaseDO {

    @ApiModelProperty("快速桌-桌子队列KEY")
    private String queueKey;

    @ApiModelProperty("冗余roomType")
    private Integer roomType;
    @ApiModelProperty("钱包类型")
    private Integer walletType;
    @ApiModelProperty("桌号，为了好看")
    private Integer tableNo;
    @ApiModelProperty("当前桌游戏场次")
    private Integer gameRound;
    @ApiModelProperty("是否自定义Table")
    private Integer isSelfDefinition;
    @ApiModelProperty("密码")
    private String password;
    @ApiModelProperty("桌子所有者")
    private Long ownerUserId;
    @ApiModelProperty("游戏规则ID")
    private Long tableRuleId;
//    /**
//     * @see com.nt.model.bo.game.AbstractTableBO
//     */
//    @ApiModelProperty("业务数据")
//    private String bizValue;
    @ApiModelProperty("当前人数")
    private Integer curPlayerNum;
    @ApiModelProperty("桌子人数限制")
    private Integer tablePlayerNumLimit;
    /**
     * @see TableStatus
     */
    @ApiModelProperty("桌子状态")
    private Integer status;

    @ApiModelProperty("桌子类型（极速/松浪/暴击/经典）")
    private Integer tableType;
    /**
     * @see com.nt.common.enums.game.TableScale
     */
    @ApiModelProperty("级别(规模)")
    private Integer tableScale;

    public String toSimpleString() {
        return "TableDO{" +
                ", gameRound=" + gameRound +
                ", tablePlayerNumLimit=" + tablePlayerNumLimit +
                ", status=" + status +
                '}';
    }

    public boolean hasChanged() {
        return !HexUtils.md5Hex(this.toSimpleString()).equals(getDataMd5());
    }
}
