package com.nt.components.game.handler.impl.action;

import com.alibaba.fastjson2.JSON;
import com.nt.common.enums.WalletTypeEnum;
import com.nt.common.enums.game.BizPlayerStatus;
import com.nt.common.enums.game.holdem.HoldemGameStage;
import com.nt.common.enums.game.holdem.IncrStatus;
import com.nt.components.game.handler.ActionHandler;
import com.nt.model.bo.game.Card;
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
        if (null != nextStage) {
            HoldemWssStageMsgVO msgVO = new HoldemWssStageMsgVO();
            msgVO.setStage(nextStage.getCode());
            msgVO.setCommunityCards(handlerBO.getGameBO().getCommunityCards());
            handlerBO.getRunningData().getWssVO().setStageAct(msgVO);
        }
        List<HoldemGameRewardPoolBO> rewardList = this.calculateRewardPool(handlerBO);
        log.info("settlement, gameId={}, rewardList={}", handlerBO.getGameDO().getId(), JSON.toJSONString(rewardList));
        GameSettlementBO settlementBO = this.doReward(handlerBO, rewardList);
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
        List<HoldemGamePlayerResBO> playerResList = calculate(handlerBO.getRelationList());
        //过滤掉0注
        playerResList = playerResList.stream().filter(res -> res.getAmount().compareTo(BigDecimal.ZERO) > 0)
                .collect(Collectors.toList());

        List<HoldemGameRewardPoolBO> resList = new ArrayList<>();
        int poolNo = 1;
        while (true) {
            HoldemGameRewardPoolBO poolBO = new HoldemGameRewardPoolBO();
            poolBO.setPoolNo(++poolNo);
            HoldemGameRewardPoolBO rewardPoolBO = calculateRewardPool(poolBO, playerResList);
            if (null == rewardPoolBO || BigDecimal.ZERO.compareTo(rewardPoolBO.getAmount()) >= 0) {
                break;
            }
            resList.add(rewardPoolBO);
        }
        //计算出胜利者
        this.calculateWinner(handlerBO.getGameBO(), handlerBO.getRelationList(), resList);
        return resList;
    }

    private static List<HoldemGamePlayerResBO> calculate(List<GamePlayerRelationDO> boList) {
        if (CollectionUtils.isNotEmpty(boList)) {
            List<HoldemGamePlayerResBO> playerResBOS = boList.stream().map(relationBO -> {
                HoldemGamePlayerBO playerBO = JSON.parseObject(relationBO.getBizValue(), HoldemGamePlayerBO.class);
                log.info("do settlement -> cal plaResList, playerBo={}", JSON.toJSONString(playerBO));
                HoldemGamePlayerResBO resBO = new HoldemGamePlayerResBO();
                resBO.setPlayerId(relationBO.getPlayerId());
                resBO.setAmount(playerBO.getCurrentBet());
                resBO.setIsFold(BizPlayerStatus.FOLD.equalByCode(relationBO.getBizPlayerStatus()));
                log.info("do settlement -> cal plaResList, resBo={}", JSON.toJSONString(resBO));
                return resBO;
            }).collect(Collectors.toList());
            log.info("do settlement -> cal plaResList, relationList={}, resList={}", JSON.toJSONString(boList), JSON.toJSONString(playerResBOS));
            return playerResBOS;
        }
        return new ArrayList<>();
    }

    private static HoldemGameRewardPoolBO calculateRewardPool(HoldemGameRewardPoolBO poolBO, List<HoldemGamePlayerResBO> playerResList) {
        //只处理金额大于0的数据
        if (playerResList.isEmpty()) { //已经处理完成
            return null;
        }
        //金额从小到大排序
        playerResList.sort(Comparator.comparing(HoldemGamePlayerResBO::getAmount));
        BigDecimal avgAmount = playerResList.get(0).getAmount();
        log.info("Game Close -> begin cal pool, curAvgAmount={}", avgAmount);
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
            if (null == calculateRewardPool(poolBO, playerResList)) {
                break;
            }
        }

        log.info("Game Close -> final pool info, curAvgAmount={}", JSON.toJSONString(poolBO));

        return poolBO;
    }

//    public static void main(String[] args) {
//
//        List<GamePlayerRelationDO> relationDOList = JSON.parseArray("[{\"adminUserId\":191583685181955,\"bizPlayerStatus\":20,\"bizValue\":\"{\\\"currentBet\\\":1000.00000000000000000000,\\\"holdCards\\\":[{\\\"rank\\\":\\\"ACE\\\",\\\"suit\\\":\\\"SPADES\\\"},{\\\"rank\\\":\\\"SIX\\\",\\\"suit\\\":\\\"HEARTS\\\"}],\\\"incrOddsAmount\\\":0,\\\"incrPayAmount\\\":0}\",\"createTime\":\"2024-07-25 01:51:21\",\"dataMd5\":\"2a9f0319637ed06d7068978901bc6ffc\",\"gameId\":191731203047438,\"gameStatus\":0,\"id\":191731203047950,\"playerId\":191673216794633,\"roomType\":1,\"seatNo\":5,\"tableId\":191659480449543,\"updateTime\":\"2024-07-25 01:51:54.066018\",\"userId\":191627893145604,\"walletType\":2},{\"adminUserId\":191583685181955,\"bizPlayerStatus\":20,\"bizValue\":\"{\\\"currentBet\\\":1000.00000000000000000000,\\\"holdCards\\\":[{\\\"rank\\\":\\\"NINE\\\",\\\"suit\\\":\\\"DIAMONDS\\\"},{\\\"rank\\\":\\\"SEVEN\\\",\\\"suit\\\":\\\"DIAMONDS\\\"}],\\\"incrOddsAmount\\\":0,\\\"incrPayAmount\\\":0}\",\"createTime\":\"2024-07-25 01:51:21\",\"dataMd5\":\"e370020ebd4bdb126eeecb4c4ae24343\",\"gameId\":191731203047438,\"gameStatus\":0,\"id\":191731203048462,\"playerId\":191673288097801,\"roomType\":1,\"seatNo\":6,\"tableId\":191659480449543,\"updateTime\":\"2024-07-25 01:51:54.066296\",\"userId\":191627897339908,\"walletType\":2}]", GamePlayerRelationDO.class);
//
//        List<HoldemGamePlayerResBO> playerResList = calculate(relationDOList);
//
//        List<HoldemGameRewardPoolBO> resList = new ArrayList<>();
//        int poolNo = 1;
//        while (true) {
//            HoldemGameRewardPoolBO poolBO = new HoldemGameRewardPoolBO();
//            poolBO.setPoolNo(++poolNo);
//            HoldemGameRewardPoolBO rewardPoolBO = calculateRewardPool(poolBO, playerResList);
//            if (null == rewardPoolBO || BigDecimal.ZERO.compareTo(rewardPoolBO.getAmount()) >= 0) {
//                break;
//            }
//            resList.add(rewardPoolBO);
//        }
//
//        System.out.println(JSON.toJSONString(resList));
//    }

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
