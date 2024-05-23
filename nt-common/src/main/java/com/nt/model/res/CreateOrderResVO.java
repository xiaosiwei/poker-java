package com.nt.model.res;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "CreateOrderResVO", description = "订单信息")
public class CreateOrderResVO {

    @ApiModelProperty("订单号")
    private Long order;

    @ApiModelProperty("充值钱包地址")
    private String chargeAddress;

}
