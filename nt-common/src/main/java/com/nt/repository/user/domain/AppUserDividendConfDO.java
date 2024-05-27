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
@TableName("nt_app_user_dividend_conf")
@ApiModel(value = "AppUserDividendConfDO", description = "用户分红配置信息")
public class AppUserDividendConfDO extends BaseDO {

    @ApiModelProperty("用户ID")
    private Long userId;

    @ApiModelProperty("用户类型，冗余用户表中的userType")
    private Integer userType;

    @ApiModelProperty("分红比例，比如：0.05")
    private BigDecimal dividendRate;

}
