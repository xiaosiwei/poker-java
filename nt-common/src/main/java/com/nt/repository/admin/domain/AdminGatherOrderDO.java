package com.nt.repository.admin.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import com.nt.repository.base.BaseDO;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@TableName("nt_admin_gather_order")
public class AdminGatherOrderDO extends BaseDO {

    @ApiModelProperty("订单号")
    private Long orderId;

    @ApiModelProperty("协议类型")
    private Integer protocol;

    @ApiModelProperty("钱包类型")
    private Integer walletType;

    @ApiModelProperty("来源用户ID")
    private Long fromUserId;

    @ApiModelProperty("来源钱包地址")
    private String fromAddr;

    @ApiModelProperty("目标地址")
    private String toAddr;

    @ApiModelProperty("金额")
    private BigDecimal amount;

    @ApiModelProperty("手续费交易HASH")
    private String feeTransHash;

    @ApiModelProperty("归集能量交易地址")
    private String energyTransHash;

    @ApiModelProperty("交易HASH")
    private String transHash;

    @ApiModelProperty("状态：0=初始化，10=手续费转入中，20=手续费就绪，30=交易待确认，40=交易成功，-10=手续费转入失败，-30=交易提交异常，-40=交易失败")
    private Integer status;

}
