package com.nt.processor;

import com.nt.common.enums.game.GameStatus;
import com.nt.common.enums.game.PlayerStatus;
import com.nt.common.enums.game.holdem.HoldemPlayerAction;
import com.nt.common.enums.game.holdem.IncrStatus;
import com.nt.facade.HoldemPlayerFacade;
import com.nt.model.bo.game.HoldemActionHandlerBO;
import com.nt.model.req.game.PlayerActionReqVO;
import com.nt.model.req.game.holdem.BuyIncrReqVO;
import com.nt.repository.game.PlayerRepository;
import com.nt.repository.game.domain.GamePlayerRelationDO;
import com.nt.repository.game.domain.PlayerDO;
import com.nt.service.GamingDataService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.List;

@Component
@Slf4j
public class HoldemProcessor {

    @Resource
    private PlayerRepository playerRepository;

    @Resource
    private GamingDataService gamingDataService;

    @Resource
    private HoldemPlayerFacade holdemPlayerFacade;

    public void doPlayerLeave(Long userId) {
        PlayerDO playerDO = playerRepository.getByUserId(userId);
        if (!PlayerStatus.STAND_UP.equalByCode(playerDO.getStatus())) {
            log.info("player auto leave -> stand up expire key, user already sit down, ignore this message, userId={}", userId);
            return;
        }
        holdemPlayerFacade.leaveTable(userId, null, PlayerStatus.STAND_UP);
    }

    public void doActionExpire(Long gameId) {
        HoldemActionHandlerBO handlerBO = gamingDataService.getHoldemByGameId(gameId, null);
        if (null == handlerBO || GameStatus.CLOSE.equalByCode(handlerBO.getGameDO().getStatus())) {
            log.info("action auto expire -> action expire key, this game not exist or closed, gameId={}", gameId);
            return;
        }

        if (IncrStatus.BUYING.equalByCode(handlerBO.getGameBO().getIncrStatus())) {

            GamePlayerRelationDO relationDO = handlerBO.getRelationList().stream()
                    .filter(play -> play.getPlayerId().equals(handlerBO.getGameBO().getIncrPlayerId()))
                    .findFirst().orElse(null);
            if (null == relationDO) {
                log.info("action auto expire -> auto give up incr, invalid playerId, gameId={}, incrPlayerId={}",
                        gameId, handlerBO.getGameBO().getIncrPlayerId());
                return;
            }
            log.info("action auto expire -> action expire key, auto do give up incr , gameId={}, playerId={}, seatNo={}",
                    gameId, relationDO.getPlayerId(), relationDO.getSeatNo());
            BuyIncrReqVO actionReqVO = new BuyIncrReqVO();
            actionReqVO.setIncrStatus(IncrStatus.GIVE_UP.getCode());
            actionReqVO.setAmount(BigDecimal.ZERO);
            actionReqVO.setGameId(gameId);
            try {
                holdemPlayerFacade.buyIncr(relationDO.getUserId(), actionReqVO, true);
            } catch (Throwable r) {
                log.error("action auto expire -> auto do give up incr action fail", r);
            }
        } else {
            GamePlayerRelationDO relationDO = handlerBO.getRelationList().stream()
                    .filter(play -> play.getSeatNo().equals(handlerBO.getGameBO().getCurSeatNo()))
                    .findFirst().orElse(null);
            if (null == relationDO) {
                log.info("action auto expire -> auto fold action, invalid seatNo, gameId={}", gameId);
                return;
            }
            log.info("action auto expire -> action expire key, auto do fold action , gameId={}, playerId={}, seatNo={}",
                    gameId, relationDO.getPlayerId(), relationDO.getSeatNo());
            List<Integer> curActs = handlerBO.getGameBO().getCurActs();
            PlayerActionReqVO actionReqVO = new PlayerActionReqVO();
            if (null != curActs && curActs.contains(HoldemPlayerAction.CHECK.getCode())) {
                actionReqVO.setPlayerAction(HoldemPlayerAction.CHECK.getCode());
            } else {
                actionReqVO.setPlayerAction(HoldemPlayerAction.FOLD.getCode());
            }
            actionReqVO.setAmount(BigDecimal.ZERO);
            actionReqVO.setGameId(gameId);
            try {
                holdemPlayerFacade.playerAction(relationDO.getUserId(), actionReqVO, true);
            } catch (Throwable r) {
                log.error("action auto expire -> auto do fold action fail", r);
            }
        }
    }

}
