package com.nt.handler;

import com.alibaba.fastjson2.JSON;
import com.nt.common.enums.ChainEventType;
import com.nt.model.bo.BaseEventLogBO;
import com.nt.repository.chain.ChainEventLogRepository;
import com.nt.repository.chain.domain.ChainEventLogDO;
import com.nt.service.ChainUserWalletService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.transaction.support.TransactionTemplate;

import javax.annotation.Resource;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;


@Slf4j
public abstract class AbstractEventLogHandler<T extends BaseEventLogBO> {


    @Resource
    private ChainEventLogRepository chainEventLogRepository;

    @Resource
    private TransactionTemplate transactionTemplate;

    @Resource
    protected ChainUserWalletService chainUserWalletService;

    protected abstract boolean consume(ChainEventLogDO values);

    protected List<T> filter(List<T> dataList) {
        return dataList;
    }

    public void consumeLog(ChainEventLogDO values) {
        transactionTemplate.executeWithoutResult(transactionStatus -> {
            ChainEventLogDO update = new ChainEventLogDO();
            update.setId(values.getId());
            update.setUpdateTime(LocalDateTime.now());
            update.setStatus(consume(values) ? 1 : 2);
            chainEventLogRepository.updateById(update);
            log.info("[Log hand]completed， logId={}, status={}", update.getId(), update.getStatus());
        });
    }

    public abstract List<ChainEventType> supportEvent();

    protected abstract List<T> getLogList() throws IOException;

    public void syncLogFromChain() throws IOException {
        List<T> logList = getLogList();
        if (CollectionUtils.isNotEmpty(logList)) {
            List<T> resList = removeExist(logList);
            resList = filter(resList);
            this.consumeInner(resList);
        }
    }

    private void consumeInner(List<T> valuesList) {
//        log.info("Event Log -> need to handle log list:{}", JSON.toJSONString(valuesList));
        if (CollectionUtils.isEmpty(valuesList)) {
            return;
        }
        transactionTemplate.executeWithoutResult(transactionStatus -> {
            List<ChainEventLogDO> logList = new ArrayList<>();
            for (T value : valuesList) {
                String hash = value.getTransactionHash();
                String eventType = value.getEventType().name();
                //减少存储数据长度
                value.setEventType(null);
                value.setTransactionHash(null);
                ChainEventLogDO eventLogDO = ChainEventLogDO.builder()
                        .transactionHash(hash)
                        .eventType(eventType)
                        .content(JSON.toJSONString(value))
                        .protocol(value.getProtocolType().code())
                        .status(0)
                        .build();
                logList.add(eventLogDO);
            }
            chainEventLogRepository.saveBatch(logList);
        });
    }

    private List<T> removeExist(List<T> valList) {
        Map<ChainEventType, List<T>> eventLogMap = valList.stream().collect(Collectors.groupingBy(BaseEventLogBO::getEventType));
        List<T> resList = new ArrayList<>();
        eventLogMap.forEach((eventType, desValList) -> {
            List<String> existList = chainEventLogRepository.exist(desValList.stream().map(BaseEventLogBO::getTransactionHash).collect(Collectors.toList()), eventType.name());
            List<T> subList = desValList.stream().filter(x -> !existList.contains(x.getTransactionHash())).collect(Collectors.toList());
            if (CollectionUtils.isNotEmpty(subList)) {
                resList.addAll(subList);
            }
        });
        return resList;
    }

}
