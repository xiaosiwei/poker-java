package com.nt.service;

import com.nt.common.enums.GatherStatusEnum;
import com.nt.common.enums.ProtocolTypeEnum;
import com.nt.repository.chain.domain.ChainUserWalletDO;

import java.math.BigDecimal;
import java.util.List;

public interface ChainUserWalletService {

    /**
     * 使用一个钱包
     */
    ChainUserWalletDO getByUserId(Long userId, ProtocolTypeEnum protocolType);

    ChainUserWalletDO bindWallet(Long adminUserId, Long userId, ProtocolTypeEnum protocolType);

    ChainUserWalletDO generateWallet(Long adminUserId, Long userId, ProtocolTypeEnum protocolType, Integer status);

    long countFree(ProtocolTypeEnum protocolType);

    ChainUserWalletDO getByAddress(String addr, ProtocolTypeEnum protocolType);

    ChainUserWalletDO getByHexAddress(String hexAddr, ProtocolTypeEnum protocolType);

    void addAmount(Long id, BigDecimal amount);

    boolean subAmount(Long id, BigDecimal amount);

    boolean updateById(ChainUserWalletDO updated);

    void updateWallet(Long userId, Integer protocol, GatherStatusEnum gatherStatus);

    void updateWallet(Long id, GatherStatusEnum gatherStatus);

    List<String> existAddr(List<String> recptAddrList);


}
