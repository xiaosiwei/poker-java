package com.nt.model.query;

import com.nt.repository.game.domain.holdem.HoldemTableRuleTemplateDO;
import io.swagger.annotations.ApiModel;
import lombok.Data;

@Data
@ApiModel(value = "HoldemTableRuleTemplateQueryParam", description = "数据库请求参数")
public class HoldemTableRuleTemplateQueryParam extends HoldemTableRuleTemplateDO {

}
