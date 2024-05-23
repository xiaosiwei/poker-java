
package com.nt.repository.wallet.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import com.nt.repository.base.BaseDO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;


@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@TableName("nt_app_user_wallet_charge")
public class AppUserWalletChargeDO extends BaseDO {

    private Integer walletType;

    private Long userId;

    private BigDecimal chargeAmount;

    private Integer bizType;

    private String bizId;

    private Integer status;

}
