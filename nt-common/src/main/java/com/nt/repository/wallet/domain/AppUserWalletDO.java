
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
@TableName("cds_app_user_wallet")
public class AppUserWalletDO extends BaseDO {

    private Long userId;

    private Integer walletType;

    private BigDecimal totalAmount;

    private BigDecimal balance;

    private BigDecimal frozen;

    private BigDecimal used;

}
