package com.nt.repository.user.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import com.nt.repository.base.BaseDO;
import io.swagger.annotations.ApiModel;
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
@TableName("nt_app_user_dividend_log")
@ApiModel(value = "AppUserDividendLogDO", description = "用户分红日志")
public class AppUserDividendLogDO extends BaseDO {

    @ApiModelProperty("分成业务类型")
    private Integer bizType;

    @ApiModelProperty("分成来源业务ID")
    private String bizId;

    @ApiModelProperty("钱包类型")
    private Integer walletType;

    @ApiModelProperty("用户ID")
    private Long fromUserId;

    @ApiModelProperty("用户ID")
    private Long toUserId;

    @ApiModelProperty("用户类型")
    private Integer userType;

    @ApiModelProperty("抽水金额")
    private BigDecimal amount;

    @ApiModelProperty("分红比例，比如：0.05")
    private BigDecimal dividendRate;

    @ApiModelProperty("状态：0=待处理，1=已完成")
    private Integer status;

}
