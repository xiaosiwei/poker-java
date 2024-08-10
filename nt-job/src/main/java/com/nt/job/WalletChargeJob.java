package com.nt.job;

import com.nt.common.enums.ChargeStatusEnum;
import com.nt.repository.wallet.AppUserWalletChargeRepository;
import com.nt.repository.wallet.domain.AppUserWalletChargeDO;
import com.nt.service.WalletChargeService;
import com.nt.utils.StringBizUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.logging.log4j.ThreadContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;


@Component
@Slf4j
@ConditionalOnProperty(name = "cds.schedule.enable", havingValue = "true")
public class WalletChargeJob {

    @Autowired
    private AppUserWalletChargeRepository appUserWalletChargeRepository;

    @Autowired
    private WalletChargeService walletChargeService;

    private final AtomicBoolean running = new AtomicBoolean(false);

    /**
     * 【每2秒执行一次】定时处理用户的充值数据
     */
    @Scheduled(fixedDelay = 2, initialDelay = 6, timeUnit = TimeUnit.SECONDS)
    @Async("cdsJobPool")
    public void doJob() {
        ThreadContext.put("logId", StringBizUtils.simpleUUID());
        if (!running.compareAndSet(false, true)) {
            log.warn("[Wallet char] pre task is processing, skip this task");
            return;
        }
        log.info("nt job log start -> class={}", this.getClass().getSimpleName());
        try {
            List<AppUserWalletChargeDO> chargeList = appUserWalletChargeRepository.listByStatus(ChargeStatusEnum.INIT.code());
            if (CollectionUtils.isEmpty(chargeList)) {
                return;
            }
            for (AppUserWalletChargeDO chargeDO : chargeList) {
                try {
                    walletChargeService.doCharge(chargeDO);
                } catch (Throwable t) {
                    log.error("[Wallet char] char exception, chargeId=" + chargeDO.getId(), t);
                }
            }
        } finally {
            running.set(false);
            log.info("nt job log end -> class={}", this.getClass().getSimpleName());
        }
    }

}
