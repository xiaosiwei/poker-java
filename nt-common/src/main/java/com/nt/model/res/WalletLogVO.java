package com.nt.model.res;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;


@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@ApiModel(value = "UserWalletVO", description = "用户钱包信息")
public class WalletLogVO {

    @ApiModelProperty("钱包类型")
    private Integer walletType;

    @ApiModelProperty("钱包类型描述，比如：BNB、USDT等")
    private String walletTypeDesc;

    @ApiModelProperty("钱包ID")
    private Long walletId;

    @ApiModelProperty("用户ID")
    private Long userId;

    @ApiModelProperty("操作金额")
    private BigDecimal opAmount;

    @ApiModelProperty("操作前金额")
    private BigDecimal beforeAmount;

    @ApiModelProperty("操作后金额")
    private BigDecimal afterAmount;

    @ApiModelProperty("业务类型")
    private Integer bizType;

    @ApiModelProperty("业务类型描述，比如：Deposit, Withdraw等")
    private String bizTypeDesc;

    @ApiModelProperty("业务ID，比如：hash")
    private String bizId;

    @ApiModelProperty("备注说明")
    private String remark;

    @ApiModelProperty("交易时间")
    private LocalDateTime createTime;
}
