package com.nt.model.res.admin;

import com.nt.repository.base.BaseDO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@ApiModel(value = "AdminChainWalletListResVO", description = "用户链上钱包列表")
public class AdminChainUserWalletListResVO extends BaseDO {
    @ApiModelProperty("用户ID")
    private Long userId;
    @ApiModelProperty("用户telegramId")
    private Long userTelegramId;
    @ApiModelProperty("用户昵称")
    private String name;
    @ApiModelProperty("代理名字")
    private String adminUserName;
    @ApiModelProperty("协议")
    private Integer protocol;
    @ApiModelProperty("地址")
    private String addr;
    @ApiModelProperty("当前钱包余额")
    private BigDecimal amount;
    @ApiModelProperty("手续费余额")
    private BigDecimal gasAmount;
    @ApiModelProperty("归集状态：0=未进行，1=归集中")
    private Integer gatherStatus;
}
