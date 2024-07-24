package com.nt.facade;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.nt.common.enums.UserTypeEnum;
import com.nt.common.enums.WalletBizTypeEnum;
import com.nt.common.enums.WalletTypeEnum;
import com.nt.common.enums.game.TableAction;
import com.nt.common.enums.game.holdem.HoldemPlayerAction;
import com.nt.common.exception.IResponseStatusMsg;
import com.nt.model.bo.game.holdem.HoldemPlayerActionBO;
import com.nt.model.dto.AdminTokenDTO;
import com.nt.model.req.admin.AdminSummaryRequestVO;
import com.nt.model.res.admin.AdminSummaryResVO;
import com.nt.repository.admin.AdminSummaryRepository;
import com.nt.repository.admin.domain.AdminSummaryDO;
import com.nt.repository.game.GamePlayerRelationRepository;
import com.nt.repository.game.GameRepository;
import com.nt.repository.game.PlayerActionRepository;
import com.nt.repository.game.domain.PlayerActionDO;
import com.nt.repository.telegram.AppTelegramBotRepository;
import com.nt.repository.telegram.domain.AppTelegramBotDO;
import com.nt.repository.user.AppUserDividendDayRepository;
import com.nt.repository.user.AppUserRepository;
import com.nt.repository.user.domain.AppUserDO;
import com.nt.repository.wallet.AppUserWalletLogRepository;
import com.nt.service.AppTelegramBotService;
import com.nt.utils.AdminServletUtils;
import com.nt.utils.AssertUtils;
import com.nt.utils.JacksonUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Objects;

@Slf4j
@Service
public class SummaryFacade {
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
    @Resource
    private GamePlayerRelationRepository gamePlayerRelationRepository;
    @Resource
    private AppTelegramBotService telegramBotService;

    public AdminSummaryDO summary(Long adminUserId, Long userId, LocalDateTime start, LocalDateTime end) {
        AdminSummaryDO result = new AdminSummaryDO();
        result.setSummaryDay(LocalDate.now());
        result.setAdminUserId(adminUserId);

        // 会员人数
        // 会员总数
        result.setTotalMemberCount(appUserRepository.countByAdminUserIdAndCreateTime(adminUserId, null, null));
        // 新增会员数
        result.setNewMemberCount(appUserRepository.countByAdminUserIdAndCreateTime(adminUserId, start, end));

        // 充值相关
        // 美元入金
        result.setTotalDepositUsdt(appUserWalletLogRepository.sumLogAmount(adminUserId, WalletBizTypeEnum.USDT_CHARGE, userId, start, end));
        // 金币兑入
        result.setTotalCoinExchange(appUserWalletLogRepository.sumLogAmount(adminUserId, WalletBizTypeEnum.USDT_2_COIN_4_C, userId, start, end));
        // 美元兑入
        result.setTotalUsdtExchange(appUserWalletLogRepository.sumLogAmount(adminUserId, WalletBizTypeEnum.COIN_2_USDT_4_U, userId, start, end));

        // 游戏汇总 (金币)
        // 游戏场次
        if (Objects.isNull(userId)) {
            result.setTotalGameCountCoin(gameRepository.countByTime(adminUserId, WalletTypeEnum.COIN, start, end));
        } else {
            // 如果有用户ID，就用游戏用户关系表
            result.setTotalGameCountCoin(gamePlayerRelationRepository.countByUserIdAndTime(userId, WalletTypeEnum.COIN, start, end));
        }
        // 下注总额
        result.setTotalBetAmountCoin(calcTotalBetAmount(adminUserId, userId, WalletTypeEnum.COIN, start, end));
        // TODO：保险总收入
        // 直推分红
        result.setTotalReferDividendAmountCoin(appUserDividendDayRepository.calcTotalAmount(
                adminUserId, userId, UserTypeEnum.NORMAL, WalletTypeEnum.COIN, LocalDate.now()));
        // 代理分红
        result.setTotalAgentDividendAmountCoin(appUserDividendDayRepository.calcTotalAmount(
                adminUserId, userId, UserTypeEnum.AGENT, WalletTypeEnum.COIN, LocalDate.now()));
        // 总抽水收入
        result.setTotalDividendAmountCoin(result.getTotalReferDividendAmountCoin().add(result.getTotalAgentDividendAmountCoin()));

        // 游戏汇总 (美元)
        // 游戏场次
        if (Objects.isNull(userId)) {
            result.setTotalGameCountUsdt(gameRepository.countByTime(adminUserId, WalletTypeEnum.USDT, start, end));
        } else {
            result.setTotalGameCountCoin(gamePlayerRelationRepository.countByUserIdAndTime(userId, WalletTypeEnum.USDT, start, end));
        }
        // 下注总额
        result.setTotalBetAmountUsdt(calcTotalBetAmount(adminUserId, userId, WalletTypeEnum.USDT, start, end));
        // TODO：保险总收入
        // 直推分红
        result.setTotalReferDividendAmountUsdt(appUserDividendDayRepository.calcTotalAmount(
                adminUserId, userId, UserTypeEnum.NORMAL, WalletTypeEnum.USDT, LocalDate.now()));
        // 代理分红
        result.setTotalAgentDividendAmountUsdt(appUserDividendDayRepository.calcTotalAmount(
                adminUserId, userId, UserTypeEnum.AGENT, WalletTypeEnum.USDT, LocalDate.now()));
        // 总抽水收入
        result.setTotalDividendAmountUsdt(result.getTotalReferDividendAmountCoin().add(result.getTotalAgentDividendAmountCoin()));

        return result;
    }

    private BigDecimal calcTotalBetAmount(Long adminUserId, Long userId, WalletTypeEnum walletType,
                                          LocalDateTime start, LocalDateTime end) {
        BigDecimal result = BigDecimal.ZERO;
        // 分页获取PlayerAction数据
        Integer pageSize = 1000;
        for (Integer page = 0; ;page++) {
            IPage<PlayerActionDO> actionPage = playerActionRepository.pageByTimeAndTableAction(adminUserId, userId, walletType,
                    start, end, TableAction.GAME, page, pageSize);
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

    public AdminSummaryResVO requestSummary(AdminSummaryRequestVO request) {
        AppUserDO userDO = Objects.isNull(request.getUserTelegramId()) ? null
                : appUserRepository.getByTelegramId(request.getUserTelegramId());
        validate(request, userDO);

        AdminSummaryDO summaryDO = null;
        if (Objects.nonNull(userDO)) {
            LocalDateTime startTime = request.getStartDay().atStartOfDay();
            LocalDateTime endTime = request.getEndDay().atStartOfDay().with(LocalTime.MAX);;
            summaryDO = summary(request.getAdminUserId(), userDO.getId(), startTime, endTime);
        } else {
            summaryDO = summaryAgent(request.getAdminUserId(), request.getStartDay(), request.getEndDay());
        }

        AdminSummaryResVO result = new AdminSummaryResVO();
        BeanUtils.copyProperties(summaryDO, result);

        // 推广链接
        AppTelegramBotDO botDO = telegramBotService.getByAdminUserId(request.getAdminUserId());
        if (Objects.nonNull(botDO)) {
            result.setReferLink("https://t.me/" + botDO.getUsername());
        }
        return result;
    }

    private AdminSummaryDO summaryAgent(Long adminUserId, LocalDate startDay, LocalDate endDay) {
        List<AdminSummaryDO> summaryDOS = adminSummaryRepository.listByDayRange(adminUserId, startDay, endDay);
        AdminSummaryDO result = new AdminSummaryDO();
        for (AdminSummaryDO summaryDO : summaryDOS) {
            result.setTotalMemberCount(result.getTotalMemberCount() + summaryDO.getTotalMemberCount());
            result.setNewMemberCount(result.getNewMemberCount() + summaryDO.getNewMemberCount());
            result.setTotalDepositUsdt(result.getTotalDepositUsdt().add(summaryDO.getTotalDepositUsdt()));
            result.setTotalCoinExchange(result.getTotalCoinExchange().add(summaryDO.getTotalCoinExchange()));
            result.setTotalUsdtExchange(result.getTotalUsdtExchange().add(summaryDO.getTotalUsdtExchange()));
            result.setTotalUsdtWithdraw(result.getTotalUsdtWithdraw().add(summaryDO.getTotalUsdtWithdraw()));
            result.setTotalFeeWithdraw(result.getTotalFeeWithdraw().add(summaryDO.getTotalFeeWithdraw()));
            result.setTotalUsdtPayment(result.getTotalUsdtPayment().add(summaryDO.getTotalUsdtPayment()));

            result.setTotalGameCountCoin(result.getTotalGameCountCoin() + summaryDO.getTotalGameCountCoin());
            result.setTotalBetAmountCoin(result.getTotalBetAmountCoin().add(summaryDO.getTotalBetAmountCoin()));
            result.setInsuranceProfitCoin(result.getInsuranceProfitCoin().add(summaryDO.getInsuranceProfitCoin()));
            result.setTotalDividendAmountCoin(result.getTotalDividendAmountCoin().add(summaryDO.getTotalDividendAmountCoin()));
            result.setTotalReferDividendAmountCoin(result.getTotalReferDividendAmountCoin().add(summaryDO.getTotalReferDividendAmountCoin()));
            result.setTotalAgentDividendAmountCoin(result.getTotalAgentDividendAmountCoin().add(summaryDO.getTotalAgentDividendAmountCoin()));

            result.setTotalGameCountUsdt(result.getTotalGameCountUsdt() + summaryDO.getTotalGameCountUsdt());
            result.setTotalBetAmountUsdt(result.getTotalBetAmountUsdt().add(summaryDO.getTotalBetAmountUsdt()));
            result.setInsuranceProfitUsdt(result.getInsuranceProfitUsdt().add(summaryDO.getInsuranceProfitUsdt()));
            result.setTotalDividendAmountUsdt(result.getTotalDividendAmountUsdt().add(summaryDO.getTotalDividendAmountUsdt()));
            result.setTotalReferDividendAmountUsdt(result.getTotalReferDividendAmountUsdt().add(summaryDO.getTotalReferDividendAmountUsdt()));
            result.setTotalAgentDividendAmountUsdt(result.getTotalAgentDividendAmountUsdt().add(summaryDO.getTotalAgentDividendAmountUsdt()));
        }

        return result;
    }

    private void validate(AdminSummaryRequestVO request, AppUserDO userDO) {
        AdminTokenDTO tokenDTO = AdminServletUtils.getUserLogin();
        UserTypeEnum userType = UserTypeEnum.byCode(tokenDTO.getUserType());

        if (UserTypeEnum.MANAGER.equals(userType) || UserTypeEnum.MANAGER_OPERATOR.equals(userType)) {
            return;
        }

        Long adminUserId = UserTypeEnum.AGENT.equals(userType) ? tokenDTO.getId() : tokenDTO.getAdminUserId();
        // 修正adminUserId
        request.setAdminUserId(adminUserId);
        if (Objects.nonNull(userDO)) {
            AssertUtils.equal(adminUserId, userDO.getAdminUserId(), IResponseStatusMsg.APIEnum.USER_AUTH_FAIL);
        }
    }
}
