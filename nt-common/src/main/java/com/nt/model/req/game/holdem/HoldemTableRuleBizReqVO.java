package com.nt.model.req.game.holdem;

import com.nt.model.bo.game.holdem.HoldemTableRuleBO;
import io.swagger.annotations.ApiModel;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@NoArgsConstructor
@ApiModel(value = "HoldemTableRuleBizReqVO", description = "德州规则请求字段")
public class HoldemTableRuleBizReqVO extends HoldemTableRuleBO {

}
