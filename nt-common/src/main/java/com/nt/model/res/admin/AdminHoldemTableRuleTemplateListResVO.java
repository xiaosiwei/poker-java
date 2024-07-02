package com.nt.model.res.admin;

import com.nt.repository.game.domain.holdem.HoldemTableRuleTemplateDO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@ApiModel(value = "AdminHoldemTableRuleTemplateListResVO", description = "德州规则模板响应实体")
public class AdminHoldemTableRuleTemplateListResVO extends HoldemTableRuleTemplateDO {
    @ApiModelProperty("2-4人抽水上限")
    private BigDecimal maxDividendAmount24;
    @ApiModelProperty("5-8人抽水上限")
    private BigDecimal maxDividendAmount58;
}
