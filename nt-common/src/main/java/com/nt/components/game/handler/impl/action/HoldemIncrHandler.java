package com.nt.components.game.handler.impl.action;

import com.nt.common.cache.ActionExpireCache;
import com.nt.common.enums.game.BizPlayerStatus;
import com.nt.common.enums.game.holdem.IncrStatus;
import com.nt.common.enums.game.holdem.PlayerExpireAction;
import com.nt.components.game.handler.ActionHandler;
import com.nt.helper.processor.HoldemPlayerProcessor;
import com.nt.model.bo.game.Card;
import com.nt.model.bo.game.HoldemActionHandlerBO;
import com.nt.model.bo.game.holdem.HoldemGameBO;
import com.nt.model.res.Holdem.HoldemIncrActionVO;
import com.nt.model.res.Holdem.HoldemPlayerResVO;
import com.nt.model.res.Holdem.SimplePlayerCard;
import com.nt.repository.game.domain.GamePlayerRelationDO;
import com.nt.utils.HandEvaluator;
import com.nt.utils.PokerHand;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.BooleanUtils;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;

@Component
@Slf4j
public class HoldemIncrHandler extends ActionHandler<HoldemActionHandlerBO> {

    @Resource
    private ActionExpireCache actionExpireCache;

    @Override
    public boolean preHandler(HoldemActionHandlerBO handlerBO) {
        boolean needClose = HoldemCloseGameHandler.needCloseGame(handlerBO);
        return needClose && IncrStatus.INIT.equalByCode(handlerBO.getGameBO().getIncrStatus());
    }

    @Override
    public void handleAction(HoldemActionHandlerBO handlerBO) {
        //未进行FOLD
        List<GamePlayerRelationDO> unFoldPlayers = handlerBO.getRelationList().stream()
                .filter(playerRes -> !BizPlayerStatus.FOLD.equalByCode(playerRes.getBizPlayerStatus()))
                .collect(Collectors.toList());
        //所有ALL-IN用户
        List<GamePlayerRelationDO> allinPlayers = handlerBO.getRelationList().stream()
                .filter(playerRes -> BizPlayerStatus.ALL_IN.equalByCode(playerRes.getBizPlayerStatus()))
                .collect(Collectors.toList());
        // 仅剩下两人 && 至少一人ALL_IN
        boolean p1 = allinPlayers.size() >= 1 && unFoldPlayers.size() == 2;
        // 公牌必须已经展示3张或者4张
        boolean p2 = handlerBO.getGameBO().getCommunityCards().size() < 5 && handlerBO.getGameBO().getCommunityCards().size() >= 3;

        handlerBO.getGameBO().setIncrStatus(p1 && p2 ? IncrStatus.BUYING.getCode() : IncrStatus.NON.getCode());
        if (IncrStatus.BUYING.equalByCode(handlerBO.getGameBO().getIncrStatus())) {
            log.info("游戏已经达购买保险的条件，gameId={}", handlerBO.getGameDO().getId());
            List<HoldemPlayerResVO> playerResVOS = HoldemPlayerProcessor.buildHoldemPlayerResVO(handlerBO.getPlayerList(), handlerBO.getRelationList());
            HoldemIncrActionVO incrActionVO = buildHoldemIncrActionVO(handlerBO.getGameBO(), playerResVOS);
            if (incrActionVO.getOdds().compareTo(BigDecimal.valueOf(0.1)) <= 0) {
                //赔率小于0.1不推荐购买保险
                handlerBO.getGameBO().setIncrStatus(IncrStatus.NON.getCode());
                log.info("游戏已经达购买保险的条件，但是保险赔率过低，不触发购买逻辑，gameId={}, odds={}", handlerBO.getGameDO().getId(), incrActionVO.getOdds());
            } else {
                //设置超时时间
                long expireMills = actionExpireCache.add(PlayerExpireAction.NO_INCR, handlerBO.getGameDO().getId(), incrActionVO.getPlayerId());
                incrActionVO.setExpireMills(expireMills);
                handlerBO.getRunningData().getWssVO().setIncrAct(incrActionVO);
                //更新gameBO
                handlerBO.getGameBO().setIncrOdds(incrActionVO.getOdds());
                handlerBO.getGameBO().setIncrPlayerId(incrActionVO.getPlayerId());
                handlerBO.getGameBO().setIncrAmount(incrActionVO.getIncrAmount());
            }
        }
    }

    @Override
    public void afterHandler(HoldemActionHandlerBO handlerBO) {

    }

    public static HoldemIncrActionVO buildHoldemIncrActionVO(HoldemGameBO gameBO, List<HoldemPlayerResVO> playerList) {
        List<HoldemPlayerResVO> unFoldPlayers = playerList.stream()
                .filter(playerRes -> !BooleanUtils.toBoolean(playerRes.getFolded()))
                .collect(Collectors.toList());

        HoldemIncrActionVO actionVO = new HoldemIncrActionVO();
        //获取胜利者
        HoldemPlayerResVO curWinner = selectWinner(unFoldPlayers, gameBO);
        actionVO.setPlayerId(curWinner.getId());
        actionVO.setSeatNo(curWinner.getSeatNo());
        actionVO.setIncrStatus(IncrStatus.BUYING.getCode());
        //所有未fold玩家持卡情况
        List<SimplePlayerCard> playerCards = unFoldPlayers.stream().map(SimplePlayerCard::new).collect(Collectors.toList());
        actionVO.setHandCards(playerCards);
        actionVO.setCommCards(gameBO.getCommunityCards());
        //outs
        HoldemPlayerResVO curLoser = unFoldPlayers.stream().filter(ply -> !ply.getId().equals(curWinner.getId())).findFirst().get();
        Set<Card> outsSet = calculateOuts(gameBO, curWinner, curLoser);
        //倒序
        List<Card> outs = new ArrayList<>(outsSet);
        outs.sort(Comparator.reverseOrder());
        actionVO.setOuts(outs);

        List<HoldemPlayerResVO> otherPlayer = new ArrayList<>(playerList);
        otherPlayer.removeAll(unFoldPlayers);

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
        //设置赔率
        actionVO.setOdds(BigDecimal.valueOf(gameBO.getDeck().size())
                .divide(BigDecimal.valueOf(outs.size()), 4, RoundingMode.DOWN)
                .multiply(BigDecimal.valueOf(0.95))
                .subtract(BigDecimal.ONE));
        //整数返回，向上取整
        actionVO.setIncrAmount(curWinner.getCurrentBet().divide(actionVO.getOdds(), 0, RoundingMode.UP));
        return actionVO;
    }

    private static Set<Card> calculateOuts(HoldemGameBO gameBO, HoldemPlayerResVO curWinner, HoldemPlayerResVO curLoser) {
        HandEvaluator evaluator = new HandEvaluator();
        //当前最大的手牌
        PokerHand winnerHand = evaluator.evaluateHand(curWinner.getHoldCards(), gameBO.getCommunityCards());

        Set<Card> outs = new HashSet<>();

        for (int i = 0; i < gameBO.getDeck().size(); i++) {
            List<Card> tmpCards = new ArrayList<>(gameBO.getCommunityCards());
            tmpCards.add(gameBO.getDeck().get(i));
            PokerHand newLoserHand = evaluator.evaluateHand(curLoser.getHoldCards(), tmpCards);
            if (newLoserHand.compareTo(winnerHand) >= 0) {
                outs.add(gameBO.getDeck().get(i));
            }
        }

//        if (cardNum == 2) {
//            for (int i = 0; i < gameBO.getDeck().size() - 1; i++) {
//                for (int j = i + 1; j < gameBO.getDeck().size(); j++) {
//                    List<Card> tmpCards = new ArrayList<>(gameBO.getCommunityCards());
//                    tmpCards.add(gameBO.getDeck().get(i));
//                    tmpCards.add(gameBO.getDeck().get(j));
//                    PokerHand tmpHand = evaluator.evaluateHand(curWinner.getHoldCards(), tmpCards);
//                    if (tmpHand.compareTo(curHand) > 0) {
//                        outs.add(gameBO.getDeck().get(i));
//                        outs.add(gameBO.getDeck().get(j));
//                    }
//                }
//            }
//        }
        return outs;
    }

    private static HoldemPlayerResVO selectWinner(List<HoldemPlayerResVO> players, HoldemGameBO gameBO) {
        HandEvaluator evaluator = new HandEvaluator();
        PokerHand maxHand = evaluator.evaluateHand(players.get(0).getHoldCards(), gameBO.getCommunityCards());
        HoldemPlayerResVO winner = players.get(0);
        for (HoldemPlayerResVO player : players) {
            PokerHand curHand = evaluator.evaluateHand(player.getHoldCards(), gameBO.getCommunityCards());
            if (maxHand.compareTo(curHand) < 0) {
                maxHand = curHand;
                winner = player;
            }
        }
        return winner;
    }


}
