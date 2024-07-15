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
@ApiModel(value = "CurrencyRateResVO", description = "汇率信息")
public class CurrencyRateResVO {

    @ApiModelProperty("USDT换金币")
    private BigDecimal usdt2Coin;

    @ApiModelProperty("金币换USDT")
    private BigDecimal coin2Usdt;

}
