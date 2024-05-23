package com.nt.model.bo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @Author tutu
 * @Date 2024/2/13
 **/
@Data
public class ChargeUsdtOrderBO {

    @ApiModelProperty("充值钱包地址")
    private String addr;

    @ApiModelProperty("金额")
    private BigDecimal amount;

    @ApiModelProperty("充值协议：1=ERC20, 2=TRC")
    private Integer protocol;

}
