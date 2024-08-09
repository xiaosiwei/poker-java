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
import com.nt.processor.HoldemProcessor;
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
    private HoldemProcessor holdemProcessor;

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
            //动作过期
            holdemProcessor.doActionExpire(gameId);
        } else if (playerStandUpExpireCache.fromThisCache(expiredKey)) {
            String userIdStr = expiredKey.replaceFirst(playerStandUpExpireCache.getPrefixKey(), "");
            Long userId = StringUtils.isNumeric(userIdStr) ? Long.parseLong(userIdStr) : null;
            log.info("redis expire key -> stand up expire key, userId={}", userId);
            if (null == userId) {
                return;
            }
            //站起的用户超过60秒自动离场
            holdemProcessor.doPlayerLeave(userId);
        }
    }


}