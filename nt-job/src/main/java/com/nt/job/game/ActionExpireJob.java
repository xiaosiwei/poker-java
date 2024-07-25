package com.nt.job.game;

import com.alibaba.fastjson2.JSON;
import com.nt.common.cache.ActionExpireCache;
import com.nt.common.enums.game.GameStatus;
import com.nt.common.enums.game.holdem.HoldemPlayerAction;
import com.nt.common.enums.game.holdem.IncrStatus;
import com.nt.common.enums.game.holdem.PlayerExpireAction;
import com.nt.common.exception.APIRuntimeException;
import com.nt.common.exception.IResponseStatusMsg;
import com.nt.facade.HoldemPlayerFacade;
import com.nt.model.bo.ActionExpireBO;
import com.nt.model.bo.game.HoldemActionHandlerBO;
import com.nt.model.req.game.PlayerActionReqVO;
import com.nt.model.req.game.holdem.BuyIncrReqVO;
import com.nt.repository.game.PlayerRepository;
import com.nt.repository.game.domain.PlayerDO;
import com.nt.service.GamingDataService;
import com.nt.utils.AsyncUtils;
import com.nt.utils.CountDownLatchUtils;
import com.nt.utils.StringBizUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.logging.log4j.ThreadContext;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * 动作超时处理
 */
@Component
@Slf4j
@ConditionalOnProperty(name = "cds.schedule.enable", havingValue = "true")
public class ActionExpireJob {

    private final AtomicBoolean running = new AtomicBoolean(false);

    @Resource
    private HoldemPlayerFacade holdemPlayerFacade;

    @Resource
    private ActionExpireCache actionExpireCache;

    @Resource
    private PlayerRepository playerRepository;

    @Resource
    private GamingDataService gamingDataService;

    /**
     * 1. 找出所有有动作的桌 (除观看)
     * 2. 动作阶段为已处理之前
     * 3. 尝试开始一场游戏
     */
    @Scheduled(cron = "0/1 * * * * ?")
    @Async("cdsJobPool")
    public void expireAction() {
        ThreadContext.put("logId", StringBizUtils.simpleUUID());
        if (!running.compareAndSet(false, true)) {
            log.warn("[Auto act] pre task is processing, skip this task");
            return;
        }

        try {
            List<ActionExpireBO> expireList = actionExpireCache.expireList();
            log.info("auto act -> expireList={}", JSON.toJSONString(expireList));
            if (CollectionUtils.isEmpty(expireList)) {
                return;
            }
            CountDownLatch countDownLatch = new CountDownLatch(expireList.size());
            for (ActionExpireBO expireBO : expireList) {
                AsyncUtils.execute(() -> {
                    if (PlayerExpireAction.FOLD.equals(expireBO.getAction())) {
                        this.doFold(expireBO);
                    } else {
                        this.doIncrGiveup(expireBO);
                    }
                    actionExpireCache.remove(expireBO.getAction(), expireBO.getGameId(), expireBO.getPlayerId(), expireBO.getActionId());
                });
            }
            //等待完成
            CountDownLatchUtils.await("auto act", countDownLatch, System.currentTimeMillis(), expireList.size(), 60);
        } catch (Throwable t) {
            log.error("auto act exception", t);
        } finally {
            running.set(false);
        }
    }

    private void doFold(ActionExpireBO expireBO) {
        HoldemActionHandlerBO handlerBO = gamingDataService.getHoldemByGameId(expireBO.getGameId(), expireBO.getPlayerId());
        if (null == handlerBO) {
            log.warn("auto act -> game not exist, act=FOLD, playerId={}, gameId={}", expireBO.getPlayerId(), expireBO.getGameId());
            return;
        }

        if (!GameStatus.RUNNING.equalByCode(handlerBO.getGameDO().getStatus())) {
            log.warn("auto act -> game has already close, act=FOLD, playerId={}, gameId={}", expireBO.getPlayerId(), expireBO.getGameId());
            return;
        }

        if (handlerBO.getGameBO().getCurActionId() == null || !handlerBO.getGameBO().getCurActionId().equals(expireBO.getActionId())) {
            log.warn("auto act -> the actionId does not matched, act=FOLD, playerId={}, gameId={} gameActId={}, cacheActId={}",
                    expireBO.getPlayerId(), expireBO.getGameId(), handlerBO.getGameBO().getCurActionId(), expireBO.getActionId());
            return;
        }
        //进行fold
        log.info("auto act -> prepare auto fold, act=FOLD, playerId={}, gameId={} gameActId={}, cacheActId={}",
                expireBO.getPlayerId(), expireBO.getGameId(), handlerBO.getGameBO().getCurActionId(), expireBO.getActionId());
        PlayerDO playerDO = playerRepository.getById(expireBO.getPlayerId());
        PlayerActionReqVO reqVO = new PlayerActionReqVO(expireBO.getGameId(), HoldemPlayerAction.FOLD.getCode(), BigDecimal.ZERO);
        holdemPlayerFacade.playerAction(playerDO.getUserId(), reqVO);
        log.info("auto act -> auto fold success, act=FOLD, playerId={}, gameId={} gameActId={}, cacheActId={}",
                expireBO.getPlayerId(), expireBO.getGameId(), handlerBO.getGameBO().getCurActionId(), expireBO.getActionId());
    }

    private void doIncrGiveup(ActionExpireBO expireBO) {
        HoldemActionHandlerBO handlerBO = gamingDataService.getHoldemByGameId(expireBO.getGameId(), expireBO.getPlayerId());
        if (null == handlerBO) {
            log.warn("auto act -> game not exist, act=FOLD, playerId={}, gameId={}", expireBO.getPlayerId(), expireBO.getGameId());
            return;
        }

        if (!GameStatus.RUNNING.equalByCode(handlerBO.getGameDO().getStatus())) {
            log.warn("auto act -> game has already close, act=FOLD, playerId={}, gameId={}", expireBO.getPlayerId(), expireBO.getGameId());
            return;
        }

        if (handlerBO.getGameBO().getCurActionId() == null || !handlerBO.getGameBO().getCurActionId().equals(expireBO.getActionId())) {
            log.warn("auto act -> the actionId does not matched, act=FOLD, playerId={}, gameId={} gameActId={}, cacheActId={}",
                    expireBO.getPlayerId(), expireBO.getGameId(), handlerBO.getGameBO().getCurActionId(), expireBO.getActionId());
            return;
        }

        if (!IncrStatus.BUYING.equalByCode(handlerBO.getGameBO().getIncrStatus())) {
            log.warn("auto act -> no incr round, act=GIVEUP_INCR, playerId={}, gameId={} gameActId={}, cacheActId={}",
                    expireBO.getPlayerId(), expireBO.getGameId(), handlerBO.getGameBO().getCurActionId(), expireBO.getActionId());
            return;
        }
        //放弃保险
        PlayerDO playerDO = playerRepository.getById(expireBO.getPlayerId());
        BuyIncrReqVO reqVO = new BuyIncrReqVO(IncrStatus.GIVE_UP.getCode(), expireBO.getGameId(), BigDecimal.ZERO);
        holdemPlayerFacade.buyIncr(playerDO.getUserId(), reqVO);
    }
}
