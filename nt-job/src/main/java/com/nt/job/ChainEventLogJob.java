package com.nt.job;

import com.nt.handler.ChainEventFactory;
import com.nt.utils.StringBizUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.logging.log4j.ThreadContext;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;


//@Component
@Slf4j
@ConditionalOnProperty(name = "cds.schedule.enable", havingValue = "true")
public class ChainEventLogJob {

    @Resource
    private ChainEventFactory chainEventFactory;

    private final AtomicBoolean running = new AtomicBoolean(false);

    /**
     * 每2秒执行一次，轮询日志
     */
    @Scheduled(fixedDelay = 2, initialDelay = 30, timeUnit = TimeUnit.SECONDS)
    @Async("cdsJobPool")
    public void doChainLog() {
        ThreadContext.put("logId", StringBizUtils.simpleUUID());
        if (!running.compareAndSet(false, true)) {
            log.warn("[Log sync]pre task is processing, skip this task");
            return;
        }
        log.info("nt job log start -> class={}", this.getClass().getSimpleName());
        try {
            chainEventFactory.doSync();
        } finally {
            running.set(false);
            log.info("nt job log end -> class={}", this.getClass().getSimpleName());
        }
    }
}
