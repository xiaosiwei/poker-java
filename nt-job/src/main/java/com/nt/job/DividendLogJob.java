package com.nt.job;

import com.alibaba.fastjson2.JSON;
import com.nt.common.enums.*;
import com.nt.repository.user.AppUserDividendDayRepository;
import com.nt.repository.user.domain.AppUserDividendDayDO;
import com.nt.repository.user.domain.AppUserDividendLogDO;
import com.nt.service.AppUserDividendLogService;
import com.nt.service.AppUserWalletService;
import com.nt.utils.StringBizUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.logging.log4j.ThreadContext;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionTemplate;

import javax.annotation.Resource;
import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

@Component
@Slf4j
@ConditionalOnProperty(name = "cds.schedule.enable", havingValue = "true")
public class DividendLogJob {

    private final AtomicBoolean running = new AtomicBoolean(false);

    @Resource
    private AppUserDividendLogService dividendLogService;

    @Resource
    private TransactionTemplate transactionTemplate;

    @Resource
    private AppUserDividendDayRepository userDividendDayRepository;

    @Resource
    private AppUserWalletService userWalletService;

    /**
     * 每5秒执行一次分成记录
     */
    @Scheduled(fixedDelay = 5, initialDelay = 12, timeUnit = TimeUnit.SECONDS)
    @Async("cdsJobPool")
    public void doJob() {
        ThreadContext.put("logId", StringBizUtils.simpleUUID());
        if (!running.compareAndSet(false, true)) {
            log.warn("[DividendLog]pre task is processing, skip this task");
            return;
        }
        log.info("nt job log start -> class={}", this.getClass().getSimpleName());
        try {
            log.warn("[DividendLog] start...");
            List<AppUserDividendLogDO> logList = dividendLogService.listByStatus(DividendLogStatus.INIT, 100);
            if (CollectionUtils.isEmpty(logList)) {
                return;
            }
            for (AppUserDividendLogDO logDO : logList) {
                transactionTemplate.executeWithoutResult(transactionStatus -> {
                    WalletTypeEnum walletType = WalletTypeEnum.byCode(logDO.getWalletType());
                    LocalDate logDay = logDO.getCreateTime().toLocalDate();
                    if (userDividendDayRepository.addAmount(logDay, logDO.getAdminUserId(), logDO.getToUserId(), logDO.getUserType(),
                            logDO.getWalletType(), logDO.getAmount())) {
                        //更新日志状态
                        AppUserDividendLogDO updateLog = new AppUserDividendLogDO();
                        updateLog.setId(logDO.getId());
                        updateLog.setStatus(DividendLogStatus.DONE.getCode());
                        dividendLogService.updateById(updateLog);
                        log.warn("[DividendLog]dividend completed, logId={}, walletType={}, fromUserId={}, toUserId={}, amount={}",
                                logDO.getId(), walletType, logDO.getFromUserId(), logDO.getToUserId(), logDO.getAmount());
                    }
                });
            }
        } catch (Throwable t) {
            log.error("[DividendLog]exception", t);
        } finally {
            running.set(false);
            log.info("nt job log end -> class={}", this.getClass().getSimpleName());
        }
    }

    /**
     * 每天凌晨0:05执行用户分成
     */
    @Scheduled(cron = "0 5 0 * * ?")
    @Async("cdsJobPool")
    public void doDividendDay() {
        ThreadContext.put("logId", StringBizUtils.simpleUUID());
        List<AppUserDividendDayDO> logList = userDividendDayRepository.listByStatus(UserTypeEnum.NORMAL.code(),
                DividendLogStatus.INIT.code(), LocalDate.now(), 1000);

        while (CollectionUtils.isNotEmpty(logList)) {
            for (AppUserDividendDayDO dayDO : logList) {
                try {
                    transactionTemplate.executeWithoutResult(transactionStatus -> {
                        if (userWalletService.op(dayDO.getUserId(), WalletTypeEnum.byCode(dayDO.getWalletType()),
                                WalletBizTypeEnum.DIVIDEND, dayDO.getId().toString(), dayDO.getAmount())) {
                            //更新日志状态
                            AppUserDividendDayDO updateLog = new AppUserDividendDayDO();
                            updateLog.setId(dayDO.getId());
                            updateLog.setStatus(DividendLogStatus.DONE.getCode());
                            userDividendDayRepository.updateById(updateLog);
                            log.warn("[DividendLog]dividend completed, day={}, walletType={}, toUserId={}, amount={}",
                                    dayDO.getDividendDay(), dayDO.getWalletType(), dayDO.getUserId(), dayDO.getAmount());
                        }
                    });
                } catch (Throwable t) {
                    log.error("dividend daily, exception:" + JSON.toJSONString(dayDO), t);
                }
            }
            logList = userDividendDayRepository.listByStatus(UserTypeEnum.NORMAL.code(),
                    DividendLogStatus.INIT.code(), LocalDate.now(), 1000);
        }
    }


}
