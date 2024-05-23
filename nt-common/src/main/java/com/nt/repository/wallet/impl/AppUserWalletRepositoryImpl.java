package com.nt.repository.wallet.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.nt.common.enums.WalletTypeEnum;
import com.nt.repository.wallet.AppUserWalletRepository;
import com.nt.repository.wallet.domain.AppUserWalletDO;
import com.nt.repository.wallet.mapper.AppUserWalletMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;


@Repository
@Slf4j
public class AppUserWalletRepositoryImpl extends ServiceImpl<AppUserWalletMapper, AppUserWalletDO> implements AppUserWalletRepository {

    public boolean add(Long id, BigDecimal amount) {
        return baseMapper.add(id, amount) > 0;
    }

    public boolean sub(Long id, BigDecimal amount) {
        return baseMapper.sub(id, amount) > 0;
    }

    public AppUserWalletDO getByUserId(Long userId, WalletTypeEnum walletType) {
        LambdaQueryWrapper<AppUserWalletDO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AppUserWalletDO::getUserId, userId);
        wrapper.eq(AppUserWalletDO::getWalletType, walletType.getCode());
        wrapper.last("LIMIT 1");
        return this.getOne(wrapper);
    }

    public AppUserWalletDO create(Long userId, WalletTypeEnum walletType) {
        AppUserWalletDO wallet = new AppUserWalletDO();

        wallet.setUserId(userId);
        wallet.setWalletType(walletType.code());
        wallet.setTotalAmount(BigDecimal.ZERO);
        wallet.setUsed(BigDecimal.ZERO);
        wallet.setBalance(BigDecimal.ZERO);
        wallet.setFrozen(BigDecimal.ZERO);
        wallet.setCreateTime(LocalDateTime.now());
        wallet.setUpdateTime(LocalDateTime.now());
        this.save(wallet);
        return wallet;
    }

    @Override
    public List<AppUserWalletDO> listByUserIds(List<Long> userIds, Integer walletType) {
        LambdaQueryWrapper<AppUserWalletDO> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(AppUserWalletDO::getUserId, userIds);
        wrapper.eq(AppUserWalletDO::getWalletType, walletType);
        return list(wrapper);
    }
}
