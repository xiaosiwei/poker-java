package com.nt.repository.chain.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.nt.repository.chain.ChainGatherWalletRepository;
import com.nt.repository.chain.domain.ChainGatherWalletDO;
import com.nt.repository.chain.mapper.ChainGatherWalletMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
@Slf4j
public class ChainGatherWalletRepositoryImpl extends ServiceImpl<ChainGatherWalletMapper, ChainGatherWalletDO> implements ChainGatherWalletRepository {


    @Override
    public ChainGatherWalletDO getByAdminUserId(Long adminUserId, Integer protocol) {
        LambdaQueryWrapper<ChainGatherWalletDO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ChainGatherWalletDO::getAdminUserId, adminUserId);
        wrapper.eq(ChainGatherWalletDO::getProtocol, protocol);
        wrapper.last("LIMIT 1");
        return getOne(wrapper);
    }

    @Override
    public List<ChainGatherWalletDO> listByAdminUserId(Long adminUserId) {

        LambdaQueryWrapper<ChainGatherWalletDO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ChainGatherWalletDO::getAdminUserId, adminUserId);
        wrapper.orderByDesc(ChainGatherWalletDO::getProtocol);
        return list(wrapper);

    }
}
