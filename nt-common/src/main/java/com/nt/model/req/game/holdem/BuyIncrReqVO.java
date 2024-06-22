package com.nt.model.req.game.holdem;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "BuyIncrReqVO", description = "购买保险请求参数")
public class BuyIncrReqVO {

    @ApiModelProperty("购买类型：3=购买，4=放弃")
    private Integer incrStatus;

    @ApiModelProperty("游戏ID")
    private Long gameId;

    @ApiModelProperty("金额，可选，若传入则必须大于0")
    private BigDecimal amount;
}
