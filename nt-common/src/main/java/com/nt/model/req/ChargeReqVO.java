package com.nt.model.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * @Author tutu
 * @Date 2024/5/20
 **/
@Data
@NoArgsConstructor
@ApiModel(value = "ChargeReqVO", description = "修改系统语言信息")
public class ChargeReqVO {

    @ApiModelProperty("充值协议：1=ERC20, 2=TRC")
    private Integer protocol;

    @ApiModelProperty("充值金额")
    private BigDecimal amount;

}
