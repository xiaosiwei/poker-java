package com.nt.service;

import com.nt.repository.wallet.domain.AppUserWalletChargeDO;


public interface WalletChargeService {

    void doCharge(AppUserWalletChargeDO chargeDO);

}
