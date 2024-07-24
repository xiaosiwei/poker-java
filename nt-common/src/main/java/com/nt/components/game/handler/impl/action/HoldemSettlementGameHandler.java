package com.nt.components.game.handler.impl.action;

import com.alibaba.fastjson2.JSON;
import com.nt.common.enums.WalletTypeEnum;
import com.nt.common.enums.game.BizPlayerStatus;
import com.nt.common.enums.game.holdem.HoldemGameStage;
import com.nt.common.enums.game.holdem.IncrStatus;
import com.nt.components.game.handler.ActionHandler;
import com.nt.model.bo.game.GameSettlementBO;
import com.nt.model.bo.game.HoldemActionHandlerBO;
import com.nt.model.bo.game.holdem.HoldemGameBO;
import com.nt.model.bo.game.holdem.HoldemGamePlayerBO;
import com.nt.model.bo.game.holdem.HoldemGamePlayerResBO;
import com.nt.model.bo.game.holdem.HoldemGameRewardPoolBO;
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

        HoldemGameStage nextStage = null;
        //如果还没有到达河牌阶段，要先翻转才能进行结算
        while (!HoldemGameStage.RIVER.equalByCode(handlerBO.getGameBO().getCurrentStage())) {
            nextStage = HoldemNextStageHandler.toNextStage(handlerBO);
            log.info("settlement -> auto jump to next stage，gameId={}, stage:{}",
                    handlerBO.getGameDO().getId(), handlerBO.getGameBO().getCurrentStage());
        }
        //构建轮次消息
        if (null != nextStage) {
            HoldemWssStageMsgVO msgVO = new HoldemWssStageMsgVO();
            msgVO.setStage(nextStage.getCode());
            msgVO.setCommunityCards(handlerBO.getGameBO().getCommunityCards());
            handlerBO.getRunningData().getWssVO().setStageAct(msgVO);
        }
        log.info("settlement, gameId={}", handlerBO.getGameDO().getId());
        List<HoldemGameRewardPoolBO> rewardList = this.calculateRewardPool(handlerBO);
        GameSettlementBO settlementBO = this.doReward(handlerBO, rewardList);
        handlerBO.getRunningData().getWssVO().setSettlementBO(settlementBO);
        handlerBO.getGameBO().setWinners(settlementBO.getWinners());

        Map<Long, PlayerDO> playerMap = handlerBO.getPlayerList().stream()
                .collect(Collectors.toMap(PlayerDO::getId, player -> player));

        Map<Long, GamePlayerRelationDO> relationBOMap = handlerBO.getRelationList()
                .stream().collect(Collectors.toMap(GamePlayerRelationDO::getPlayerId, ply -> ply));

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

        relationBOMap.forEach((playerId, relation) -> {
            PlayerDO playerDO = playerMap.get(playerId);
            msgVO.getPlayerCards().add(new SimplePlayerCard(playerDO, JSON.parseObject(relation.getBizValue(), HoldemGamePlayerBO.class)));
        });

        handlerBO.getRunningData().getWssVO().setWinAct(msgVO);
    }

    @Override
    public void afterHandler(HoldemActionHandlerBO handlerBO) {
    }


    private GameSettlementBO doReward(HoldemActionHandlerBO handlerBO, List<HoldemGameRewardPoolBO> rewardList) {
        GameSettlementBO settlementBO = new GameSettlementBO();
        Map<Long, BigDecimal> chipAmountMap = new HashMap<>();
        for (HoldemGameRewardPoolBO rewardPoolBO : rewardList) {
            rewardPoolBO.getAmountMap().forEach((playerId, amount) -> {
                if (chipAmountMap.containsKey(playerId)) {
                    chipAmountMap.put(playerId, chipAmountMap.get(playerId).add(amount));
                } else {
                    chipAmountMap.put(playerId, amount);
                }
            });
        }
        Map<Long, BigDecimal> dividendMap = this.calculateDividend(handlerBO.getTableRuleDO(), chipAmountMap, handlerBO.getRelationList().size());
        //分红按照比例分摊到每个池子(HoldemGameRewardPoolBO.dividendAmount)
        for (HoldemGameRewardPoolBO rewardPoolBO : rewardList) {
            rewardPoolBO.getAmountMap().forEach((playerId, amount) -> {
                BigDecimal totalDividend = dividendMap.get(playerId);
                if (null != totalDividend) {
                    BigDecimal totalAmount = chipAmountMap.get(playerId);
                    //分红金额求和
                    BigDecimal dividend = amount.divide(totalAmount, 4, RoundingMode.UP)
                            .multiply(totalDividend);
                    rewardPoolBO.setDividendAmount(rewardPoolBO.getDividendAmount().add(dividend));
                }
            });
        }

        Map<Long, BigDecimal> winnerAmountMap = new HashMap<>();

        for (HoldemGameRewardPoolBO rewardPoolBO : rewardList) {
            List<Long> winnerPlayerIds = rewardPoolBO.getWinnerPlayerIds();
            //平均奖励金额
            BigDecimal avgAmount = rewardPoolBO.getAmount().subtract(rewardPoolBO.getDividendAmount())
                    .divide(BigDecimal.valueOf(winnerPlayerIds.size()), 4, RoundingMode.DOWN);
            for (Long playerId : winnerPlayerIds) {
                if (winnerAmountMap.containsKey(playerId)) {
                    winnerAmountMap.put(playerId, winnerAmountMap.get(playerId).add(avgAmount));
                } else {
                    winnerAmountMap.put(playerId, avgAmount);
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

    private List<HoldemGameRewardPoolBO> calculateRewardPool(HoldemActionHandlerBO handlerBO) {
        //玩家本局对局结算情况
        List<HoldemGamePlayerResBO> playerResList = this.calculate(handlerBO.getRelationList());

        List<HoldemGameRewardPoolBO> resList = new ArrayList<>();
        int poolNo = 1;
        while (true) {
            HoldemGameRewardPoolBO poolBO = new HoldemGameRewardPoolBO();
            poolBO.setPoolNo(++poolNo);
            HoldemGameRewardPoolBO rewardPoolBO = this.calculateRewardPool(poolBO, playerResList);
            if (null == rewardPoolBO || BigDecimal.ZERO.compareTo(rewardPoolBO.getAmount()) >= 0) {
                break;
            }
            resList.add(rewardPoolBO);
        }
        //计算出胜利者
        this.calculateWinner(handlerBO.getGameBO(), handlerBO.getRelationList(), resList);
        return resList;
    }

    private List<HoldemGamePlayerResBO> calculate(List<GamePlayerRelationDO> boList) {
        if (CollectionUtils.isNotEmpty(boList)) {
            return boList.stream().map(relationBO -> {
                HoldemGamePlayerBO playerBO = JSON.parseObject(relationBO.getBizValue(), HoldemGamePlayerBO.class);
                HoldemGamePlayerResBO resBO = new HoldemGamePlayerResBO();
                resBO.setPlayerId(relationBO.getPlayerId());
                resBO.setAmount(playerBO.getCurrentBet());
                resBO.setIsFold(BizPlayerStatus.FOLD.equalByCode(relationBO.getBizPlayerStatus()));
                return resBO;
            }).collect(Collectors.toList());
        }
        return new ArrayList<>();
    }

    private HoldemGameRewardPoolBO calculateRewardPool(HoldemGameRewardPoolBO poolBO, List<HoldemGamePlayerResBO> playerResList) {
        log.info("Game Close -> game result, playerResList={}, poolBO={}", JSON.toJSONString(playerResList), JSON.toJSONString(poolBO));
        //只处理金额大于0的数据
        if (playerResList.isEmpty()) { //已经处理完成
            return null;
        }
        //金额从小到大排序
        playerResList.sort(Comparator.comparing(HoldemGamePlayerResBO::getAmount));
        BigDecimal avgAmount = playerResList.get(0).getAmount();
        for (HoldemGamePlayerResBO playerRes : playerResList) {
            if (!playerRes.getIsFold()) { //玩家没有弃牌
                poolBO.getPlayerIds().add(playerRes.getPlayerId());
            }
            //更新奖池金额
            poolBO.setAmount(poolBO.getAmount().add(avgAmount));
            //更新奖池中投注金额
            poolBO.getAmountMap().put(playerRes.getPlayerId(), avgAmount);
            //更近原始统计数据金额
            playerRes.setAmount(playerRes.getAmount().subtract(avgAmount));
        }

        //剔除所有余额为0的
        playerResList.removeAll(playerResList.stream().filter(playerRes -> BigDecimal.ZERO.compareTo(playerRes.getAmount()) >= 0)
                .collect(Collectors.toList()));
        // 没有参与比拼，则继续合并到下面的奖池
        while (CollectionUtils.isEmpty(poolBO.getPlayerIds())) {
            log.info("settlement -> this pool has no user, merge to next pool,  playerResList={}, poolBO={}", JSON.toJSONString(playerResList), JSON.toJSONString(poolBO));
            if (null == this.calculateRewardPool(poolBO, playerResList)) {
                break;
            }
        }
        return poolBO;
    }

    private void calculateWinner(HoldemGameBO gameBO, List<GamePlayerRelationDO> relationDOList, List<HoldemGameRewardPoolBO> resList) {
        //没弃牌的玩家
        relationDOList = relationDOList.stream()
                .filter(rela -> !rela.getBizPlayerStatus().equals(BizPlayerStatus.FOLD.getCode()))
                .collect(Collectors.toList());
        Map<Long, GamePlayerRelationDO> relationDOMap = relationDOList.stream().collect(Collectors.toMap(GamePlayerRelationDO::getPlayerId, play -> play));

        HandEvaluator evaluator = new HandEvaluator();

        for (HoldemGameRewardPoolBO rewardPoolBO : resList) {
            if (rewardPoolBO.getPlayerIds().size() == 1) {
                rewardPoolBO.setWinnerPlayerIds(rewardPoolBO.getPlayerIds());
            } else {
                Set<Long> winners = new HashSet<>();
                GamePlayerRelationDO first = relationDOMap.get(rewardPoolBO.getPlayerIds().get(0));
                HoldemGamePlayerBO playerBO = JSON.parseObject(first.getBizValue(), HoldemGamePlayerBO.class);
                PokerHand maxHand = evaluator.evaluateHand(playerBO.getHoldCards(), gameBO.getCommunityCards());
                winners.add(rewardPoolBO.getPlayerIds().get(0));
                for (int i = 1; i < rewardPoolBO.getPlayerIds().size(); i++) {
                    GamePlayerRelationDO relationDO = relationDOMap.get(rewardPoolBO.getPlayerIds().get(i));
                    playerBO = JacksonUtils.parseObject(relationDO.getBizValue(), HoldemGamePlayerBO.class);
                    PokerHand curHand = evaluator.evaluateHand(playerBO.getHoldCards(), gameBO.getCommunityCards());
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
