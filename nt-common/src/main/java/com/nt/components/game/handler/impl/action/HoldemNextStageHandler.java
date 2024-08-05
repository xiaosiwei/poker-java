package com.nt.components.game.handler.impl.action;

import com.nt.common.enums.game.holdem.HoldemGameStage;
import com.nt.components.game.handler.ActionHandler;
import com.nt.model.bo.game.HoldemActionHandlerBO;
import com.nt.model.res.Holdem.HoldemNextActionVO;
import com.nt.model.res.Holdem.HoldemWssStageMsgVO;
import com.nt.utils.SimpleSnowflake;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class HoldemNextStageHandler extends ActionHandler<HoldemActionHandlerBO> {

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
        if (handlerBO.getRunningData().getChangeNextRoundStart()) {
            log.info("to next stage -> has player raise the bet amount， gameId={}", handlerBO.getGameDO().getId());
            return false;
        } else if (!isPassingThrough(preSeatNo, nextSeatNo, nextRoundStartSeatNo)) {
            log.info("to next stage -> no complete full cycle，gameId={}, preSeatNo={}, nextRoundStartSeatNo={}, nextSeatNo={}",
                    handlerBO.getGameDO().getId(), preSeatNo, nextRoundStartSeatNo, nextSeatNo);
            return false;
        }

        if (HoldemGameStage.RIVER.equalByCode(handlerBO.getGameBO().getCurrentStage())) {
            log.info("to next stage -> already in river stage， gameId={}", handlerBO.getGameDO().getId());
            return false;
        }
        log.info("to next stage -> can to next stage，gameId={}, preSeatNo={}, nextRoundStartSeatNo={}, nextSeatNo={}",
                handlerBO.getGameDO().getId(), preSeatNo, nextRoundStartSeatNo, nextSeatNo);
        return true;
    }

    @Override
    public void handleAction(HoldemActionHandlerBO handlerBO) {
        HoldemGameStage nextStage = toNextStage(handlerBO);
        //需要重新计算玩家的行为情况
        HoldemNextActionVO nextActionVO = HoldemActionHandler.buildHoldemNextActionVO(handlerBO, handlerBO.getGameBO().getCurSeatNo());
        handlerBO.getGameBO().setCurActs(nextActionVO.getActs());
        handlerBO.getRunningData().getWssVO().setNextAct(nextActionVO);
        //构建轮次消息
        HoldemWssStageMsgVO msgVO = new HoldemWssStageMsgVO();
        msgVO.setStage(nextStage.getCode());
        msgVO.setCommunityCards(handlerBO.getGameBO().getCommunityCards());
        handlerBO.getRunningData().getWssVO().setStageAct(msgVO);
        //轮次翻转，需要重新计算奖池
        handlerBO.calculateRewardPool();
        //设置奖池信息
        handlerBO.getRunningData().getWssVO().setPools(handlerBO.getGameBO().getRewardPoolList());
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
        return nextStage;
    }

    public static boolean isPassingThrough(Integer preSeatNo, Integer nextSeatNo, Integer nextRoundStartSeatNo) {
        boolean isPassing = false;

        int start = preSeatNo == 8 ? 1 : (preSeatNo + 1);

        for (int i = start; i <= 8; i++) {
            if (i == nextRoundStartSeatNo) {
                isPassing = true;
                break;
            }
            if (i == nextSeatNo) {
                break;
            }
            if (i == 8) {
                i = 0;
            }
        }
        return isPassing;
    }

}
