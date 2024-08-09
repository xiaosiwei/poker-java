package com.nt.components.game.handler.impl.incr;

import com.nt.common.enums.game.GameStatus;
import com.nt.common.enums.game.holdem.HoldemGameStage;
import com.nt.common.enums.game.holdem.IncrStatus;
import com.nt.common.exception.APIRuntimeException;
import com.nt.common.exception.IResponseStatusMsg;
import com.nt.components.game.handler.impl.action.HoldemActionHandler;
import com.nt.components.game.handler.impl.action.HoldemIncrHandler;
import com.nt.components.game.handler.impl.action.HoldemNextStageHandler;
import com.nt.facade.WssFacade;
import com.nt.model.bo.game.HoldemActionHandlerBO;
import com.nt.model.bo.game.holdem.HoldemGamePlayerBO;
import com.nt.model.res.Holdem.HoldemGameStageVO;
import com.nt.model.res.Holdem.HoldemIncrActionVO;
import com.nt.model.res.Holdem.HoldemWssStageMsgVO;
import com.nt.repository.game.domain.PlayerDO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Component
@Slf4j
public class HoldemBuyIncrHandler extends HoldemActionHandler {

    @Resource
    private WssFacade wssFacade;

    @Override
    public boolean preHandler(HoldemActionHandlerBO handlerBO) {

        if (!GameStatus.RUNNING.equalByCode(handlerBO.getGameDO().getStatus())) {
            throw new APIRuntimeException(IResponseStatusMsg.APIEnum.GAME_NOT_RUNNING);
        }

        if (!IncrStatus.BUYING.equalByCode(handlerBO.getGameBO().getIncrStatus())
                || !handlerBO.getGameBO().getIncrPlayerId().equals(handlerBO.getPlayerDO().getId())) {
            throw new APIRuntimeException(IResponseStatusMsg.APIEnum.INVALID_ACTION);
        }

        return true;
    }

    @Override
    public void handleAction(HoldemActionHandlerBO handlerBO) {
        HoldemGameStage gameStage = HoldemGameStage.byCode(handlerBO.getGameBO().getCurrentStage());

        HoldemGamePlayerBO.Incr incr = HoldemGameStage.FLOP.equals(gameStage) ? handlerBO.getPlayerBO().getFlopIncr() : handlerBO.getPlayerBO().getRiverIncr();

        String remark = HoldemGameStage.FLOP.equals(gameStage) ? "转牌阶段，" : "河牌阶段，";
        if (IncrStatus.DONE.equalByCode(handlerBO.getRunningData().getIncrStatus())) {
            handlerBO.getGameBO().setIncrStatus(IncrStatus.DONE.getCode());
            HoldemIncrActionVO incrActionVO = HoldemIncrHandler.buildHoldemIncrActionVO(handlerBO);
            if (null == incrActionVO) {
                throw new APIRuntimeException(IResponseStatusMsg.APIEnum.ERROR_BET_AMOUNT);
            }
            BigDecimal incrAmount = checkAndReturnAmt(handlerBO, incrActionVO);
            incr.setPayAmt(incrAmount);
            incr.setOddsAmt(incrAmount.multiply(incr.getOdds()));
            //判断下一张牌是否出现在outs里
            if (incr.getOuts().contains(handlerBO.getGameBO().getDeck().get(0))) {
                incr.setIncrStatus(IncrStatus.MATCHED.getCode());
                remark = remark + "玩家[" + handlerBO.getPlayerDO().getName() + "]买中保险!!!";
            } else {
                incr.setIncrStatus(IncrStatus.NO_MATCHED.getCode());
                remark = remark + "玩家[" + handlerBO.getPlayerDO().getName() + "]保险未中!!!";
            }
        } else {
            incr.setIncrStatus(IncrStatus.GIVE_UP.getCode());
            handlerBO.getGameBO().setIncrStatus(IncrStatus.GIVE_UP.getCode());
            remark = remark + "玩家[" + handlerBO.getPlayerDO().getName() + "]放弃保险!!!";
        }

        handlerBO.getRunningData().getWssVO().addTips(remark);

        if (HoldemGameStage.FLOP.equals(gameStage)) {
            //轮次翻转
            HoldemGameStage nextStage = HoldemNextStageHandler.toNextStage(handlerBO);
            //轮次翻转消息
            HoldemWssStageMsgVO stageMsgVO = new HoldemWssStageMsgVO();
            stageMsgVO.setStage(nextStage.getCode());
            stageMsgVO.setCommunityCards(handlerBO.getGameBO().getCommunityCards());
            handlerBO.getRunningData().getWssVO().setStageAct(stageMsgVO);
            //继续保险逻辑
            HoldemIncrHandler.doIncr(handlerBO);
        }
    }

    @Override
    public void afterHandler(HoldemActionHandlerBO handlerBO) {
        HoldemGameStageVO stageVO = handlerBO.getRunningData().getWssVO();
        List<PlayerDO> leavePlayers = null;
        //游戏结算
        if (GameStatus.CLOSE.equalByCode(handlerBO.getGameDO().getStatus())) {
            leavePlayers = this.doSettlement(handlerBO);
        } else if (null != stageVO.getIncrAct()) {
            gamingDataService.refresh(handlerBO, false);
            //保险动作超时缓存
            gameActionExpireCache.set(handlerBO.getGameDO().getId().toString(), stageVO.getIncrAct().getExpireMills(), INCR_EXPIRE_SECONDS);
            log.info("buy incr -> save incr action expire cache for game, gameId={}", handlerBO.getGameDO().getId());
        } else {
            throw new RuntimeException("buy incr -> big bug, no incr and not close game!!!!!!!!!");
        }

        if (null != stageVO) {
            List<Long> extUserIds = CollectionUtils.isEmpty(leavePlayers) ? new ArrayList<>()
                    : leavePlayers.stream().map(PlayerDO::getUserId).collect(Collectors.toList());
            // 发送基础消息
            wssFacade.send4HoldemWithExtUsers(handlerBO.getTableDO().getId(), extUserIds, stageVO);
        }
    }

    private BigDecimal checkAndReturnAmt(HoldemActionHandlerBO handlerBO, HoldemIncrActionVO incrActionVO) {
        BigDecimal incrAmount = handlerBO.getRunningData().getAmount();
        List<HoldemIncrActionVO.IncrItem> incrItems = incrActionVO.getIncrItems().stream().filter(HoldemIncrActionVO.IncrItem::getEnable)
                .collect(Collectors.toList());
        if (null == incrAmount) {
            log.warn("buy incr -> no amount, use default, gameId={}, playerId={}", handlerBO.getGameDO().getId(), handlerBO.getPlayerDO().getId());
            return incrItems.get(incrItems.size() - 1).getAmount();
        }
        incrItems.sort(Comparator.comparing(HoldemIncrActionVO.IncrItem::getAmount));
        return findClosest(incrAmount, incrItems.stream().map(HoldemIncrActionVO.IncrItem::getAmount).collect(Collectors.toList()));
    }

    public static BigDecimal findClosest(BigDecimal target, List<BigDecimal> numbers) {

        if (numbers.size() == 1) {
            return numbers.get(0);
        }

        BigDecimal closest = numbers.get(0);
        BigDecimal smallestDifference = target.subtract(closest).abs();
        for (BigDecimal number : numbers) {
            BigDecimal currentDifference = target.subtract(number).abs();
            if (currentDifference.compareTo(smallestDifference) < 0) {
                closest = number;
                smallestDifference = currentDifference;
            }
        }
        return closest;
    }

}
