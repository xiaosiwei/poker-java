package com.nt.model;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

@Data
@ApiModel(value = "ElitePlanModel", description = "ElitePlan对象")
public class ElitePlanModel {
    @ApiModelProperty("Elite会员价格")
    private BigDecimal eliteMaticPrice;

    @ApiModelProperty("EliteX会员价格")
    private BigDecimal eliteXMaticPrice;

    @ApiModelProperty("ElitePro会员价格")
    private BigDecimal eliteProMaticPrice;
}
