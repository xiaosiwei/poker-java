package com.nt.components.game.handler.impl.action;

import com.nt.common.cache.ActionExpireCache;
import com.nt.common.enums.game.holdem.HoldemGameStage;
import com.nt.common.enums.game.holdem.PlayerExpireAction;
import com.nt.components.game.handler.ActionHandler;
import com.nt.model.bo.game.HoldemActionHandlerBO;
import com.nt.model.res.Holdem.HoldemNextActionVO;
import com.nt.model.res.Holdem.HoldemWssStageMsgVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.math.BigDecimal;

@Component
@Slf4j
public class HoldemNextStageHandler extends ActionHandler<HoldemActionHandlerBO> {

    @Resource
    private ActionExpireCache actionExpireCache;

    @Override
    public boolean preHandler(HoldemActionHandlerBO handlerBO) {

        if (handlerBO.getRunningData().isCloseGame()) {
            log.info("to next stage -> game has already closed， gameId={}", handlerBO.getGameDO().getId());
            return false;
        }

        Integer preSeatNo = handlerBO.getRunningData().getPreActSeatNo();
        Integer nextSeatNo = handlerBO.getGameBO().getCurSeatNo();
        Integer nextRoundStartSeatNo = handlerBO.getGameBO().getNextRoundStartSeatNo();

        // 1.如果有用户 RAISE 或 ALL-IN 导致最大注额增加
        // 2.当前用户轮转还没有走完一圈(到达本轮起点)
        if (handlerBO.getRunningData().getChangeNextRoundStart() || nextSeatNo.compareTo(nextRoundStartSeatNo) != 0) {
            if (preSeatNo.compareTo(nextRoundStartSeatNo) < 0 && nextSeatNo.compareTo(nextRoundStartSeatNo) > 0) {
                log.info("to next stage -> next player is cross to round start，gameId={}, preSeatNo={}, nextRoundStartSeatNo={}, nextSeatNo={}",
                        handlerBO.getGameDO().getId(), preSeatNo, nextRoundStartSeatNo, nextSeatNo);
                return true;
            } else {
                log.info("to next stage -> this stage is not completed， gameId={}", handlerBO.getGameDO().getId());
                return false;
            }
        }

        if (HoldemGameStage.RIVER.equalByCode(handlerBO.getGameBO().getCurrentStage())) {
            log.info("to next stage -> already in river stage， gameId={}", handlerBO.getGameDO().getId());
            return false;
        }

        return true;
    }

    @Override
    public void handleAction(HoldemActionHandlerBO handlerBO) {
        HoldemGameStage nextStage = toNextStage(handlerBO);
        //需要重新计算玩家的行为情况
        HoldemNextActionVO nextActionVO = HoldemActionHandler.buildHoldemNextActionVO(handlerBO, handlerBO.getGameBO().getCurSeatNo());
        long expireMills = actionExpireCache.add(PlayerExpireAction.FOLD, handlerBO.getGameDO().getId(), nextActionVO.getPlayerId());
        nextActionVO.setExpireMills(expireMills);
        handlerBO.getGameBO().setCurActs(nextActionVO.getActs());
        handlerBO.getGameBO().setCurActExpireMills(expireMills);
        handlerBO.getRunningData().getWssVO().setNextAct(nextActionVO);
        //构建轮次消息
        HoldemWssStageMsgVO msgVO = new HoldemWssStageMsgVO();
        msgVO.setStage(nextStage.getCode());
        msgVO.setCommunityCards(handlerBO.getGameBO().getCommunityCards());
        handlerBO.getRunningData().getWssVO().setStageAct(msgVO);
    }

    @Override
    public void afterHandler(HoldemActionHandlerBO handlerBO) {

    }

    public static HoldemGameStage toNextStage(HoldemActionHandlerBO handlerBO) {
        // 开始翻转至下一阶段
        HoldemGameStage gameStage = HoldemGameStage.byCode(handlerBO.getGameBO().getCurrentStage());
        HoldemGameStage nextStage = gameStage.nextStage();
        handlerBO.getGameBO().setCurrentStage(nextStage.getCode());
        // 翻牌
        switch (nextStage) {
            case FLOP:
                handlerBO.getGameBO().getCommunityCards().add(handlerBO.getGameBO().getDeck().remove(0));
                handlerBO.getGameBO().getCommunityCards().add(handlerBO.getGameBO().getDeck().remove(0));
                handlerBO.getGameBO().getCommunityCards().add(handlerBO.getGameBO().getDeck().remove(0));
                break;
            case TURN:
                handlerBO.getGameBO().getCommunityCards().add(handlerBO.getGameBO().getDeck().remove(0));
                break;
            case RIVER:
                handlerBO.getGameBO().getCommunityCards().add(handlerBO.getGameBO().getDeck().remove(0));
                break;
        }
        //每个回合：加注金额清零
        handlerBO.getGameBO().setCurrentRaise(BigDecimal.ZERO);
        return nextStage;
    }



}
