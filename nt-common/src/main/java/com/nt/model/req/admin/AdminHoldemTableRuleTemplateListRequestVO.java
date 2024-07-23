package com.nt.model.req.admin;

import com.nt.repository.game.domain.holdem.HoldemTableRuleTemplateDO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@ApiModel(value = "AdminHoldemTableRuleTemplateListRequestVO", description = "德州规则模板列表请求实体")
public class AdminHoldemTableRuleTemplateListRequestVO {
    @ApiModelProperty("模板ID")
    private Long id;
    @ApiModelProperty("桌子类型")
    private Integer tableType;
    @ApiModelProperty("本桌游戏规模")
    private Integer tableScale;
    @ApiModelProperty("钱包类型")
    private Integer walletType;
}
