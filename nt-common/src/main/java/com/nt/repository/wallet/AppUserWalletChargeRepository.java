package com.nt.repository.wallet;

import com.baomidou.mybatisplus.extension.service.IService;
import com.nt.common.enums.WalletBizTypeEnum;
import com.nt.common.enums.WalletTypeEnum;
import com.nt.repository.wallet.domain.AppUserWalletChargeDO;

import java.math.BigDecimal;
import java.util.List;


public interface AppUserWalletChargeRepository extends IService<AppUserWalletChargeDO> {

    void create(Long adminUserId, Long userId, WalletTypeEnum walletType, WalletBizTypeEnum bizType, String bizId, BigDecimal amount);

    void createBatch(List<AppUserWalletChargeDO> chargeList);

    List<AppUserWalletChargeDO> listByStatus(Integer status);

}
