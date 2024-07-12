package com.nt.repository.wallet.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.nt.common.enums.ChargeStatusEnum;
import com.nt.common.enums.WalletBizTypeEnum;
import com.nt.common.enums.WalletTypeEnum;
import com.nt.repository.wallet.AppUserWalletChargeRepository;
import com.nt.repository.wallet.domain.AppUserWalletChargeDO;
import com.nt.repository.wallet.mapper.AppUserWalletChargeMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;



@Repository
@Slf4j
public class AppUserWalletChargeRepositoryImpl extends ServiceImpl<AppUserWalletChargeMapper, AppUserWalletChargeDO> implements AppUserWalletChargeRepository {


    @Override
    public void create(Long adminUserId, Long userId, WalletTypeEnum walletType, WalletBizTypeEnum bizType, String bizId, BigDecimal amount) {
        if (null != this.getByBizTypeAndBizId(bizType.code(), bizId, walletType.code())) {
            log.warn("create char log fail，this biz id is already exist，bizType={}, bizId={}, walletType={}", bizType.code(), bizId, walletType.code());
            return;
        }
        AppUserWalletChargeDO chargeDO = AppUserWalletChargeDO.builder()
                .chargeAmount(amount)
                .walletType(walletType.code())
                .status(ChargeStatusEnum.INIT.code())
                .userId(userId)
                .bizType(bizType.getCode())
                .bizId(bizId)
                .build();
        chargeDO.setAdminUserId(adminUserId);
        chargeDO.setCreateTime(LocalDateTime.now());
        chargeDO.setUpdateTime(LocalDateTime.now());
        this.save(chargeDO);
    }

    @Override
    public void createBatch(List<AppUserWalletChargeDO> chargeList) {
        chargeList.forEach(charge -> {
            charge.setCreateTime(LocalDateTime.now());
            charge.setUpdateTime(LocalDateTime.now());
            charge.setStatus(ChargeStatusEnum.INIT.code());
        });
        this.saveBatch(chargeList);
    }

    @Override
    public List<AppUserWalletChargeDO> listByStatus(Integer status) {
        LambdaQueryWrapper<AppUserWalletChargeDO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AppUserWalletChargeDO::getStatus, status);
        wrapper.orderByAsc(AppUserWalletChargeDO::getCreateTime);
        wrapper.last("LIMIT 100");
        return list(wrapper);
    }

    private AppUserWalletChargeDO getByBizTypeAndBizId(Integer bizType, String bizId, Integer walletType) {
        LambdaQueryWrapper<AppUserWalletChargeDO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AppUserWalletChargeDO::getBizType, bizType);
        wrapper.eq(AppUserWalletChargeDO::getBizId, bizId);
        wrapper.eq(AppUserWalletChargeDO::getWalletType, walletType);
        wrapper.last("LIMIT 1");
        return this.getOne(wrapper);
    }
}
