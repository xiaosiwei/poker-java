package com.nt.repository.chain.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.nt.common.enums.ProtocolTypeEnum;
import com.nt.repository.chain.ChainUserWalletRepository;
import com.nt.repository.chain.domain.ChainUserWalletDO;
import com.nt.repository.chain.mapper.ChainUserWalletMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

@Repository
@Slf4j
public class ChainUserWalletRepositoryImpl extends ServiceImpl<ChainUserWalletMapper, ChainUserWalletDO> implements ChainUserWalletRepository {

    @Override
    public ChainUserWalletDO getByUserIdAndProtocol(Long userId, Integer protocol) {
        LambdaQueryWrapper<ChainUserWalletDO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ChainUserWalletDO::getUserId, userId);
        wrapper.eq(ChainUserWalletDO::getProtocol, protocol);
        wrapper.last("LIMIT 1");
        return getOne(wrapper);
    }

    @Override
    public ChainUserWalletDO getByAddrAndProtocol(String addr, Integer protocol) {
        LambdaQueryWrapper<ChainUserWalletDO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ChainUserWalletDO::getAddr, addr);
        if (Objects.nonNull(protocol)) {
            wrapper.eq(ChainUserWalletDO::getProtocol, protocol);
        }
        wrapper.last("LIMIT 1");
        return getOne(wrapper);
    }

    @Override
    public boolean addAmount(Long id, BigDecimal amount) {
        return baseMapper.addAmount(id, amount) > 0;
    }

    @Override
    public boolean subAmount(Long id, BigDecimal amount) {
        return baseMapper.subAmount(id, amount) > 0;
    }

    @Override
    public Map<Long, ChainUserWalletDO> mapByUserIdsAndProtocol(List<Long> userIds, ProtocolTypeEnum protocolType) {
        LambdaQueryWrapper<ChainUserWalletDO> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(ChainUserWalletDO::getId, userIds);
        wrapper.eq(ChainUserWalletDO::getProtocol, protocolType.getCode());
        List<ChainUserWalletDO> chainUserWalletDOS = list(wrapper);
        return chainUserWalletDOS.stream().collect(Collectors.toMap(ChainUserWalletDO::getUserId, Function.identity()));
    }
}
