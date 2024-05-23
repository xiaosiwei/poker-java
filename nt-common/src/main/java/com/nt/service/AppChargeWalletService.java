package com.nt.service;

import com.nt.common.enums.ProtocolTypeEnum;
import com.nt.repository.wallet.domain.AppChargeWalletDO;

import java.math.BigDecimal;

public interface AppChargeWalletService {

    /**
     * 使用一个钱包
     */
    AppChargeWalletDO getByUserId(Long userId, ProtocolTypeEnum protocolType);

    AppChargeWalletDO getByAddress(String addr, ProtocolTypeEnum protocolType);

    void addAmount(Long id, BigDecimal amount);

    void subAmount(Long id, BigDecimal amount);

}
