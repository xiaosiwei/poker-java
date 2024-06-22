package com.nt.repository.admin.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import com.nt.repository.base.BaseDO;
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
public class AdminWithdrawConfigDO extends BaseDO {
    @ApiModelProperty("是否开启TRC20")
    private Integer trcEnable;
    @ApiModelProperty("trc20地址")
    private String trcAddr;
    @ApiModelProperty("trc20地址私钥")
    private String trcPrivateKey;
    @ApiModelProperty("是否开启ERC20")
    private Integer ercEnable;
    @ApiModelProperty("erc20地址")
    private String ercAddr;
    @ApiModelProperty("erc20地址私钥")
    private String ercPrivateKey;
    @ApiModelProperty("提现最小限额")
    private BigDecimal minAmountLimit;
    @ApiModelProperty("提现最大限额")
    private BigDecimal maxAmountLimit;
    @ApiModelProperty("单日最大次数")
    private Integer dayTimesLimit;
    @ApiModelProperty("免审金额")
    private BigDecimal noAuditAmount;
    @ApiModelProperty("手续费类型变换阈值 (阈值以下走固定，阈值以上走百分比)")
    private BigDecimal feeTypeChangeThreshold;
    @ApiModelProperty("固定手续费")
    private BigDecimal feeFix;
    @ApiModelProperty("手续费百分比")
    private BigDecimal feeRelative;
    @ApiModelProperty("提现说明 (富文本，只需要支持颜色、加粗、字体即可)")
    private String mark;
    @ApiModelProperty("修改者名字")
    private String verifyUserName;

}
