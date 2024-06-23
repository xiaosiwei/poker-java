package com.nt.repository.admin.domain;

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
@TableName("nt_admin_withdraw_config")
@ApiModel(value = "AdminChargeConfigDO", description = "充值配置信息")
public class AdminChargeConfigDO extends BaseDO {
    @ApiModelProperty("是否开启TRC20")
    private Integer trcEnable;
    @ApiModelProperty("是否开启ERC20")
    private Integer ercEnable;
    @ApiModelProperty("最小限额")
    private BigDecimal minAmountLimit;
    @ApiModelProperty("最大限额")
    private BigDecimal maxAmountLimit;
    @ApiModelProperty("充值说明 (富文本，只需要支持颜色、加粗、字体即可)")
    private String mark;
    @ApiModelProperty("修改者名字")
    private String verifyUserName;

}
