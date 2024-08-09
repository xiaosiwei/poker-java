package com.nt.components.game.handler.impl.action;

import com.alibaba.fastjson2.JSON;
import com.nt.common.enums.WalletTypeEnum;
import com.nt.common.enums.game.BizPlayerStatus;
import com.nt.common.enums.game.holdem.HoldemGameStage;
import com.nt.common.enums.game.holdem.IncrStatus;
import com.nt.components.game.handler.ActionHandler;
import com.nt.model.bo.game.GameSettlementBO;
import com.nt.model.bo.game.HoldemActionHandlerBO;
import com.nt.model.bo.game.holdem.HoldemGamePlayerBO;
import com.nt.model.bo.game.holdem.HoldemRewardPoolBO;
import com.nt.model.res.Holdem.HoldemWssStageMsgVO;
import com.nt.model.res.Holdem.HoldemWssWinnerMsgVO;
import com.nt.model.res.Holdem.SimplePlayerCard;
import com.nt.repository.game.domain.GamePlayerRelationDO;
import com.nt.repository.game.domain.PlayerDO;
import com.nt.repository.game.domain.TableRuleDO;
import com.nt.utils.HandEvaluator;
import com.nt.utils.JacksonUtils;
import com.nt.utils.PokerHand;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;


@Component
@Slf4j
public class HoldemSettlementGameHandler extends ActionHandler<HoldemActionHandlerBO> {


    @Override
    public boolean preHandler(HoldemActionHandlerBO handlerBO) {
        return handlerBO.getRunningData().isCloseGame()
                && !IncrStatus.BUYING.equalByCode(handlerBO.getGameBO().getIncrStatus());
    }

    @Override
    public void handleAction(HoldemActionHandlerBO handlerBO) {
        //结算之前需要先刷playerBo 到relation
        handlerBO.getRelationDO().setBizValue(JSON.toJSONString(handlerBO.getPlayerBO()));
        HoldemGameStage nextStage = null;

        List<GamePlayerRelationDO> unFoldRelationList = handlerBO.getRelationList().stream().filter(relationDO -> !BizPlayerStatus.FOLD.equalByCode(relationDO.getBizPlayerStatus()))
                .collect(Collectors.toList());
        //如果还没有到达河牌阶段 && 存在多个在场玩家才构建轮次消息，要先翻转才能进行结算
        while (unFoldRelationList.size() > 1 && !HoldemGameStage.RIVER.equalByCode(handlerBO.getGameBO().getCurrentStage())) {
            nextStage = HoldemNextStageHandler.toNextStage(handlerBO);
            log.info("settlement -> auto jump to next stage，gameId={}, stage:{}",
                    handlerBO.getGameDO().getId(), handlerBO.getGameBO().getCurrentStage());
        }
        //刷新奖池信息
        handlerBO.calculateRewardPool();
        //wss推送奖池给前端
        handlerBO.getRunningData().getWssVO().setPools(handlerBO.getGameBO().getRewardPoolList());
        if (null != nextStage) {
            HoldemWssStageMsgVO msgVO = new HoldemWssStageMsgVO();
            msgVO.setStage(nextStage.getCode());
            msgVO.setCommunityCards(handlerBO.getGameBO().getCommunityCards());
            handlerBO.getRunningData().getWssVO().setStageAct(msgVO);
        }
        // 计算出胜利者 && 写入奖池
        this.calculateWinner(handlerBO);
        GameSettlementBO settlementBO = this.doReward(handlerBO);
        handlerBO.getRunningData().getWssVO().setSettlementBO(settlementBO);
        handlerBO.getGameBO().setWinners(settlementBO.getWinners());

        Map<Long, PlayerDO> playerMap = handlerBO.getPlayerList().stream()
                .collect(Collectors.toMap(PlayerDO::getId, player -> player));

        HoldemWssWinnerMsgVO msgVO = new HoldemWssWinnerMsgVO();
        List<HoldemWssWinnerMsgVO.WinnerInfo> winners = new ArrayList<>();
        if (CollectionUtils.isNotEmpty(settlementBO.getWinners())) {
            for (GameSettlementBO.GameWinnerInfo winner : settlementBO.getWinners()) {
                HoldemWssWinnerMsgVO.WinnerInfo winnerInfo = new HoldemWssWinnerMsgVO.WinnerInfo();
                winnerInfo.setAmt(winner.getAmount());
                winnerInfo.setPlayerId(winner.getPlayerId());
                winnerInfo.setSeatNo(playerMap.get(winner.getPlayerId()).getSeatNo());
                winners.add(winnerInfo);
            }
            msgVO.setWinners(winners);
        }
        //每个玩家的持牌情况
        msgVO.setPlayerCards(new ArrayList<>());
        //只有超过两个以及以上的用户没有弃牌才展示未弃牌用户的授手牌
        if (unFoldRelationList.size() > 1) {
            for (GamePlayerRelationDO relationDO : unFoldRelationList) {
                PlayerDO playerDO = playerMap.get(relationDO.getPlayerId());
                msgVO.getPlayerCards().add(new SimplePlayerCard(playerDO, JSON.parseObject(relationDO.getBizValue(), HoldemGamePlayerBO.class)));
            }

        }
        handlerBO.getRunningData().getWssVO().setWinAct(msgVO);
    }

    @Override
    public void afterHandler(HoldemActionHandlerBO handlerBO) {
    }


    private GameSettlementBO doReward(HoldemActionHandlerBO handlerBO) {
        GameSettlementBO settlementBO = new GameSettlementBO();
        Map<Long, BigDecimal> chipAmountMap = new HashMap<>();
        for (HoldemRewardPoolBO rewardPoolBO : handlerBO.getGameBO().getRewardPoolList()) {
            //如果奖池的注额、和比对玩家都是同一个人，那么奖池无需参与分成
            if (isOwnerPool(rewardPoolBO)) {
                //记录一下胜利明细
                rewardPoolBO.getPlayerWinList().add(
                        new HoldemRewardPoolBO.PlayerWin(rewardPoolBO.getWinnerPlayerIds().get(0), rewardPoolBO.getAmount()));
                continue;
            }

            for (HoldemRewardPoolBO.PlayerBet playerBet : rewardPoolBO.getPlayerBetList()) {
                if (chipAmountMap.containsKey(playerBet.getPlayerId())) {
                    chipAmountMap.put(playerBet.getPlayerId(), chipAmountMap.get(playerBet.getPlayerId()).add(playerBet.getAmount()));
                } else {
                    chipAmountMap.put(playerBet.getPlayerId(), playerBet.getAmount());
                }
            }
        }
        Map<Long, BigDecimal> dividendMap = this.calculateDividend(handlerBO.getTableRuleDO(), chipAmountMap, handlerBO.getRelationList().size());
        //分红按照比例分摊到每个池子(HoldemGameRewardPoolBO.dividendAmount)
        for (HoldemRewardPoolBO rewardPoolBO : handlerBO.getGameBO().getRewardPoolList()) {
            for (HoldemRewardPoolBO.PlayerBet playerBet : rewardPoolBO.getPlayerBetList()) {
                Long playerId = playerBet.getPlayerId();
                BigDecimal amount = playerBet.getAmount();
                //如果奖池的注额、和比对玩家都是同一个人，那么奖池无需参与分成
                if (!isOwnerPool(rewardPoolBO)) {
                    BigDecimal totalDividend = dividendMap.get(playerId);
                    if (null != totalDividend) {
                        BigDecimal totalAmount = chipAmountMap.get(playerId);
                        //分红金额求和
                        BigDecimal dividend = amount.divide(totalAmount, 4, RoundingMode.UP)
                                .multiply(totalDividend);
                        rewardPoolBO.setDividendAmount(rewardPoolBO.getDividendAmount().add(dividend));
                    }
                }
            }
        }

        Map<Long, BigDecimal> winnerAmountMap = new HashMap<>();

        for (HoldemRewardPoolBO rewardPoolBO : handlerBO.getGameBO().getRewardPoolList()) {
            List<Long> winnerPlayerIds = rewardPoolBO.getWinnerPlayerIds();
            //平均奖励金额
            BigDecimal avgAmount = rewardPoolBO.getAmount().subtract(rewardPoolBO.getDividendAmount())
                    .divide(BigDecimal.valueOf(winnerPlayerIds.size()), 4, RoundingMode.DOWN);
            for (Long playerId : winnerPlayerIds) {
                if (winnerAmountMap.containsKey(playerId)) {
                    winnerAmountMap.put(playerId, winnerAmountMap.get(playerId).add(avgAmount));
                } else {
                    winnerAmountMap.put(playerId, avgAmount);
                    rewardPoolBO.getPlayerWinList().add(new HoldemRewardPoolBO.PlayerWin(playerId, avgAmount));
                }
            }
        }
        //记录胜者以及金额
        winnerAmountMap.forEach((playerId, amount) -> {
            settlementBO.getWinners().add(GameSettlementBO.GameWinnerInfo.builder()
                    .amount(amount)
                    .playerId(playerId)
                    .build());
        });
        // playerId -> userId
        Map<Long, PlayerDO> playerIdUserIdMap = handlerBO.getPlayerList().stream().collect(Collectors.toMap(PlayerDO::getId, player -> player));
        dividendMap.forEach((playerId, amount) -> {
            Long userId = playerIdUserIdMap.get(playerId).getUserId();
            settlementBO.getDividends().add(GameSettlementBO.DividendInfo.builder()
                    .dividendRate(handlerBO.getTableRuleDO().getDividendRate())
                    .userId(userId)
                    .walletType(WalletTypeEnum.byCode(handlerBO.getTableDO().getWalletType()))
                    .amount(amount)
                    .build());
        });
        return settlementBO;
    }

    private static boolean isOwnerPool(HoldemRewardPoolBO rewardPoolBO) {
        if (rewardPoolBO.getPlayerIds().size() == 1 && rewardPoolBO.getPlayerBetList().size() == 1) {
            if (rewardPoolBO.getPlayerBetList().get(0).getPlayerId().compareTo(rewardPoolBO.getPlayerIds().get(0)) == 0) {
                return true;
            }
        }
        return false;
    }

    private void calculateWinner(HoldemActionHandlerBO handlerBO) {
        //没弃牌的玩家
        List<GamePlayerRelationDO> relationDOList = handlerBO.getRelationList().stream()
                .filter(rela -> !rela.getBizPlayerStatus().equals(BizPlayerStatus.FOLD.getCode()))
                .collect(Collectors.toList());
        Map<Long, GamePlayerRelationDO> relationDOMap = relationDOList.stream().collect(Collectors.toMap(GamePlayerRelationDO::getPlayerId, play -> play));

        HandEvaluator evaluator = new HandEvaluator();

        for (HoldemRewardPoolBO rewardPoolBO : handlerBO.getGameBO().getRewardPoolList()) {
            if (rewardPoolBO.getPlayerIds().size() == 1) {
                rewardPoolBO.setWinnerPlayerIds(rewardPoolBO.getPlayerIds());
            } else {
                Set<Long> winners = new HashSet<>();
                GamePlayerRelationDO first = relationDOMap.get(rewardPoolBO.getPlayerIds().get(0));
                HoldemGamePlayerBO playerBO = JSON.parseObject(first.getBizValue(), HoldemGamePlayerBO.class);
                PokerHand maxHand = evaluator.evaluateHand(playerBO.getHoldCards(), handlerBO.getGameBO().getCommunityCards());
                winners.add(rewardPoolBO.getPlayerIds().get(0));
                for (int i = 1; i < rewardPoolBO.getPlayerIds().size(); i++) {
                    GamePlayerRelationDO relationDO = relationDOMap.get(rewardPoolBO.getPlayerIds().get(i));
                    playerBO = JacksonUtils.parseObject(relationDO.getBizValue(), HoldemGamePlayerBO.class);
                    PokerHand curHand = evaluator.evaluateHand(playerBO.getHoldCards(), handlerBO.getGameBO().getCommunityCards());
                    int res = maxHand.compareTo(curHand);
                    if (res == 0) {
                        winners.add(relationDO.getPlayerId());
                    } else if (res < 0) {
                        winners.clear();
                        winners.add(relationDO.getPlayerId());
                        maxHand = curHand;
                    }
                }
                rewardPoolBO.setWinnerPlayerIds(new ArrayList<>(winners));
            }
        }
    }

    private Map<Long, BigDecimal> calculateDividend(TableRuleDO tableRuleDO, Map<Long, BigDecimal> chipAmountMap, Integer playerNum) {
        log.info("Game Close -> calculate dividend，current table rule：dividendRate={}, maxDividendAmount={}", tableRuleDO.getDividendRate(), tableRuleDO.getMaxDividendAmount());
        Map<Long, BigDecimal> dividendMap = new HashMap<>();
        Map<Integer, BigDecimal> maxDividendMap = JacksonUtils.parseMap(tableRuleDO.getMaxDividendAmount(), Integer.class, BigDecimal.class);
        BigDecimal maxDividendAmount = maxDividendMap.get(playerNum);
        chipAmountMap.forEach((buyerId, amount) -> {
            BigDecimal dividendAmount = amount.multiply(tableRuleDO.getDividendRate());
            dividendAmount = dividendAmount.compareTo(maxDividendAmount) > 0 ? maxDividendAmount : dividendAmount;
            dividendMap.put(buyerId, dividendAmount);
        });
        log.info("Game Close -> calculate dividend，calculate result：dividendRate={}, maxDividendAmount={}， devidendRes={}",
                tableRuleDO.getDividendRate(), tableRuleDO.getMaxDividendAmount(), JSON.toJSONString(dividendMap));
        return dividendMap;
    }

}
