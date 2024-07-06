package com.nt.components.game.handler.impl.action;

import com.nt.common.enums.game.holdem.HoldemGameStage;
import com.nt.components.game.handler.ActionHandler;
import com.nt.model.bo.game.HoldemActionHandlerBO;
import com.nt.model.bo.game.holdem.HoldemGamePlayerRelationBO;
import com.nt.model.res.Holdem.HoldemNextActionVO;
import com.nt.model.res.Holdem.HoldemPlayerResVO;
import com.nt.model.res.Holdem.HoldemWssStageMsgVO;
import com.nt.repository.game.domain.GamePlayerRelationDO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Component
@Slf4j
public class HoldemNextStageHandler extends ActionHandler<HoldemActionHandlerBO> {


    @Override
    public boolean preHandler(HoldemActionHandlerBO handlerBO) {

        if (handlerBO.getRunningData().isCloseGame()) {
            log.info("轮次翻转 -> 游戏要结束了,用处理了， gameId={}", handlerBO.getGameDO().getId());
            return false;
        }

        // 1.如果有用户 RAISE 或 ALL-IN 导致最大注额增加
        // 2.当前用户轮转还没有走完一圈(到达本轮起点)
        if (handlerBO.getRunningData().getChangeNextRoundStart() || !handlerBO.getGameBO().getCurSeatNo().equals(handlerBO.getGameBO().getNextRoundStartSeatNo()) ) {
            log.info("轮次翻转 -> 还没有完成一圈,不进行翻转， gameId={}", handlerBO.getGameDO().getId());
            return false;
        }

        if (HoldemGameStage.RIVER.equalByCode(handlerBO.getGameBO().getCurrentStage())) {
            log.info("轮次翻转 -> 当前已经到达河牌阶段，无需进行翻转， gameId={}", handlerBO.getGameDO().getId());
            return false;
        }
        return true;
    }

    @Override
    public void handleAction(HoldemActionHandlerBO handlerBO) {
        HoldemGameStage nextStage = toNextStage(handlerBO);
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
