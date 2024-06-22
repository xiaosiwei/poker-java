package com.nt.model.res.Holdem;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "BuyIncrResVO", description = "购买保险响应参数")
public class BuyIncrResVO {

    @ApiModelProperty("保险状态：-1=异常，3=购买完成，4=放弃保险")
    private Integer incrStatus;

}
