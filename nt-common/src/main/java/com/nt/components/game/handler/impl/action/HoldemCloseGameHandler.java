package com.nt.components.game.handler.impl.action;

import com.alibaba.fastjson2.JSON;
import com.nt.common.enums.game.GameStatus;
import com.nt.common.enums.game.PlayerStatus;
import com.nt.common.enums.game.TableStatus;
import com.nt.common.enums.game.holdem.HoldemGameStage;
import com.nt.common.enums.game.holdem.IncrStatus;
import com.nt.components.game.handler.ActionHandler;
import com.nt.model.bo.game.HoldemActionHandlerBO;
import com.nt.model.bo.game.holdem.HoldemGamePlayerBO;
import com.nt.repository.game.domain.GamePlayerRelationDO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@Slf4j
public class HoldemCloseGameHandler extends ActionHandler<HoldemActionHandlerBO> {

    @Override
    public boolean preHandler(HoldemActionHandlerBO handlerBO) {
        log.info("game close pre handler，gameId={}", handlerBO.getGameDO().getId());
        return needCloseGame(handlerBO);
    }

    @Override
    public void handleAction(HoldemActionHandlerBO handlerBO) {
        log.info("game can close，gameId={}", handlerBO.getGameDO().getId());
        //告诉后续连续，需要关闭游戏
        handlerBO.getRunningData().setCloseGame(true);
    }

    @Override
    public void afterHandler(HoldemActionHandlerBO handlerBO) {
        if (!IncrStatus.BUYING.equalByCode(handlerBO.getGameBO().getIncrStatus())) { //如果正在购买保险，不能结束游戏
            while (!HoldemGameStage.RIVER.equalByCode(handlerBO.getGameBO().getCurrentStage())) {
                HoldemNextStageHandler.toNextStage(handlerBO);
                log.info("game can close，auto jump to next stage，gameId={}, stage:{}",
                        handlerBO.getGameDO().getId(), handlerBO.getGameBO().getCurrentStage());
            }
            handlerBO.getGameDO().setStatus(GameStatus.CLOSE.getCode());
            handlerBO.getTableDO().setStatus(TableStatus.OPEN.getCode());
            handlerBO.getPlayerList().forEach(player -> player.setStatus(PlayerStatus.SIT_DOWN.getCode()));
            handlerBO.getRelationList().forEach(relation -> relation.setGameStatus(GameStatus.CLOSE.getCode()));
        }
    }

    public static boolean needCloseGame(HoldemActionHandlerBO handlerBO) {
        if (handlerBO.getGameBO().getCurSeatNo().equals(-1)) { //-1 代表已经没有下一个玩家了，应该结束游戏
            log.info("game close -> do not have next player, gameId={}", handlerBO.getGameDO().getId());
            return true;
        }

        List<GamePlayerRelationDO> activeList = handlerBO.activityRelationList();

        if ((null != handlerBO.getRunningData().getPlayerAction()
                && handlerBO.getRunningData().getPlayerAction().isFinalAct()) || null != handlerBO.getRunningData().getIncrStatus()) {
            // all in 或者 fold 如果还剩下一个玩家则需要判断是否需要结束游戏
            if (activeList.size() == 1) { //仅剩余一个玩家
                GamePlayerRelationDO activePlayer = activeList.get(0);
                HoldemGamePlayerBO playerBO = JSON.parseObject(activePlayer.getBizValue(), HoldemGamePlayerBO.class);
                log.info("game close -> this user is final step and only has one other user，gameId={}, playerId={}, playAmt={}, gameAmt={}",
                        handlerBO.getGameDO().getId(), activePlayer.getId(), playerBO.getCurrentBet(), handlerBO.getGameBO().getCurrentBetAmount());
                if (playerBO.getCurrentBet().compareTo(handlerBO.getGameBO().getCurrentBetAmount()) >= 0) { //仅剩余的玩家注额没有达到最大，需要继续操作
                    log.info("game close -> this user is final step and only has one other user, amt is enought, gameId={}, playerId={}", handlerBO.getGameDO().getId(), activePlayer.getId());
                    return true;
                }
            }
        } else {
            if (activeList.isEmpty()) {
                log.info("game close -> has not active users, gameId={}", handlerBO.getGameDO().getId());
                return true;
            }
            if (activeList.size() == 1) { //仅剩余一个玩家
//                GamePlayerRelationDO activePlayer = activeList.get(0);
                HoldemGamePlayerBO playerBO = handlerBO.getPlayerBO();
                log.info("game close -> this user is only active user，gameId={}, playerId={}, playAmt={}, gameAmt={}",
                        handlerBO.getGameDO().getId(), handlerBO.getPlayerDO().getId(), playerBO.getCurrentBet(), handlerBO.getGameBO().getCurrentBetAmount());
                if (playerBO.getCurrentBet().compareTo(handlerBO.getGameBO().getCurrentBetAmount()) >= 0) { //仅剩余的玩家注额没有达到最大，需要继续操作
                    log.info("game close -> this user is only active user and amt is enough, gameId={}, playerId={}", handlerBO.getGameDO().getId(), handlerBO.getPlayerDO().getId());
                    return true;
                }
            }
        }

        Integer preSeatNo = handlerBO.getRunningData().getPreActSeatNo();
        Integer nextSeatNo = handlerBO.getGameBO().getCurSeatNo();
        Integer nextRoundStartSeatNo = handlerBO.getGameBO().getNextRoundStartSeatNo();

        //没有加注 && 已经达到翻转条件 && 已经处于河牌阶段
        if (!handlerBO.getRunningData().getChangeNextRoundStart()
                && HoldemNextStageHandler.isPassingThrough(preSeatNo, nextSeatNo, nextRoundStartSeatNo)
                && HoldemGameStage.RIVER.equalByCode(handlerBO.getGameBO().getCurrentStage())) {
            log.info("game close -> river stage and can jump to next, gameId={}", handlerBO.getGameDO().getId());
            return true;
        }

        return false;
    }

}
