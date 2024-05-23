package com.nt.model.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@ApiModel(value = "USDT2EnergyRequestVO", description = "USDT兑换能量VO")
public class USDT2EnergyRequestVO {

    @ApiModelProperty(value = "兑换能量数", required = true)
    private BigDecimal energyAmount;
}
