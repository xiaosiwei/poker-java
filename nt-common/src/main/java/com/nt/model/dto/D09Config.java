
package com.nt.model.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;


@Data
@ApiModel(value = "D09Config", description = "D09合约信息")
public class D09Config extends BaseContractDTO {

    @ApiModelProperty("GAS_LIMIT")
    private BigDecimal gasLimit = BigDecimal.valueOf(500000);

    @ApiModelProperty("GAS_PRICE")
    private BigDecimal gasPrice = BigDecimal.valueOf(30000);

    @ApiModelProperty("Elite会员价格")
    private BigDecimal eliteMaticPrice = new BigDecimal("0.1");

    @ApiModelProperty("EliteX会员价格")
    private BigDecimal eliteXMaticPrice = new BigDecimal("0.3");

    @ApiModelProperty("成为Elite会员方法")
    private String eliteMethod = "toElite";

    @ApiModelProperty("成为Elite会员方法")
    private String eliteXMethod = "toEliteX";

}
