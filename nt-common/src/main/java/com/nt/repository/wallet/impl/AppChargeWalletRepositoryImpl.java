package com.nt.repository.wallet.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.nt.repository.wallet.AppChargeWalletRepository;
import com.nt.repository.wallet.domain.AppChargeWalletDO;
import com.nt.repository.wallet.mapper.AppChargeWalletMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;

@Repository
@Slf4j
public class AppChargeWalletRepositoryImpl extends ServiceImpl<AppChargeWalletMapper, AppChargeWalletDO> implements AppChargeWalletRepository {

    @Override
    public AppChargeWalletDO getByUserIdAndProtocol(Long userId, Integer protocol) {
        LambdaQueryWrapper<AppChargeWalletDO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AppChargeWalletDO::getUserId, userId);
        wrapper.eq(AppChargeWalletDO::getProtocol, protocol);
        wrapper.last("LIMIT 1");
        return getOne(wrapper);
    }

    @Override
    public AppChargeWalletDO getByAddrAndProtocol(String addr, Integer protocol) {
        LambdaQueryWrapper<AppChargeWalletDO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AppChargeWalletDO::getAddr, addr);
        wrapper.eq(AppChargeWalletDO::getProtocol, protocol);
        wrapper.last("LIMIT 1");
        return getOne(wrapper);
    }

    @Override
    public void addAmount(Long id, BigDecimal amount) {
        baseMapper.addAmount(id, amount);
    }

    @Override
    public void subAmount(Long id, BigDecimal amount) {
        baseMapper.subAmount(id, amount);
    }
}
