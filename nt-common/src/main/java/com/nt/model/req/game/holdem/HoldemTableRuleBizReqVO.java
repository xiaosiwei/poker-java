package com.nt.model.req.game.holdem;

import com.nt.model.bo.game.holdem.HoldemTableRuleBizBO;
import io.swagger.annotations.ApiModel;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@NoArgsConstructor
@ApiModel(value = "HoldemTableRuleBizReqVO", description = "德州规则请求字段")
public class HoldemTableRuleBizReqVO extends HoldemTableRuleBizBO {

}
