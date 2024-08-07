package com.nt.job;

import com.alibaba.fastjson2.JSON;
import com.nt.common.enums.ChainEventType;
import com.nt.handler.AbstractEventLogHandler;
import com.nt.repository.chain.ChainEventLogRepository;
import com.nt.repository.chain.domain.ChainEventLogDO;
import com.nt.utils.AsyncUtils;
import com.nt.utils.CountDownLatchUtils;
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
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicBoolean;


@Component
@Slf4j
@ConditionalOnProperty(name = "cds.schedule.enable", havingValue = "true")
public class ChainEventLogJob implements InitializingBean {

    private final Map<ChainEventType, AbstractEventLogHandler<?>> handlerMap = new HashMap<>();

    @Autowired
    private List<AbstractEventLogHandler<?>> handlerList;

    @Autowired
    private ChainEventLogRepository chainEventLogRepository;

    private final AtomicBoolean running = new AtomicBoolean(false);

    private final AtomicBoolean running2 = new AtomicBoolean(false);

    /**
     * 每2秒执行一次，轮询日志
     */
    @Scheduled(cron = "0/2 * * * * ?")
    @Async("cdsJobPool")
    public void doChainLog() {
        ThreadContext.put("logId", StringBizUtils.simpleUUID());
        if (!running.compareAndSet(false, true)) {
            log.warn("[Log sync]pre task is processing, skip this task");
            return;
        }
        try {
            log.info("[Log sync] start...");
            long begin = System.currentTimeMillis();
            CountDownLatch countDownLatch = new CountDownLatch(handlerMap.keySet().size());
            for (AbstractEventLogHandler<?> handler : handlerMap.values()) {
                AsyncUtils.execute(() -> {
                    try {
                        ThreadContext.put("logId", StringBizUtils.simpleUUID());
                        handler.syncLogFromChain();
                        log.info("[Log sync] completed, class={}", handler.getClass().getSimpleName());
                    } catch (Throwable t) {
                        log.error("sync log exception!!!!", t);
                    } finally {
                        countDownLatch.countDown();
                        ThreadContext.remove("logId");
                    }
                });
            }
            CountDownLatchUtils.await("Log Sync", countDownLatch, begin, 2, 60);
        } catch (Throwable t) {
            log.error("[Log sync]sync exception", t);
        } finally {
            running.set(false);
        }
    }

    /**
     * 每1秒执行一次，执行日志
     */
    @Scheduled(cron = "0/1 * * * * ?")
    @Async("cdsJobPool")
    public void doDBLog() {
        ThreadContext.put("logId", StringBizUtils.simpleUUID());
        if (!running2.compareAndSet(false, true)) {
            log.warn("[Log sync] pre task is processing, skip this task");
            return;
        }
        try {
            List<ChainEventLogDO> logDOList = chainEventLogRepository.listByStatus(0, 20);
            if (CollectionUtils.isEmpty(logDOList)) {
                return;
            }
            for (ChainEventLogDO eventLogDO : logDOList) {
                try {
                    log.warn("[Log sync] begin， log={}", JSON.toJSONString(eventLogDO));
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
                    log.error("[Log sync] exception, id=" + eventLogDO.getId(), t);
                }
            }
        } catch (Throwable t) {
            log.error("[Log sync] sycn exception", t);
        } finally {
            running2.set(false);
        }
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
