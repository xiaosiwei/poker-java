package com.nt.job.admin;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.nt.common.enums.UserTypeEnum;
import com.nt.common.enums.WalletBizTypeEnum;
import com.nt.common.enums.WalletTypeEnum;
import com.nt.common.enums.game.holdem.HoldemPlayerAction;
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
    private AdminSummaryRepository adminSummaryRepository;
    @Resource
    private AppUserRepository appUserRepository;
    @Resource
    private AppUserWalletLogRepository appUserWalletLogRepository;
    @Resource
    private GameRepository gameRepository;
    @Resource
    private AppUserDividendDayRepository appUserDividendDayRepository;
    @Resource
    private PlayerActionRepository playerActionRepository;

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
            doSummary(adminUserDO, startOfYesterday, endOfYesterday);
        }
    }

    /**
     * 每天统计汇总数据，并落库
     * @see com.nt.repository.admin.domain.AdminSummaryDO
     * @param adminUserDO
     */
    public void doSummary(AdminUserDO adminUserDO, LocalDateTime start, LocalDateTime end) {
        AdminSummaryDO result = new AdminSummaryDO();
        result.setSummaryDay(LocalDate.now());
        result.setAdminUserId(adminUserDO.getId());

        // 会员人数
        // 会员总数
        result.setNewMemberCount(appUserRepository.countByAdminUserIdAndCreateTime(adminUserDO.getId(), null, null));
        // 新增会员数
        result.setNewMemberCount(appUserRepository.countByAdminUserIdAndCreateTime(adminUserDO.getId(), start, end));

        // 充值相关
        // 美元入金
        result.setTotalDepositUSDT(appUserWalletLogRepository.sumLogAmount(adminUserDO.getId(), WalletBizTypeEnum.USDT_CHARGE, null, start, end));
        // 金币兑入
        result.setTotalCoinExchange(appUserWalletLogRepository.sumLogAmount(adminUserDO.getId(), WalletBizTypeEnum.USDT_2_COIN_4_C, null, start, end));
        // 美元兑入
        result.setTotalCoinExchange(appUserWalletLogRepository.sumLogAmount(adminUserDO.getId(), WalletBizTypeEnum.USDT_2_COIN_4_U, null, start, end));

        // 游戏汇总
        // 游戏场次
        result.setTotalGameCountCoin(gameRepository.countByTime(adminUserDO.getId(), null, WalletTypeEnum.COIN, start, end));
        // 下注总额
        result.setTotalBetAmountCoin(calcTotalBetAmount(adminUserDO.getId(), null, WalletTypeEnum.COIN, start, end));
        // TODO：保险总收入

        // 直推分红
        result.setTotalReferDividendAmountCoin(appUserDividendDayRepository.calcTotalAmount(
                adminUserDO.getId(), null, UserTypeEnum.NORMAL, WalletTypeEnum.COIN, LocalDate.now()));
        // 代理分红
        result.setTotalAgentDividendAmountCoin(appUserDividendDayRepository.calcTotalAmount(
                adminUserDO.getId(), null, UserTypeEnum.AGENT, WalletTypeEnum.COIN, LocalDate.now()));
        // 总抽水收入
        result.setTotalDividendAmountCoin(result.getTotalReferDividendAmountCoin().add(result.getTotalAgentDividendAmountCoin()));

        adminSummaryRepository.save(result);
    }

    private BigDecimal calcTotalBetAmount(Long adminUserId, Long userId, WalletTypeEnum walletType,
                                          LocalDateTime start, LocalDateTime end) {
        BigDecimal result = BigDecimal.ZERO;
        // 分页获取PlayerAction数据
        Integer pageSize = 1000;
        for (Integer page = 0; ;page++) {
            IPage<PlayerActionDO> actionPage = playerActionRepository.pageByTime(adminUserId, userId, walletType, start, end, page, pageSize);
            if (CollectionUtils.isEmpty(actionPage.getRecords())) {
                break;
            }
            List<PlayerActionDO> playerActionDOS = actionPage.getRecords();
            for (PlayerActionDO playerActionDO : playerActionDOS) {
                HoldemPlayerActionBO playerActionBO = JacksonUtils.parseObject(playerActionDO.getBizValue(), HoldemPlayerActionBO.class);
                // 只有真实下注的，才需要统计注额
                HoldemPlayerAction action = HoldemPlayerAction.byCode(playerActionBO.getAction());
                if (HoldemPlayerAction.realBetList().contains(action)) {
                    result = result.add(playerActionDO.getOpChipAmount());
                }
            }
        }

        return result;
    }
}
