package com.nt.job;

import com.alibaba.fastjson2.JSON;
import com.nt.common.enums.ChainEventType;
import com.nt.handler.AbstractEventLogHandler;
import com.nt.repository.chain.ChainEventLogRepository;
import com.nt.repository.chain.domain.ChainEventLogDO;
import com.nt.utils.StringBizUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.logging.log4j.ThreadContext;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;


//@Component
@Slf4j
//@ConditionalOnProperty(name = "cds.schedule.enable", havingValue = "true")
public class ChainEventLogJob implements InitializingBean {

    private final Map<ChainEventType, AbstractEventLogHandler<?>> handlerMap = new HashMap<>();

    @Autowired
    private List<AbstractEventLogHandler<?>> handlerList;

    @Autowired
    private ChainEventLogRepository chainEventLogRepository;

    private final AtomicBoolean running = new AtomicBoolean(false);

    /**
     * 每2秒执行一次，轮询日志
     */
    @Scheduled(fixedDelay = 2, initialDelay = 5, timeUnit = TimeUnit.SECONDS)
    @Async("cdsJobPool")
    public void doChainLog() {
        ThreadContext.put("logId", StringBizUtils.simpleUUID());
        if (!running.compareAndSet(false, true)) {
            log.warn("[Log sync]pre task is processing, skip this task");
            return;
        }
        log.info("nt job log start -> class={}", this.getClass().getSimpleName());
        try {
            //先处理数据库内的日志
            this.doDBLog();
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
        } finally {
            running.set(false);
            log.info("nt job log end -> class={}", this.getClass().getSimpleName());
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
                AbstractEventLogHandler<?> handler = handlerMap.get(ChainEventType.valueOf(eventLogDO.getEventType()));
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

    @Override
    public void afterPropertiesSet() throws Exception {
        for (AbstractEventLogHandler handler : handlerList) {
            List<ChainEventType> eventTypes = handler.supportEvent();
            for (ChainEventType eventType : eventTypes) {
                handlerMap.put(eventType, handler);
            }
        }
    }

}
