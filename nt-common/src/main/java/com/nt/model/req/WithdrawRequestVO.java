package com.nt.model.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@ApiModel(value = "WithdrawRequestVO", description = "提现参数")
public class WithdrawRequestVO {

    @ApiModelProperty("钱包类型：1=USDT,2=金币,3=钻石, 暂时只支持:USDT")
    private Integer walletType;

    @ApiModelProperty("提现金额")
    private BigDecimal amount;

    @ApiModelProperty("提现协议：1=ERC20, 2=TRC")
    private Integer protocol;

    @ApiModelProperty("接收地址")
    private String recptAddr;

    @ApiModelProperty("支付密码")
    private String payPwd;
}
