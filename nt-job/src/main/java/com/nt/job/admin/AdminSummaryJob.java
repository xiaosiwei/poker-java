package com.nt.job.admin;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.nt.common.enums.UserTypeEnum;
import com.nt.common.enums.WalletBizTypeEnum;
import com.nt.common.enums.WalletTypeEnum;
import com.nt.common.enums.game.holdem.HoldemPlayerAction;
import com.nt.facade.SummaryFacade;
import com.nt.model.bo.game.holdem.HoldemGameBO;
import com.nt.model.bo.game.holdem.HoldemPlayerActionBO;
import com.nt.repository.admin.AdminSummaryRepository;
import com.nt.repository.admin.AdminUserRepository;
import com.nt.repository.admin.domain.AdminSummaryDO;
import com.nt.repository.admin.domain.AdminUserDO;
import com.nt.repository.admin.domain.AppNoticeDO;
import com.nt.repository.game.GameRepository;
import com.nt.repository.game.PlayerActionRepository;
import com.nt.repository.game.domain.GameDO;
import com.nt.repository.game.domain.PlayerActionDO;
import com.nt.repository.user.AppUserDividendDayRepository;
import com.nt.repository.user.AppUserRepository;
import com.nt.repository.wallet.AppUserWalletLogRepository;
import com.nt.utils.JacksonUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.time.LocalDate;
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
    @Scheduled(cron = "0 0 0 * * ?")
    @Async("cdsJobPool")
    public void doJob() {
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
    }
}
