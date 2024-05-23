package com.nt.model.req;

import com.nt.common.enums.OrderChainType;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@NoArgsConstructor
@ApiModel(value = "CreateOrderReqVO", description = "创建订单")
public class CreateOrderReqVO {

    /**
     * @see OrderChainType
     */
    @ApiModelProperty("购买类型：1=USDT购买SP，2=DIGIT购买SP")
    private Integer orderType;

    @ApiModelProperty("购买数量")
    private Integer num;

}
