package com.nt.service.impl;

import com.nt.common.enums.ChargeStatusEnum;
import com.nt.common.enums.WalletBizTypeEnum;
import com.nt.common.enums.WalletTypeEnum;
import com.nt.repository.wallet.AppUserWalletChargeRepository;
import com.nt.repository.wallet.domain.AppUserWalletChargeDO;
import com.nt.service.AppUserWalletService;
import com.nt.service.WalletChargeService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;


@Service
@Slf4j
public class WalletChargeServiceImpl implements WalletChargeService {
    @Autowired
    private AppUserWalletChargeRepository appUserWalletChargeRepository;

    @Autowired
    private AppUserWalletService appUserWalletService;

    @Override
    @Transactional(rollbackFor = Throwable.class)
    public void doCharge(AppUserWalletChargeDO chargeDO) {
        log.info("[wallet char] prepare to char，char.id={}", chargeDO.getId());
        if (appUserWalletService.op(chargeDO.getUserId(), WalletTypeEnum.byCode(chargeDO.getWalletType()), WalletBizTypeEnum.byCode(chargeDO.getBizType()),
                chargeDO.getBizId(), chargeDO.getChargeAmount())) {
            AppUserWalletChargeDO update = new AppUserWalletChargeDO();
            update.setId(chargeDO.getId());
            update.setStatus(ChargeStatusEnum.SUCCESS.code());
            update.setUpdateTime(LocalDateTime.now());
            appUserWalletChargeRepository.updateById(update);
            log.info("[wallet char] char success，char.id={}", chargeDO.getId());
        } else {
            AppUserWalletChargeDO update = new AppUserWalletChargeDO();
            update.setId(chargeDO.getId());
            update.setStatus(ChargeStatusEnum.FAIL.code());
            update.setUpdateTime(LocalDateTime.now());
            appUserWalletChargeRepository.updateById(update);
            log.info("[wallet char] char fail，char.id={}", chargeDO.getId());
        }
    }

}
