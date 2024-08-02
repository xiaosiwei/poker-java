package com.nt.redis.listener;

import com.nt.common.cache.GameActionExpireCache;
import com.nt.common.cache.PlayerStandUpExpireCache;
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
import com.nt.utils.StringBizUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.ThreadContext;
import org.springframework.data.redis.connection.Message;
import org.springframework.data.redis.connection.MessageListener;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.List;

@Component
@Slf4j
public class RedisKeyExpirationListener implements MessageListener {

    @Resource
    private GameActionExpireCache gameActionExpireCache;

    @Resource
    private PlayerStandUpExpireCache playerStandUpExpireCache;

    @Resource
    private HoldemPlayerFacade holdemPlayerFacade;

    @Resource
    private GamingDataService gamingDataService;

    @Resource
    private PlayerRepository playerRepository;

    @Override
    public void onMessage(Message message, byte[] pattern) {
        ThreadContext.put("logId", StringBizUtils.simpleUUID());
        String expiredKey = message.toString();
        log.info("redis expire key -> receive message:{}", expiredKey);

        if (gameActionExpireCache.fromThisCache(expiredKey)) {
            //动作过期
            this.doActionExpire(expiredKey);
        } else if (playerStandUpExpireCache.fromThisCache(expiredKey)) {
            //站起的用户超过60秒自动离场
            this.doPlayerLeave(expiredKey);
        }

    }

    private void doPlayerLeave(String expiredKey) {
        String userIdStr = expiredKey.replaceFirst(playerStandUpExpireCache.getPrefixKey(), "");
        Long userId = StringUtils.isNumeric(userIdStr) ? Long.parseLong(userIdStr) : null;
        log.info("redis expire key -> stand up expire key, userId={}", userId);
        if (null == userId) {
            return;
        }
        PlayerDO playerDO = playerRepository.getByUserId(userId);
        if (!PlayerStatus.STAND_UP.equalByCode(playerDO.getStatus())) {
            log.info("redis expire key -> stand up expire key, user already sit down, ignore this message, userId={}", userId);
            return;
        }
        holdemPlayerFacade.leaveTable(userId, null);
    }

    private void doActionExpire(String expiredKey) {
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
                log.error("redis expire key -> auto do fold action fail", r);
            }
        }
    }
}