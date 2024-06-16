package com.nt.service;

import com.nt.common.enums.ProtocolTypeEnum;
import com.nt.repository.chain.domain.ChainUserWalletDO;

import java.math.BigDecimal;

public interface ChainUserWalletService {

    /**
     * 使用一个钱包
     */
    ChainUserWalletDO getByUserId(Long userId, ProtocolTypeEnum protocolType);

    ChainUserWalletDO getByAddress(String addr, ProtocolTypeEnum protocolType);

    void addAmount(Long id, BigDecimal amount);

    boolean subAmount(Long id, BigDecimal amount);

}
