
package com.nt.model.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;


@Data
@ApiModel(value = "USDTContractDTO", description = "USDT合约信息")
public class USDTContractDTO extends BaseContractDTO {

    @ApiModelProperty("USDT交易GAS_LIMIT")
    private BigDecimal usdtGasLimit;

    @ApiModelProperty("USDT转账方法16进制")
    private String transMethod;

}
