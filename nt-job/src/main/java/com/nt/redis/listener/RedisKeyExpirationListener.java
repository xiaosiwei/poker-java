package com.nt.redis.listener;

import com.nt.common.cache.GameActionExpireCache;
import com.nt.common.enums.game.GameStatus;
import com.nt.common.enums.game.holdem.HoldemPlayerAction;
import com.nt.common.enums.game.holdem.IncrStatus;
import com.nt.facade.HoldemPlayerFacade;
import com.nt.model.bo.game.HoldemActionHandlerBO;
import com.nt.model.req.game.PlayerActionReqVO;
import com.nt.model.req.game.holdem.BuyIncrReqVO;
import com.nt.repository.game.domain.GamePlayerRelationDO;
import com.nt.repository.game.domain.PlayerDO;
import com.nt.service.GamingDataService;
import com.nt.utils.StringBizUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.ThreadContext;
import org.springframework.data.redis.connection.Message;
import org.springframework.data.redis.connection.MessageListener;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.math.BigDecimal;

@Component
@Slf4j
public class RedisKeyExpirationListener implements MessageListener {

    @Resource
    private GameActionExpireCache gameActionExpireCache;

    @Resource
    private HoldemPlayerFacade holdemPlayerFacade;

    @Resource
    private GamingDataService gamingDataService;

    @Override
    public void onMessage(Message message, byte[] pattern) {
        ThreadContext.put("logId", StringBizUtils.simpleUUID());
        String expiredKey = message.toString();
        log.info("redis expire key -> receive message:{}", expiredKey);

        if (gameActionExpireCache.fromThisCache(expiredKey)) {
            String gameIdStr = expiredKey.replaceFirst(gameActionExpireCache.getPrefixKey(), "");
            Long gameId = StringUtils.isNumeric(gameIdStr) ? Long.parseLong(gameIdStr) : null;
            log.info("redis expire key -> action expire key, gameId={}", gameId);
            if (null == gameId) {
                return;
            }

            HoldemActionHandlerBO handlerBO = gamingDataService.getHoldemByGameId(gameId, null);

            if (null == handlerBO || GameStatus.CLOSE.equalByCode(handlerBO.getGameDO().getStatus())) {
                log.info("redis expire key -> action expire key, this game not exist or closed, gameId={}", gameId);
                return;
            }

            GamePlayerRelationDO relationDO = handlerBO.getRelationList().stream()
                    .filter(play -> play.getSeatNo().equals(handlerBO.getGameBO().getCurSeatNo()))
                    .findFirst().orElse(null);
            if (null == relationDO) {
                log.info("redis expire key -> action expire key, invalid seatNo, gameId={}", gameId);
                return;
            }


            if (IncrStatus.BUYING.equalByCode(handlerBO.getGameBO().getIncrStatus())) {
                log.info("redis expire key -> action expire key, auto do give up incr , gameId={}, playerId={}, seatNo={}", gameId, relationDO.getPlayerId(), relationDO.getSeatNo());
                BuyIncrReqVO actionReqVO = new BuyIncrReqVO();
                actionReqVO.setIncrStatus(IncrStatus.GIVE_UP.getCode());
                actionReqVO.setAmount(BigDecimal.ZERO);
                actionReqVO.setGameId(gameId);
                try {
                    holdemPlayerFacade.buyIncr(relationDO.getUserId(), actionReqVO, true);
                } catch (Throwable r) {
                    log.error("redis expire key -> auto do give up incr action fail", r);
                }
            } else {
                log.info("redis expire key -> action expire key, auto do fold action , gameId={}, playerId={}, seatNo={}", gameId, relationDO.getPlayerId(), relationDO.getSeatNo());
                PlayerActionReqVO actionReqVO = new PlayerActionReqVO();
                actionReqVO.setPlayerAction(HoldemPlayerAction.FOLD.getCode());
                actionReqVO.setAmount(BigDecimal.ZERO);
                actionReqVO.setGameId(gameId);
                try {
                    holdemPlayerFacade.playerAction(relationDO.getUserId(), actionReqVO, true);
                } catch (Throwable r) {
                    log.error("redis expire key -> auto do fold action fail", r);
                }
            }
        }

    }
}