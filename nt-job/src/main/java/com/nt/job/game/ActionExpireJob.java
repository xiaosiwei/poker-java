package com.nt.job.game;

import com.nt.common.cache.ActionExpireCache;
import com.nt.common.enums.game.holdem.HoldemPlayerAction;
import com.nt.common.enums.game.holdem.IncrStatus;
import com.nt.common.enums.game.holdem.PlayerExpireAction;
import com.nt.facade.HoldemPlayerFacade;
import com.nt.model.bo.ActionExpireBO;
import com.nt.model.req.game.PlayerActionReqVO;
import com.nt.model.req.game.holdem.BuyIncrReqVO;
import com.nt.repository.game.PlayerRepository;
import com.nt.repository.game.domain.PlayerDO;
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
            log.warn("【Log sync】pre task is processing, skip this task");
            return;
        }

        try {

            List<ActionExpireBO> expireList = actionExpireCache.expireList();
            if (CollectionUtils.isEmpty(expireList)) {
                return;
            }
            CountDownLatch countDownLatch = new CountDownLatch(expireList.size());
            for (ActionExpireBO expireBO : expireList) {
                AsyncUtils.execute(() -> {
                    try {
                        PlayerDO playerDO = playerRepository.getById(expireBO.getPlayerId());
                        if (PlayerExpireAction.FOLD.equals(expireBO.getAction())) {
                            //弃牌
                            PlayerActionReqVO reqVO = new PlayerActionReqVO(expireBO.getGameId(), HoldemPlayerAction.FOLD.getCode(), BigDecimal.ZERO);
                            holdemPlayerFacade.playerAction(playerDO.getUserId(), reqVO);
                        } else {
                            //放弃保险
                            BuyIncrReqVO reqVO = new BuyIncrReqVO(IncrStatus.GIVE_UP.getCode(), expireBO.getGameId(), BigDecimal.ZERO);
                            holdemPlayerFacade.buyIncr(playerDO.getUserId(), reqVO);
                        }
                    } finally {
                        // TODO: 25/7/2024 临时解决
                        actionExpireCache.remove(expireBO.getAction(), expireBO.getGameId(), expireBO.getPlayerId());
                    }
                });
            }
            //等待完成
            CountDownLatchUtils.await("game start", countDownLatch, System.currentTimeMillis(), expireList.size(), 60);
        } catch (Throwable t) {
            log.error("game start exception", t);
        } finally {
            running.set(false);
        }
    }
}
