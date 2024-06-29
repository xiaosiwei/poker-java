package com.nt.model.res.admin;

import com.nt.repository.wallet.domain.ChainChainOrderDO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@ApiModel(value = "AdminMemberChainOrderResVO", description = "会员链上订单信息")
public class AdminMemberChainOrderResVO extends ChainChainOrderDO {
    @ApiModelProperty("代理商名称")
    private String adminUserName;
    @ApiModelProperty("用户电报ID")
    private Long telegramId;
    @ApiModelProperty("用户昵称")
    private String name;
    @ApiModelProperty("累计充值")
    private BigDecimal totalChargeAmount;
    @ApiModelProperty("累计提现")
    private BigDecimal totalWithdrawAmount;
    @ApiModelProperty("美元余额 - 充值列表需要")
    private BigDecimal balanceUSDT;
}
