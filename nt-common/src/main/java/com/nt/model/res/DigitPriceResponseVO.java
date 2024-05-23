package com.nt.model.res;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;


@Data
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "DigitPriceResponseVO", description = "代币价格信息")
public class DigitPriceResponseVO {

    @ApiModelProperty("用matic衡量D09得到的价值")
    private BigDecimal d09MaticVal;

    @ApiModelProperty("用usdt衡量D09得到的价值")
    private BigDecimal d09UsdtVal;

    @ApiModelProperty("用usdt衡量matic得到的价值")
    private BigDecimal maticUsdtVal;

}
