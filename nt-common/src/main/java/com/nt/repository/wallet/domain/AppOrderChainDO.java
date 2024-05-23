package com.nt.repository.wallet.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import com.nt.repository.base.BaseDO;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@TableName("cds_app_order_chain")
public class AppOrderChainDO extends BaseDO {

    @ApiModelProperty("订单号")
    private Long orderNo;

    @ApiModelProperty("队列ID：单个队列下串行")
    private Long queueId;

    @ApiModelProperty("发起地址")
    private String fromAddr;

    @ApiModelProperty("交易hash")
    private String transHash;

    @ApiModelProperty("目标地址")
    private String toAddr;

    @ApiModelProperty("用户ID")
    private Long userId;

    @ApiModelProperty("订单类型：1=购买SP, ")
    private Integer orderType;

    @ApiModelProperty("业务属性：自定义JSON")
    private String bizParam;

    @ApiModelProperty("备注说明")
    private String remark;

    @ApiModelProperty("状态：0=待提交，2=超时未支付，3=取消")
    private Integer status;

}
