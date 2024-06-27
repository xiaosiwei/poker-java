package com.nt.model.res.admin;

import com.nt.model.bo.game.holdem.HoldemTableRuleBO;
import com.nt.repository.game.domain.TableRuleDO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@ApiModel(value = "AdminHoldemTableRuleResVO", description = "桌子规则实体 - 活动")
public class AdminHoldemTableRuleResVO extends TableRuleDO {
    @ApiModelProperty("业务数据")
    private HoldemTableRuleBO bizValueBO;
}
