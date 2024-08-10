package com.nt.handler;

import com.alibaba.fastjson2.JSON;
import com.nt.common.enums.ChainEventType;
import com.nt.repository.chain.ChainEventLogRepository;
import com.nt.repository.chain.domain.ChainEventLogDO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

//@Component
@Slf4j
public class ChainEventFactory {

    private final Map<ChainEventType, AbstractEventLogHandler<?>> handlerMap = new HashMap<>();

    @Autowired
    private List<AbstractEventLogHandler<?>> handlerList;

    @Autowired
    private ChainEventLogRepository chainEventLogRepository;

    /**
     * 每2秒执行一次，轮询日志
     */
    public void doSync() {
        //先处理数据库内的日志
        this.doDBLog();
        //同步链上日志
        for (AbstractEventLogHandler<?> handler : handlerList) {
            long begin = System.currentTimeMillis();
            try {
                //进行链上数据同步
                handler.syncLogFromChain();
                log.info("[Log sync] completed, class={}, cost={}", handler.getClass().getSimpleName(), System.currentTimeMillis() - begin);
            } catch (Throwable t) {
                log.error("[Log sync] sync log exception, class=" + handler.getClass().getSimpleName(), t);
            }
        }
    }

    private void doDBLog() {
        log.warn("[DB Log sync] start...");
        List<ChainEventLogDO> logDOList = chainEventLogRepository.listByStatus(0, 20);
        if (CollectionUtils.isEmpty(logDOList)) {
            return;
        }
        for (ChainEventLogDO eventLogDO : logDOList) {
            try {
                log.warn("[DB Log sync] begin，log={}", JSON.toJSONString(eventLogDO));
                AbstractEventLogHandler<?> handler = getHandlerMap().get(ChainEventType.valueOf(eventLogDO.getEventType()));
                if (null == handler) {
                    log.warn("[Log sync] not support log type， log={}", JSON.toJSONString(eventLogDO));
                    ChainEventLogDO updated = new ChainEventLogDO();
                    updated.setId(eventLogDO.getId());
                    updated.setStatus(-1);
                    chainEventLogRepository.updateById(updated);
                } else {
                    handler.consumeLog(eventLogDO);
                }
            } catch (Throwable t) {
                log.error("DB [Log sync] exception, id=" + eventLogDO.getId(), t);
            }
        }
        log.info("DB [Log sync] completed...");
    }

    public Map<ChainEventType, AbstractEventLogHandler<?>> getHandlerMap() {
        if (handlerMap.isEmpty()) {
            for (AbstractEventLogHandler<?> handler : handlerList) {
                List<ChainEventType> eventTypes = handler.supportEvent();
                for (ChainEventType eventType : eventTypes) {
                    handlerMap.put(eventType, handler);
                }
            }
        }
        return handlerMap;
    }

}
