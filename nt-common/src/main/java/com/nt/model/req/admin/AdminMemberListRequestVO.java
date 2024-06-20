package com.nt.model.req.admin;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@ApiModel(value = "AdminMemberListRequestVO", description = "用户列表请求实体")
public class AdminMemberListRequestVO {
    @ApiModelProperty("代理ID - 供管理员使用")
    private Long adminUserId;
    @ApiModelProperty("代理商账号")
    private String adminUserName;
    @ApiModelProperty("用户电报ID")
    private Long telegramId;
    @ApiModelProperty("用户昵称")
    private String name;
    @ApiModelProperty("推荐码")
    private String referCode;
    @ApiModelProperty("上级用户电报ID")
    private Long referUserTelegramId;
    @ApiModelProperty("状态")
    private Integer status;
    @ApiModelProperty("创建时间 - 开始")
    private LocalDateTime startCreateTime;
    @ApiModelProperty("创建时间 - 结束")
    private LocalDateTime endCreateTime;
    @ApiModelProperty("最后登录时间 - 开始")
    private LocalDateTime startLastLoginTime;
    @ApiModelProperty("最后登录时间 - 结束")
    private LocalDateTime endLastLoginTime;
    @ApiModelProperty("充值地址(钱包地址)")
    private String chainWalletAddress;
}
