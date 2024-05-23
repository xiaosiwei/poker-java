
package com.nt.model.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;


@Data
@ApiModel(value = "D09WDConfig", description = "D09提现合约信息")
public class D09WDConfig extends BaseContractDTO {

    @ApiModelProperty("GAS_LIMIT")
    private BigDecimal gasLimit = BigDecimal.valueOf(500000);

    @ApiModelProperty("GAS_PRICE")
    private BigDecimal gasPrice = BigDecimal.valueOf(30000);

}
