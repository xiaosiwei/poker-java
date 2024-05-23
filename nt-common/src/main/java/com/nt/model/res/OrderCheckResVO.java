package com.nt.model.res;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "OrderCheckResVO", description = "订单状态信息")
public class OrderCheckResVO {

    @ApiModelProperty("订单号")
    private Long orderNo;

    @ApiModelProperty("订单状态：-1=交易异常，0=待提交交易，1=待确认，2=成功，3=失败")
    private Integer status;

}
