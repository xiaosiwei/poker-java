package com.nt.components.game.handler.impl.action;

import com.alibaba.fastjson2.JSON;
import com.nt.common.enums.game.holdem.HoldemGameStage;
import com.nt.common.enums.game.holdem.IncrStatus;
import com.nt.common.exception.APIRuntimeException;
import com.nt.common.exception.IResponseStatusMsg;
import com.nt.components.game.handler.ActionHandler;
import com.nt.helper.processor.HoldemPlayerProcessor;
import com.nt.model.bo.game.Card;
import com.nt.model.bo.game.HoldemActionHandlerBO;
import com.nt.model.bo.game.holdem.HoldemGameBO;
import com.nt.model.bo.game.holdem.HoldemGamePlayerBO;
import com.nt.model.bo.game.holdem.HoldemRewardPoolBO;
import com.nt.model.res.Holdem.HoldemIncrActionVO;
import com.nt.model.res.Holdem.HoldemPlayerResVO;
import com.nt.model.res.Holdem.SimplePlayerCard;
import com.nt.repository.game.domain.GamePlayerRelationDO;
import com.nt.utils.HandEvaluator;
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
public class HoldemIncrHandler extends ActionHandler<HoldemActionHandlerBO> {

    @Override
    public boolean preHandler(HoldemActionHandlerBO handlerBO) {
        boolean needClose = HoldemCloseGameHandler.needCloseGame(handlerBO);
        return needClose && IncrStatus.INIT.equalByCode(handlerBO.getGameBO().getIncrStatus());
    }

    @Override
    public void handleAction(HoldemActionHandlerBO handlerBO) {
        doIncr(handlerBO);
    }

    @Override
    public void afterHandler(HoldemActionHandlerBO handlerBO) {

    }

    public static HoldemIncrActionVO doIncr(HoldemActionHandlerBO handlerBO) {
        //计算是否需要保险之前先刷新奖池
        handlerBO.calculateRewardPool();
        HoldemIncrActionVO incrActionVO = buildHoldemIncrActionVO(handlerBO);
        if (null == incrActionVO) {
            //赔率小于0.1 或者 未达到触发保险条件 不推荐购买保险
            handlerBO.getGameBO().setIncrStatus(IncrStatus.NON.getCode());
            log.info("incr check -> The game no need buy incr, give up，gameId={}", handlerBO.getGameDO().getId());
        } else {
            handlerBO.getGameBO().setIncrStatus(IncrStatus.BUYING.getCode());
            //设置超时时间
            long expireMills = System.currentTimeMillis() + (INCR_EXPIRE_SECONDS * 1000);
            incrActionVO.setExpireMills(expireMills);
            handlerBO.getRunningData().getWssVO().setIncrAct(incrActionVO);
            //更新gameBO
            handlerBO.getGameBO().setIncrPlayerId(incrActionVO.getPlayerId());

            GamePlayerRelationDO relationDO;
            HoldemGamePlayerBO leaderPlayerBO;
            if (incrActionVO.getPlayerId().compareTo(handlerBO.getPlayerDO().getId()) == 0) { //保险用户是当前用户
                relationDO = handlerBO.getRelationDO();
                leaderPlayerBO = handlerBO.getPlayerBO();
            } else {
                relationDO = handlerBO.getRelationList().stream().filter(rela -> rela.getPlayerId().compareTo(incrActionVO.getPlayerId()) == 0)
                        .findFirst().get();
                leaderPlayerBO = JSON.parseObject(relationDO.getBizValue(), HoldemGamePlayerBO.class);
            }
            HoldemGamePlayerBO.Incr incr = new HoldemGamePlayerBO.Incr(incrActionVO.getOuts(), BigDecimal.ZERO, BigDecimal.ZERO,
                    incrActionVO.getOdds(), IncrStatus.BUYING.getCode(), incrActionVO.getPoolNo());
            if (HoldemGameStage.FLOP.equalByCode(handlerBO.getGameBO().getCurrentStage())) {
                leaderPlayerBO.setFlopIncr(incr);
            } else {
                leaderPlayerBO.setRiverIncr(incr);
            }
            relationDO.setBizValue(JSON.toJSONString(leaderPlayerBO));
        }
        return incrActionVO;
    }

    public static HoldemIncrActionVO buildHoldemIncrActionVO(HoldemActionHandlerBO handlerBO) {

        if (CollectionUtils.isEmpty(handlerBO.getGameBO().getCommunityCards())
                || handlerBO.getGameBO().getCommunityCards().size() == 5) {
            log.info("incr check -> comm cards is empty or full, ignore gameId={}", handlerBO.getGameDO().getId());
            return null;
        }

        handlerBO.getGameBO().getRewardPoolList()
                .sort(Comparator.comparing(HoldemRewardPoolBO::getAmount).reversed());

        List<HoldemPlayerResVO> playerResList = HoldemPlayerProcessor.buildHoldemPlayerResVO(handlerBO.getPlayerList(),
                handlerBO.getRelationList(), handlerBO.getGameBO().getCommunityCards());

        HoldemRewardPoolBO poolBO = handlerBO.getGameBO().getRewardPoolList().get(0);
        //只允许存在2个比牌玩家
        boolean p1 = poolBO.getPlayerIds().size() == 2;
        //至少存在一个ALL IN
        List<HoldemPlayerResVO> poolPlayers = playerResList.stream()
                .filter(playerRes -> poolBO.getPlayerIds().contains(playerRes.getId()))
                .collect(Collectors.toList());
        boolean p2 = false;
        for (HoldemPlayerResVO poolPlayer : poolPlayers) {
            if (poolPlayer.getHasAllIn() == 1) {
                p2 = true;
                break;
            }
        }

        if (!p1 || !p2) {
            if (poolBO.getPlayerIds().size() > 2) {
                handlerBO.getRunningData().getWssVO().addTips("最大奖池玩家不为2人，不触发保险!");
            }

            log.info("incr check -> the max pool can not buy incr, gameId={}, p1={}, p2={}", handlerBO.getGameDO().getId(), p1, p2);
            return null;
        }

        HoldemPlayerResVO leaderPlayer = chooseLeaderByRank(poolPlayers.get(0), poolPlayers.get(1));

        if (leaderPlayer == null) {
            log.info("incr check -> the max pool can not buy incr, because has no leader, gameId={}", handlerBO.getGameDO().getId());
            handlerBO.getRunningData().getWssVO().addTips("没有领先玩家, 不触发保险!");
            return null;
        }
        //另一个玩家就是临时失败者
        HoldemPlayerResVO loserPlayer = poolPlayers.stream().filter(play -> play.getId().compareTo(leaderPlayer.getId()) != 0)
                .findFirst().orElse(null);
        if (null == loserPlayer) {
            log.info("incr check -> system error, has no loser, gameId={}", handlerBO.getGameDO().getId());
            throw new APIRuntimeException(IResponseStatusMsg.APIEnum.SERVER_ERROR);
        }

        HoldemIncrActionVO actionVO = new HoldemIncrActionVO();
        //获取胜利者
        actionVO.setPoolNo(poolBO.getPoolNo());
        actionVO.setPlayerId(leaderPlayer.getId());
        actionVO.setSeatNo(leaderPlayer.getSeatNo());
        actionVO.setIncrStatus(IncrStatus.BUYING.getCode());
        //所有未fold玩家持卡情况
        actionVO.setHandCards(Arrays.asList(new SimplePlayerCard(leaderPlayer), new SimplePlayerCard(loserPlayer)));
        actionVO.setCommCards(handlerBO.getGameBO().getCommunityCards());
        //outs
        Set<Card> outsSet = calculateOuts(handlerBO.getGameBO(), leaderPlayer, loserPlayer);
        //倒序
        List<Card> outs = new ArrayList<>(outsSet);
        outs.sort(Comparator.reverseOrder());
        actionVO.setOuts(outs);

        //剔除当前保险的两个玩家
        List<HoldemPlayerResVO> otherPlayer = new ArrayList<>(playerResList);
        otherPlayer.remove(leaderPlayer);
        otherPlayer.remove(loserPlayer);

        List<Card> otherCards4Out = new ArrayList<>();
        List<Card> otherCards = new ArrayList<>();
        for (HoldemPlayerResVO other : otherPlayer) {
            for (Card holdCard : other.getHoldCards()) {
                if (outs.contains(holdCard)) {
                    otherCards4Out.add(holdCard);
                } else {
                    otherCards.add(holdCard);
                }
            }
        }
        otherCards4Out.sort(Comparator.reverseOrder());
        otherCards.sort(Comparator.reverseOrder());
        actionVO.setOtherCards(otherCards);
        actionVO.setOtherCards4Out(otherCards4Out);

        if (outs.size() == 0) {
            log.warn("incr check -> outs is empty, gameId={}", handlerBO.getGameDO().getId());
            handlerBO.getRunningData().getWssVO().addTips("领先者outs为空, 不触发保险!");
            return null;
        } else {
            BigDecimal odds = BigDecimal.valueOf(handlerBO.getGameBO().getDeck().size())
                    .divide(BigDecimal.valueOf(outs.size()), 4, RoundingMode.DOWN)
                    .multiply(BigDecimal.valueOf(0.95))
                    .subtract(BigDecimal.ONE);

            if (odds.compareTo(BigDecimal.valueOf(0.1)) <= 0) {
                handlerBO.getRunningData().getWssVO().addTips("保险赔率过低, 不触发保险!");
                return null;
            }

            BigDecimal playerBet = poolBO.getPlayerBetAmount(leaderPlayer.getId());

            List<HoldemIncrActionVO.IncrItem> itemList = buildItems(handlerBO.getGameBO().getCurrentStage(), poolBO.getAmount(), playerBet, odds);
            boolean allZero = true;
            boolean allDisable = true;
            for (HoldemIncrActionVO.IncrItem incrItem : itemList) {
                if (incrItem.getAmount().compareTo(BigDecimal.ZERO) > 0) {
                    allZero = false;
                }
                if (incrItem.getEnable()) {
                    allDisable = false;
                }
            }
            if (allZero || allDisable) {
                log.warn("incr check -> all pay amt is zero or disable, ignore incr, gameId={}", handlerBO.getGameDO().getId());
                handlerBO.getRunningData().getWssVO().addTips("奖池注额过低, 不触发保险!");
                return null;
            }
            actionVO.setOdds(odds);
            actionVO.setPoolAmount(poolBO.getAmount());
            actionVO.setPlayerBetAmount(playerBet);
            actionVO.setIncrItems(itemList);
        }
        return actionVO;
    }

    private static List<HoldemIncrActionVO.IncrItem> buildItems(Integer gameStage, BigDecimal poolAmount, BigDecimal playerBet, BigDecimal odds) {
        List<HoldemIncrActionVO.IncrItem> itemList = new ArrayList<>();
        //转牌阶段只允许最多购买1/3池
        // 1/2 满池 只允许河牌阶段购买
        BigDecimal payAmt13 = poolAmount.multiply(BigDecimal.valueOf(0.34)).divide(odds, 0, RoundingMode.DOWN);
        itemList.add(new HoldemIncrActionVO.IncrItem(payAmt13.compareTo(BigDecimal.ZERO) > 0,
                "1/3池", payAmt13));

        BigDecimal payAmt12 = poolAmount.multiply(BigDecimal.valueOf(0.5)).divide(odds, 0, RoundingMode.DOWN);
        itemList.add(new HoldemIncrActionVO.IncrItem(!HoldemGameStage.FLOP.equalByCode(gameStage) && payAmt12.compareTo(BigDecimal.ZERO) > 0,
                "1/2池", payAmt12));

        BigDecimal payAmtAll = poolAmount.divide(odds, 0, RoundingMode.DOWN);
        itemList.add(new HoldemIncrActionVO.IncrItem(!HoldemGameStage.FLOP.equalByCode(gameStage) && payAmtAll.compareTo(BigDecimal.ZERO) > 0,
                "满池", payAmtAll));

        BigDecimal payAmt18 = poolAmount.multiply(BigDecimal.valueOf(0.125)).divide(odds, 0, RoundingMode.DOWN);
        itemList.add(new HoldemIncrActionVO.IncrItem(payAmt18.compareTo(BigDecimal.ZERO) > 0,
                "1/8池", payAmt18));

        BigDecimal payAmtBet = playerBet.divide(odds, 0, RoundingMode.DOWN);
        itemList.add(new HoldemIncrActionVO.IncrItem(payAmtBet.compareTo(BigDecimal.ZERO) > 0, "保本", payAmtBet));
        return itemList;
    }

    private static Set<Card> calculateOuts(HoldemGameBO gameBO, HoldemPlayerResVO curWinner, HoldemPlayerResVO curLoser) {
        HandEvaluator evaluator = new HandEvaluator();
        Set<Card> outs = new HashSet<>();
        for (int i = 0; i < gameBO.getDeck().size(); i++) {
            List<Card> tmpCards = new ArrayList<>(gameBO.getCommunityCards());
            tmpCards.add(gameBO.getDeck().get(i));
            PokerHand winnerHand = evaluator.evaluateHand(curWinner.getHoldCards(), tmpCards);
            PokerHand newLoserHand = evaluator.evaluateHand(curLoser.getHoldCards(), tmpCards);
            if (newLoserHand.compareTo(winnerHand) >= 0) {
                outs.add(gameBO.getDeck().get(i));
            }
        }
        return outs;
    }

    private static HoldemPlayerResVO chooseLeaderByRank(HoldemPlayerResVO player1, HoldemPlayerResVO player2) {
        log.info("choose leader -> player1={}, hand1.rank={}, player2={}, hand2.rank={}",
                player1.getId(), player1.getPokerHand().getRank(), player2.getId(), player2.getPokerHand().getRank());
//        int res = player1.getHandRank().compareTo(player2.getHandRank());
        int res = player1.getPokerHand().compareTo(player2.getPokerHand());
        if (res > 0) {
            return player1;
        } else if (res < 0) {
            return player2;
        } else {
            return null;
        }
    }


}
