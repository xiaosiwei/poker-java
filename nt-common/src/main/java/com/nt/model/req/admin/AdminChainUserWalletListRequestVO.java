package com.nt.model.req.admin;


import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@ApiModel(value = "AdminChainUserWalletListRequestVO", description = "用户链上钱包列表请求实体")
public class AdminChainUserWalletListRequestVO extends AdminBaseRequestVO {
    @ApiModelProperty("协议类型")
    private Integer protocol;

    @ApiModelProperty("最小USDT余额")
    private BigDecimal minAmount;

    @ApiModelProperty("最大USDT余额")
    private BigDecimal maxAmount;

    @ApiModelProperty("最近归集时间 - 开始")
    private LocalDateTime startUpdateTime;

    @ApiModelProperty("最近归集时间 - 结束")
    private LocalDateTime endUpdateTime;

    @ApiModelProperty("钱包地址")
    private String addr;

    @ApiModelProperty("归集状态")
    private Integer gatherStatus;
}
