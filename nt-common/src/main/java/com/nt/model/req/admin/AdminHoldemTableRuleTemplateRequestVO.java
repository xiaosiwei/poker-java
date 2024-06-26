package com.nt.model.req.admin;

import com.nt.repository.game.domain.holdem.HoldemTableRuleTemplateDO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@ApiModel(value = "AdminHoldemTableRuleResVO", description = "德州规则请求实体")
public class AdminHoldemTableRuleTemplateRequestVO extends HoldemTableRuleTemplateDO {
    @ApiModelProperty("2-4人抽水上限")
    private BigDecimal maxDividendAmount24;
    @ApiModelProperty("5-8人抽水上限")
    private BigDecimal maxDividendAmount58;
}
