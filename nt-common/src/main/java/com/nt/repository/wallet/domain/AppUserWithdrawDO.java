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
@TableName("cds_app_user_withdraw")
public class AppUserWithdrawDO extends BaseDO {

    private Long userId;

    private String transactionHash;

    private Integer walletType;

    private String fromAddr;

    private String acceptAddr;

    private BigDecimal amount;

    /**
     * 发起交易时间
     */
    private Long withdrawTimestamp;
    /**
     * 提现状态：0=进行中，1=成功，2=失败
     */
    private Integer status;
}
