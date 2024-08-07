package com.nt.repository.chain.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.nt.common.enums.ProtocolTypeEnum;
import com.nt.model.query.ChainUserWalletQueryParam;
import com.nt.repository.chain.ChainUserWalletRepository;
import com.nt.repository.chain.domain.ChainUserWalletDO;
import com.nt.repository.chain.mapper.ChainUserWalletMapper;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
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
        wrapper.gt(ChainUserWalletDO::getUserId, 0L);
        wrapper.eq(ChainUserWalletDO::getStatus, 1);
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

    @Override
    public IPage<ChainUserWalletDO> pageByParam(ChainUserWalletQueryParam param, Integer page, Integer pageSize) {
        LambdaQueryWrapper<ChainUserWalletDO> wrapper = buildWrapperByParam(param);
        IPage<ChainUserWalletDO> pageParam = new Page<>(page, pageSize);
        return page(pageParam, wrapper);
    }

    @Override
    public List<String> existAddrs(List<String> recptAddrList) {
        return baseMapper.existAddrs(recptAddrList);
    }

    @Override
    public ChainUserWalletDO getByHexAddress(String hexAddr, Integer protocolType) {
        LambdaQueryWrapper<ChainUserWalletDO> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(ChainUserWalletDO::getHexAddr, hexAddr);
        wrapper.eq(ChainUserWalletDO::getProtocol, protocolType);
        wrapper.gt(ChainUserWalletDO::getUserId, 0L);
        wrapper.eq(ChainUserWalletDO::getStatus, 1);
        return getOne(wrapper);
    }

    @Override
    public ChainUserWalletDO getFreeOne(Integer protocolType) {
        LambdaQueryWrapper<ChainUserWalletDO> wrapper = new LambdaQueryWrapper<>();
        wrapper.lt(ChainUserWalletDO::getUserId, 0);
        wrapper.eq(ChainUserWalletDO::getAdminUserId, -1);
        wrapper.eq(ChainUserWalletDO::getProtocol, protocolType);
        wrapper.eq(ChainUserWalletDO::getStatus, 0);
        wrapper.last("LIMIT 1");
        return getOne(wrapper);
    }

    @Override
    public long countFree(Integer protocolType) {
        LambdaQueryWrapper<ChainUserWalletDO> wrapper = new LambdaQueryWrapper<>();
        wrapper.lt(ChainUserWalletDO::getUserId, 0);
        wrapper.eq(ChainUserWalletDO::getAdminUserId, -1);
        wrapper.eq(ChainUserWalletDO::getProtocol, protocolType);
        wrapper.eq(ChainUserWalletDO::getStatus, 0);
        return count(wrapper);
    }

    private LambdaQueryWrapper<ChainUserWalletDO> buildWrapperByParam(ChainUserWalletQueryParam param) {
        LambdaQueryWrapper<ChainUserWalletDO> result = new LambdaQueryWrapper<>();
        result.gt(ChainUserWalletDO::getUserId, 0L); //大于0
        result.eq(ChainUserWalletDO::getStatus, 1); //已经分配
        result.eq(Objects.nonNull(param.getAdminUserId()), ChainUserWalletDO::getAdminUserId, param.getAdminUserId());
        result.eq(Objects.nonNull(param.getUserId()), ChainUserWalletDO::getUserId, param.getUserId());
        result.eq(Objects.nonNull(param.getProtocol()), ChainUserWalletDO::getProtocol, param.getProtocol());
        result.ge(Objects.nonNull(param.getMinAmount()), ChainUserWalletDO::getAmount, param.getMinAmount());
        result.le(Objects.nonNull(param.getMaxAmount()), ChainUserWalletDO::getAmount, param.getMaxAmount());
        result.ge(Objects.nonNull(param.getStartUpdateTime()), ChainUserWalletDO::getUpdateTime, param.getStartUpdateTime());
        result.le(Objects.nonNull(param.getEndUpdateTime()), ChainUserWalletDO::getUpdateTime, param.getEndUpdateTime());
        result.eq(StringUtils.isNotBlank(param.getAddr()), ChainUserWalletDO::getAddr, param.getAddr());
        result.eq(Objects.nonNull(param.getGatherStatus()), ChainUserWalletDO::getGatherStatus, param.getGatherStatus());
        result.in(CollectionUtils.isNotEmpty(param.getUserIds()), ChainUserWalletDO::getUserId, param.getUserIds());
        return result;
    }
}
