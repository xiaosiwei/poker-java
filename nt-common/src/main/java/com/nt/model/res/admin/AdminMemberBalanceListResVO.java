package com.nt.model.res.admin;


import com.nt.model.req.admin.AdminBaseRequestVO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@ApiModel(value = "AdminMemberBalanceListResVO", description = "余额列表返回实体")
public class AdminMemberBalanceListResVO  {
    @ApiModelProperty("代理商ID")
    private Long adminUserId;
    @ApiModelProperty("代理商账号 - 供管理员使用")
    private String adminUserName;
    @ApiModelProperty("用户电报ID")
    private Long telegramId;
    @ApiModelProperty("用户昵称")
    private String name;
    @ApiModelProperty("流水类型")
    private Integer bizType;
    @ApiModelProperty("外联单号")
    private String extOrderId;
    @ApiModelProperty("货币类型")
    private Integer walletType;
    @ApiModelProperty("结算货币金额")
    private BigDecimal opAmount;
    @ApiModelProperty("结算前余额")
    private BigDecimal beforeAmount;
    @ApiModelProperty("结算后余额")
    private BigDecimal afterAmount;

    @ApiModelProperty("创建时间")
    private LocalDateTime createTime;
}
