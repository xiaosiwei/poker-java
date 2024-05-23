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
@ApiModel(value = "ChargeUsdtOrderResVO", description = "充值记录")
public class ChargeUsdtOrderResVO {

    @ApiModelProperty("ID")
    private Long id;

    @ApiModelProperty("订单号")
    private Long orderNo;

    @ApiModelProperty("发起地址")
    private String fromAddr;

    @ApiModelProperty("交易hash")
    private String transHash;

    @ApiModelProperty("目标地址")
    private String toAddr;

    @ApiModelProperty("订单类型")
    private Integer orderType;

    @ApiModelProperty("金额")
    private BigDecimal amount;

    @ApiModelProperty("充值协议：1=ERC20, 2=TRC")
    private Integer protocol;

    @ApiModelProperty("状态：-10=异常，10=待提交，20=待确认，21=待支付，30=成功，40=失败")
    private Integer status;

    @ApiModelProperty("创建时间")
    private LocalDateTime createTime;

}
