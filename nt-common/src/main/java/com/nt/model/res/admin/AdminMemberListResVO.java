package com.nt.model.res.admin;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@ApiModel(value = "AdminMemberListResVO", description = "用户列表返回实体")
public class AdminMemberListResVO {
    @ApiModelProperty("用户电报ID")
    private Long telegramUserId;
    @ApiModelProperty("用户ID")
    private Long userId;
    @ApiModelProperty("用户昵称")
    private String name;
    @ApiModelProperty("推荐码")
    private String referCode;
    @ApiModelProperty("美元余额")
    private BigDecimal usdtBalance;
    @ApiModelProperty("金币余额")
    private BigDecimal coinBalance;
    @ApiModelProperty("代理商账号")
    private String adminUserName;
    @ApiModelProperty("上级用户电报ID")
    private Long referUserTelegramId;
    @ApiModelProperty("直推人数")
    private Long leaderMemberCount;
    @ApiModelProperty("累计充值")
    private BigDecimal totalChargeAmount;
    @ApiModelProperty("累计提现")
    private BigDecimal totalWithdrawAmount;
    @ApiModelProperty("注册时间")
    private LocalDateTime createTime;
    @ApiModelProperty("状态")
    private Integer status;
    @ApiModelProperty("最后登录时间")
    private LocalDateTime lastLoginTime;
    @ApiModelProperty("erc地址")
    private String ercWalletAddress;
    @ApiModelProperty("erc余额")
    private BigDecimal ercBalance;
    @ApiModelProperty("trc地址")
    private String trcWalletAddress;
    @ApiModelProperty("trc余额")
    private BigDecimal trcBalance;
}
