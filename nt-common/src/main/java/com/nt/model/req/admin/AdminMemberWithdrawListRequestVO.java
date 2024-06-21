package com.nt.model.req.admin;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@ApiModel(value = "AdminMemberWithdrawListRequestVO", description = "用户提现列表请求实体")
public class AdminMemberWithdrawListRequestVO extends AdminBaseRequestVO {
    @ApiModelProperty("提现单号")
    private String orderNo;
    @ApiModelProperty("用户电报ID")
    private Long telegramId;
    @ApiModelProperty("用户昵称")
    private String name;
    @ApiModelProperty("协议类型")
    private Integer protocol;
    @ApiModelProperty("创建时间 - 开始")
    private LocalDateTime startCreateTime;
    @ApiModelProperty("创建时间 - 结束")
    private LocalDateTime endCreateTime;
    @ApiModelProperty("提现状态")
    private Integer status;
    @ApiModelProperty("变更时间 - 开始")
    private LocalDateTime startUpdateTime;
    @ApiModelProperty("变更时间 - 结束")
    private LocalDateTime endUpdateTime;
    @ApiModelProperty("审核人账号")
    private String verifyUserName;
    @ApiModelProperty("提现地址")
    private String toAddr;
}
