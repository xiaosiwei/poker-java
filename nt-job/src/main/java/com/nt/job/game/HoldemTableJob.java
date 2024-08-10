package com.nt.job.game;

import com.alibaba.fastjson2.JSON;
import com.nt.common.cache.UserPingCache;
import com.nt.common.enums.RedisLockTypeEnum;
import com.nt.common.enums.game.PlayerStatus;
import com.nt.common.enums.game.TableStatus;
import com.nt.common.lock.AutoReleaseLock;
import com.nt.common.lock.RedisLock;
import com.nt.facade.HoldemPlayerFacade;
import com.nt.helper.TableHelper;
import com.nt.model.bo.UserPingBO;
import com.nt.model.bo.game.holdem.HoldemTableRuleBO;
import com.nt.repository.game.PlayerRepository;
import com.nt.repository.game.TableRepository;
import com.nt.repository.game.TableRuleRepository;
import com.nt.repository.game.domain.PlayerDO;
import com.nt.repository.game.domain.TableDO;
import com.nt.repository.game.domain.TableRuleDO;
import com.nt.utils.*;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.logging.log4j.ThreadContext;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.stream.Collectors;

/**
 * 玩家桌上的动作所引起的变化，如进桌、坐下、离开
 */
@Component
@Slf4j
@ConditionalOnProperty(name = "cds.schedule.enable", havingValue = "true")
public class HoldemTableJob {

    private static final Long PING_TIME_OUT = 30000L; //30秒内没有PING，则自动转换为站起状态

    @Resource
    private TableHelper tableHelper;

    @Resource
    private TableRepository tableRepository;

    @Resource
    private PlayerRepository playerRepository;

    @Resource
    private UserPingCache userPingCache;

    @Resource
    private HoldemPlayerFacade holdemPlayerFacade;

    @Resource
    private TableRuleRepository tableRuleRepository;

    private final AtomicBoolean running = new AtomicBoolean(false);


    /**
     * 1. 找出所有有动作的桌 (除观看)
     * 2. 动作阶段为已处理之前
     * 3. 尝试开始一场游戏
     */
    @Scheduled(fixedDelay = 1, initialDelay = 1, timeUnit = TimeUnit.SECONDS)
    @Async("cdsJobPool")
    public void startOneGame() {
        ThreadContext.put("logId", RandomCodeUtils.genCode(20));
        if (!running.compareAndSet(false, true)) {
            log.warn("auto start game -> pre task is processing, skip this task");
            return;
        }
        log.info("nt job log start -> class={}", this.getClass().getSimpleName());
        try {
            //所以有人的，但是还未开始游戏的桌子
            List<TableDO> tableDOList = tableRepository.listAllHasUserTables(TableStatus.OPEN.getCode());
            if (CollectionUtils.isEmpty(tableDOList)) {
                return;
            }
            CountDownLatch countDownLatch = new CountDownLatch(tableDOList.size());
            for (TableDO tableDO : tableDOList) {
                log.info("auto start game，begin check data,tableId={}, tableNo={}", tableDO.getId(), tableDO.getTableNo());
                try {
                    if (!tableHelper.checkTable(tableDO)) {
                        countDownLatch.countDown();
                        continue;
                    }
                } catch (Throwable t) {
                    log.error("check table error, tableId=" + tableDO.getId(), t);
                    countDownLatch.countDown();
                    continue;
                }
                JobAsyncUtils.execute(() -> {
                    try {
                        List<PlayerDO> playerList = playerRepository.listOnTableByTableId(tableDO.getId());
                        if (CollectionUtils.isEmpty(playerList)) {
                            log.warn("auto start game，player is empty, tableId={}", tableDO.getId());
                            return;
                        }
                        //去除保位离桌用户
                        playerList = playerList.stream().filter(play -> !PlayerStatus.STAND_UP.equalByCode(play.getStatus()))
                                .collect(Collectors.toList());
                        if (CollectionUtils.isEmpty(playerList)) {
                            log.warn("auto start game，all player has stand up, tableId={}", tableDO.getId());
                            return;
                        }
                        //确认用户是否需要进入保位离桌状态
                        List<Long> standUserUserIds = this.checkPlayerNeedStandUp(tableDO.getId(), tableDO.getTableRuleId(), playerList);
                        playerList = playerList.stream().filter(play -> !standUserUserIds.contains(play.getUserId()))
                                .collect(Collectors.toList());
                        //开始游戏
                        if (playerList.size() >= 2) {
                            tableHelper.startGame(tableDO);
                        }
                    } catch (Throwable t) {
                        log.error("unknow exception", t);
                    } finally {
                        countDownLatch.countDown();
                    }
                });
            }
            //等待完成
            CountDownLatchUtils.await("auto start game", countDownLatch, System.currentTimeMillis(), tableDOList.size(), 60);
        } catch (Throwable t) {
            log.error("auto start game -> exception", t);
        } finally {
            running.set(false);
            log.info("nt job log end -> class={}", this.getClass().getSimpleName());
        }
    }

    private List<Long> checkPlayerNeedStandUp(Long tableId, Long tableRuleId, List<PlayerDO> playerList) {

        TableRuleDO tableRuleDO = tableRuleRepository.getById(tableRuleId);
        HoldemTableRuleBO tableRuleBO = JacksonUtils.parseObject(tableRuleDO.getBizValue(), HoldemTableRuleBO.class);
        BigDecimal minAmt = null == tableRuleBO.getAnte() ? tableRuleBO.getBigBlindAmount() : tableRuleBO.getAnte().add(tableRuleBO.getBigBlindAmount());
        minAmt = null == tableRuleBO.getGunAmount() ? minAmt : minAmt.add(tableRuleBO.getGunAmount());

        List<Long> standardUserIds = new ArrayList<>();

        //余额不足，需要带入
        for (PlayerDO playerDO : playerList) {
            if (playerDO.getChipAmount().compareTo(minAmt) <= 0) {
                holdemPlayerFacade.standUp(playerDO.getUserId(), tableId, true);
                standardUserIds.add(playerDO.getUserId());
                log.info("auto start game -> tableId={}, chip amount not enough, stand up user={}", tableId, playerDO.getUserId());
            }
        }

        //超时没有PING，强制站起
        List<UserPingBO> pingList = userPingCache.listPing(playerList.stream().map(PlayerDO::getUserId).collect(Collectors.toList()));
        Long current = System.currentTimeMillis();
        List<UserPingBO> activeList = pingList.stream().filter(userPingBO -> current.compareTo(userPingBO.getPingMills() + PING_TIME_OUT) <= 0)
                .collect(Collectors.toList());

        List<Long> activeUserIds = CollectionUtils.isEmpty(activeList) ? new ArrayList<>()
                : activeList.stream().map(UserPingBO::getUserId).collect(Collectors.toList());

        for (PlayerDO playerDO : playerList) {
            if (activeUserIds.contains(playerDO.getUserId())
                    && !standardUserIds.contains(playerDO.getUserId())) {
                continue;
            }
            holdemPlayerFacade.standUp(playerDO.getUserId(), tableId, false);
            standardUserIds.add(playerDO.getUserId());
            log.info("auto start game -> tableId={}, ping time out, stand up user={}", tableId, playerDO.getUserId());
        }
        return standardUserIds;
    }

}
