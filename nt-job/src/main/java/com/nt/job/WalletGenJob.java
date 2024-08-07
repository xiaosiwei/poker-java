package com.nt.job;

import com.alibaba.fastjson2.JSON;
import com.nt.common.enums.ChainEventType;
import com.nt.handler.AbstractEventLogHandler;
import com.nt.repository.chain.ChainEventLogRepository;
import com.nt.repository.chain.ChainUserWalletRepository;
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

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicBoolean;


@Component
@Slf4j
@ConditionalOnProperty(name = "cds.schedule.enable", havingValue = "true")
public class WalletGenJob {

    private final AtomicBoolean running = new AtomicBoolean(false);

    @Resource
    private ChainUserWalletRepository chainUserWalletRepository;

    /**
     * 每分钟执行一次，尝试自动生成钱包
     */
    @Scheduled(cron = "0 0/1 * * * ?")
    @Async("cdsJobPool")
    public void doChainLog() {
        ThreadContext.put("logId", StringBizUtils.simpleUUID());
        if (!running.compareAndSet(false, true)) {
            log.warn("[Wallet Gen]pre task is processing, skip this task");
            return;
        }
        try {
            long begin = System.currentTimeMillis();



            log.info("[Wallet Gen] complete, cost={}", System.currentTimeMillis());
        } catch (Throwable t) {
            log.error("[Log sync]sync exception", t);
        } finally {
            running.set(false);
        }
    }



}
