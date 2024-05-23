package com.nt.repository.wallet;

import com.baomidou.mybatisplus.extension.service.IService;
import com.nt.repository.wallet.domain.AppChargeWalletDO;

import java.math.BigDecimal;

public interface AppChargeWalletRepository extends IService<AppChargeWalletDO> {

    AppChargeWalletDO getByUserIdAndProtocol(Long userId, Integer code);

    AppChargeWalletDO getByAddrAndProtocol(String addr, Integer protocol);

    void addAmount(Long id, BigDecimal amount);

    void subAmount(Long id, BigDecimal amount);

}
