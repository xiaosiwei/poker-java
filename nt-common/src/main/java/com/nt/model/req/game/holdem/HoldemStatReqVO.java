package com.nt.model.req.game.holdem;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "HoldemStatReqVO", description = "德州统计请求参数")
public class HoldemStatReqVO {

    @ApiModelProperty("钱包类型")
    private Integer walletType;

}
