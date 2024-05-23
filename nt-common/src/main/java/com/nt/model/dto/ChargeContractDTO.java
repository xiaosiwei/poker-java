package com.nt.model.dto;

import com.nt.common.constants.AppConstant;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;


@Data
@ApiModel(value = "ChargeContractDTO", description = "充值合约信息")
public class ChargeContractDTO extends BaseContractDTO {

    @ApiModelProperty("充值VIP需要的USDT金额")
    private BigDecimal vipUSDTAmount;

    @ApiModelProperty("是否需要授权")
    private Boolean needApprove;

    @ApiModelProperty("授权金额")
    private BigDecimal approveAmount;

    @ApiModelProperty("GAS消耗上限")
    private BigDecimal gasLimit;

    public BigDecimal getApproveAmount() {
        return approveAmount == null ? AppConstant.USDT_APPROVE_AMOUNT : approveAmount;
    }
}
