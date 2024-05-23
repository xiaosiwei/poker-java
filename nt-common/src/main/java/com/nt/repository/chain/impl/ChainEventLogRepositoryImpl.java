package com.nt.repository.chain.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.nt.repository.chain.ChainEventLogRepository;
import com.nt.repository.chain.domain.ChainEventLogDO;
import com.nt.repository.chain.mapper.ChainEventLogMapper;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Repository
@Slf4j
public class ChainEventLogRepositoryImpl extends ServiceImpl<ChainEventLogMapper, ChainEventLogDO> implements ChainEventLogRepository {

    @Override
    public List<String> exist(List<String> transactionHashes, String eventType) {
        LambdaQueryWrapper<ChainEventLogDO> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(ChainEventLogDO::getTransactionHash, transactionHashes);
        wrapper.eq(ChainEventLogDO::getEventType, eventType);
        List<ChainEventLogDO> logDOList = list(wrapper);
        return CollectionUtils.isEmpty(logDOList) ? new ArrayList<>()
                : logDOList.stream().map(ChainEventLogDO::getTransactionHash).collect(Collectors.toList());
    }

    @Override
    public List<ChainEventLogDO> listByStatus(Integer status, Integer limit) {
        LambdaQueryWrapper<ChainEventLogDO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ChainEventLogDO::getStatus, status);
        wrapper.last("LIMIT " + limit);
        return list(wrapper);
    }
}
