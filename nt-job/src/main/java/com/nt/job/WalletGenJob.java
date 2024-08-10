package com.nt.job;

import com.nt.common.enums.ProtocolTypeEnum;
import com.nt.repository.chain.domain.ChainUserWalletDO;
import com.nt.service.ChainUserWalletService;
import com.nt.utils.SimpleSnowflake;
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


@Component
@Slf4j
@ConditionalOnProperty(name = "cds.schedule.enable", havingValue = "true")
public class WalletGenJob {

    private static final Long FREE_THRESHOLD = 200L; //保持200个钱包空闲

    private final AtomicBoolean running = new AtomicBoolean(false);

    @Resource
    private ChainUserWalletService chainUserWalletService;

    /**
     * 每3分钟执行一次，尝试自动生成钱包
     */
    @Scheduled(fixedDelay = 180, initialDelay = 45, timeUnit = TimeUnit.SECONDS)
    @Async("cdsJobPool")
    public void doChainLog() {
        ThreadContext.put("logId", StringBizUtils.simpleUUID());
        if (!running.compareAndSet(false, true)) {
            log.warn("[Wallet Gen]pre task is processing, skip this task");
            return;
        }
        log.info("nt job log start -> class={}", this.getClass().getSimpleName());
        try {
            this.genWallet(ProtocolTypeEnum.ERC);
            this.genWallet(ProtocolTypeEnum.TRC);
        } catch (Throwable t) {
            log.error("[Log sync]sync exception", t);
        } finally {
            running.set(false);
            log.info("nt job log end -> class={}", this.getClass().getSimpleName());
        }
    }

    private void genWallet(ProtocolTypeEnum protocolType) {
        try {
            log.info("[Wallet Gen] start:{}", protocolType.name());
            long begin = System.currentTimeMillis();
            long freeCount = chainUserWalletService.countFree(protocolType);
            if (FREE_THRESHOLD >= freeCount) {
                for (long i = 0L; i < FREE_THRESHOLD; i++) {
                    ChainUserWalletDO walletDO = chainUserWalletService.generateWallet(-1L, -SimpleSnowflake.nextId(), protocolType, 0);
                    log.info("[Wallet Gen] protocol={}, idx={}, id={}, addr={}", protocolType.name(), i, walletDO.getId(), walletDO.getAddr());
                }
            }
            log.info("[Wallet Gen] gen complete, protocol:{} complete, cost={}", protocolType.name(), System.currentTimeMillis() - begin);
        } catch (Throwable t) {
            log.error("[Wallet Gen] exception", t);
        }
    }


}
