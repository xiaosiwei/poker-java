package com.nt.job.game;

import com.nt.common.cache.GameActionExpireCache;
import com.nt.common.cache.PlayerStandUpExpireCache;
import com.nt.common.enums.game.GameStatus;
import com.nt.common.enums.game.PlayerStatus;
import com.nt.processor.HoldemProcessor;
import com.nt.repository.game.GameRepository;
import com.nt.repository.game.PlayerRepository;
import com.nt.repository.game.domain.GameDO;
import com.nt.repository.game.domain.PlayerDO;
import com.nt.utils.StringBizUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.logging.log4j.ThreadContext;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * 玩家桌上的动作所引起的变化，如进桌、坐下、离开
 */
@Component
@Slf4j
@ConditionalOnProperty(name = "cds.schedule.enable", havingValue = "true")
public class HoldemAutoExpireJob {

    @Resource
    private HoldemProcessor holdemProcessor;

    @Resource
    private PlayerRepository playerRepository;

    @Resource
    private GameRepository gameRepository;

    @Resource
    private GameActionExpireCache actionExpireCache;

    @Resource
    private PlayerStandUpExpireCache playerStandUpExpireCache;

    private final AtomicBoolean running = new AtomicBoolean(false);


    /**
     * 5秒一次，兜底处理超时未执行的action，或者站起离桌场景
     */
    @Scheduled(fixedDelay = 5, initialDelay = 3, timeUnit = TimeUnit.SECONDS)
    @Async("cdsJobPool")
    public void autoExpire() {
        ThreadContext.put("logId", StringBizUtils.simpleUUID());
        if (!running.compareAndSet(false, true)) {
            log.warn("auto expire job -> pre task is processing, skip this task");
            return;
        }
        log.info("nt job log start -> class={}", this.getClass().getSimpleName());
        try {
            this.expire4StandUp();
            this.expire4GameAct();
        } catch (Throwable t) {
            log.error("auto expire job -> exception", t);
        } finally {
            running.set(false);
            log.info("nt job log end -> class={}", this.getClass().getSimpleName());
        }
    }

    private void expire4GameAct() {

        List<GameDO> gameDOList = gameRepository.listByStatus(GameStatus.RUNNING.getCode());
        if (CollectionUtils.isEmpty(gameDOList)) {
            return;
        }
        long begin = System.currentTimeMillis();
        for (GameDO gameDO : gameDOList) {
            try {
                if (null == actionExpireCache.get(gameDO.getId().toString())) {
                    holdemProcessor.doActionExpire(gameDO.getId());
                }
            } catch (Throwable t) {
                log.error("auto expire job -> expire game act error", t);
            }
        }
        log.info("auto expire job -> expire game act, completed,cost={}", System.currentTimeMillis() - begin);
    }

    private void expire4StandUp() {
        List<PlayerDO> playerDOList = playerRepository.listByStatus(PlayerStatus.STAND_UP.getCode());
        if (CollectionUtils.isEmpty(playerDOList)) {
            return;
        }
        long begin = System.currentTimeMillis();
        for (PlayerDO playerDO : playerDOList) {
            try {
                if (null == playerStandUpExpireCache.get(playerDO.getUserId())) {
                    holdemProcessor.doPlayerLeave(playerDO.getUserId());
                }
            } catch (Throwable t) {
                log.error("auto expire job -> expire player stand up error", t);
            }
        }
        log.info("auto expire job -> expire stand up, completed,cost={}", System.currentTimeMillis() - begin);
    }
}
