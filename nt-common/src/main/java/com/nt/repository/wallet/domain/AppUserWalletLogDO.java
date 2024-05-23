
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
@TableName("cds_app_user_wallet_log")
public class AppUserWalletLogDO extends BaseDO {

    private Integer walletType;

    private Long walletId;

    private Long userId;

    private BigDecimal opAmount;

    private BigDecimal beforeAmount;

    private BigDecimal afterAmount;

    private Integer opType;

    private Integer bizType;

    private String bizId;

    private String remark;

}
