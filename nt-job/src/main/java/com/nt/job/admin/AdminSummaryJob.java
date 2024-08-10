package com.nt.job.admin;

import com.nt.common.enums.UserTypeEnum;
import com.nt.facade.SummaryFacade;
import com.nt.repository.admin.AdminSummaryRepository;
import com.nt.repository.admin.AdminUserRepository;
import com.nt.repository.admin.domain.AdminSummaryDO;
import com.nt.repository.admin.domain.AdminUserDO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Component
@Slf4j
@ConditionalOnProperty(name = "cds.schedule.enable", havingValue = "true")
public class AdminSummaryJob {

    @Resource
    private AdminUserRepository adminUserRepository;
    @Resource
    private SummaryFacade summaryFacade;
    @Resource
    private AdminSummaryRepository adminSummaryRepository;

    /**
     * 每天0点执行昨日数据汇总任务
     */
    @Scheduled(cron = "0 0 0 * * ?", initialDelay = 5000)
    @Async("cdsJobPool")
    public void doJob() {
        log.info("nt job log start -> class={}", this.getClass().getSimpleName());
        // 找出所有代理，按代理ID统计
        List<AdminUserDO> adminUserDOS = adminUserRepository.listOnlineAgent();
        // 获取当前时间
        LocalDateTime now = LocalDateTime.now();

        // 计算昨天的开始时间
        LocalDateTime startOfYesterday = now.minusDays(1).with(LocalTime.MIN);

        // 计算昨天的结束时间
        LocalDateTime endOfYesterday = now.minusDays(1).with(LocalTime.MAX);

        for (AdminUserDO adminUserDO : adminUserDOS) {
            if (UserTypeEnum.AGENT.equalByCode(adminUserDO.getUserType()) && adminUserDO.getStatus().equals(1)) {
                AdminSummaryDO summaryDO = summaryFacade.summary(adminUserDO.getId(), null, startOfYesterday, endOfYesterday);
                adminSummaryRepository.save(summaryDO);
            }
        }
        log.info("nt job log end -> class={}", this.getClass().getSimpleName());
    }
}
