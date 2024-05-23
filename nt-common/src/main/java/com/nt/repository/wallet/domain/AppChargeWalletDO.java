package com.nt.repository.wallet.domain;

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
@TableName("nt_app_charge_wallet")
@ApiModel(value = "AppChargeWalletDO", description = "充值钱包信息")
public class AppChargeWalletDO extends BaseDO {

    @ApiModelProperty("用户ID")
    private Long userId;

    @ApiModelProperty("协议")
    private Integer protocol;

    @ApiModelProperty("地址")
    private String addr;

    @ApiModelProperty("私钥")
    private String privateKey;

    @ApiModelProperty("钱包密码")
    private String password;

    @ApiModelProperty("钱包目录")
    private String walletDir;

    @ApiModelProperty("当前钱包余额")
    private BigDecimal amount;

}
