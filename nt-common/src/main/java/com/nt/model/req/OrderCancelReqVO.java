package com.nt.model.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@NoArgsConstructor
@ApiModel(value = "OrderCancelReqVO", description = "取消订单")
public class OrderCancelReqVO {

    @ApiModelProperty("订单号")
    private Long order;
}
