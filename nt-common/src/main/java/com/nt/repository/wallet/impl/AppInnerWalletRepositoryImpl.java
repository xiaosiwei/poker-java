package com.nt.repository.wallet.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.nt.common.enums.InnerWalletStatus;
import com.nt.repository.wallet.AppInnerWalletRepository;
import com.nt.repository.wallet.domain.AppInnerWalletDO;
import com.nt.repository.wallet.mapper.AppInnerWalletMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;

@Repository
@Slf4j
public class AppInnerWalletRepositoryImpl extends ServiceImpl<AppInnerWalletMapper, AppInnerWalletDO> implements AppInnerWalletRepository {

    @Override
    public Long getUnusedCount() {
        LambdaQueryWrapper<AppInnerWalletDO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AppInnerWalletDO::getStatus, InnerWalletStatus.UNUSED.getCode());
        return count(wrapper);
    }

    @Override
    public AppInnerWalletDO createOriginWallet() {
        AppInnerWalletDO walletDO = new AppInnerWalletDO();
        walletDO.setStatus(InnerWalletStatus.UNUSED.getCode());
        save(walletDO);
        return walletDO;
    }

    @Override
    public void changeStatusById(Long id, Integer status) {
        AppInnerWalletDO updateDO = new AppInnerWalletDO();
        updateDO.setId(id);
        updateDO.setStatus(status);
        updateById(updateDO);
    }

    @Override
    public AppInnerWalletDO getUnusedOne() {
        LambdaQueryWrapper<AppInnerWalletDO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AppInnerWalletDO::getStatus, InnerWalletStatus.UNUSED.getCode());
        wrapper.last("limit 1");
        return getOne(wrapper);
    }
}
