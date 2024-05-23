package com.nt.model.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@NoArgsConstructor
@ApiModel(value = "ActivityRedeemRequestVO", description = "兑换奖励VO")
public class ActivityRedeemRequestVO {

    @ApiModelProperty(value = "兑奖吗", required = true)
    private String redeemCode;

}
