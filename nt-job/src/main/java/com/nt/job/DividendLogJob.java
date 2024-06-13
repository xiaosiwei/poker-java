package com.nt.job;

import com.alibaba.fastjson2.JSON;
import com.nt.common.enums.*;
import com.nt.components.order.handler.OrderHandler;
import com.nt.model.bo.OrderChainBO;
import com.nt.repository.user.AppUserDividendDayRepository;
import com.nt.repository.user.domain.AppUserDividendDayDO;
import com.nt.repository.user.domain.AppUserDividendLogDO;
import com.nt.repository.wallet.domain.AppOrderChainDO;
import com.nt.service.AppOrderService;
import com.nt.service.AppUserDividendLogService;
import com.nt.service.AppUserWalletService;
import com.nt.utils.AsyncUtils;
import com.nt.utils.CountDownLatchUtils;
import com.nt.utils.StringBizUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.logging.log4j.ThreadContext;
import org.checkerframework.checker.units.qual.A;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionTemplate;

import javax.annotation.Resource;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Semaphore;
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
    @Scheduled(cron = "0/5 * * * * ?")
    @Async("cdsJobPool")
    public void doJob() {
        ThreadContext.put("logId", StringBizUtils.simpleUUID());
        if (!running.compareAndSet(false, true)) {
            log.warn("【DividendLog】上一个任务正在执行中, 本次调度直接忽略");
            return;
        }
        try {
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
                        log.warn("【DividendLog】分成执行完成, logId={}, walletType={}, fromUserId={}, toUserId={}, amount={}",
                                logDO.getId(), walletType, logDO.getFromUserId(), logDO.getToUserId(), logDO.getAmount());
                    }
                });
            }
        } catch (Throwable t) {
            log.error("【DividendLog】处理异常", t);
        } finally {
            running.set(false);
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
                            log.warn("【DividendDay】分成执行完成, day={}, walletType={}, toUserId={}, amount={}",
                                    dayDO.getDividendDay(), dayDO.getWalletType(), dayDO.getUserId(), dayDO.getAmount());
                        }
                    });
                } catch (Throwable t) {
                    log.error("每日分成异常, 数据:" + JSON.toJSONString(dayDO), t);
                }
            }
            logList = userDividendDayRepository.listByStatus(UserTypeEnum.NORMAL.code(),
                    DividendLogStatus.INIT.code(), LocalDate.now(), 1000);
        }
    }


}
