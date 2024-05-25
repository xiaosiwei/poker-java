package com.nt.model.req.holdem;

import com.nt.model.bo.game.holdem.HoldemTableRuleBizBO;
import io.swagger.annotations.ApiModel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@NoArgsConstructor
@ApiModel(value = "HoldemTableRuleBizReqVO", description = "德州规则请求字段")
public class HoldemTableRuleBizReqVO extends HoldemTableRuleBizBO {

}
