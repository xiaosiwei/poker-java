package com.nt.model.res.admin;

import com.nt.repository.game.domain.holdem.HoldemTableRuleTemplateDO;
import io.swagger.annotations.ApiModel;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@ApiModel(value = "AdminHoldemTableRuleResVO", description = "德州规则响应实体")
public class AdminHoldemTableRuleTemplateResVO extends HoldemTableRuleTemplateDO {

}
