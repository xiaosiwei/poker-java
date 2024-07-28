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
import com.nt.repository.game.PlayerRepository;
import com.nt.repository.game.TableRepository;
import com.nt.repository.game.domain.PlayerDO;
import com.nt.repository.game.domain.TableDO;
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
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.stream.Collectors;

/**
 * 玩家桌上的动作所引起的变化，如进桌、坐下、离开
 */
@Component
@Slf4j
@ConditionalOnProperty(name = "cds.schedule.enable", havingValue = "true")
public class HoldemTableJob {

    private static final Long PING_TIME_OUT = 15000L; //15秒内没有PING，则自动转换为站起状态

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

    private final AtomicBoolean running = new AtomicBoolean(false);


    /**
     * 1. 找出所有有动作的桌 (除观看)
     * 2. 动作阶段为已处理之前
     * 3. 尝试开始一场游戏
     */
    @Scheduled(cron = "0/1 * * * * ?")
    @Async("cdsJobPool")
    public void startOneGame() {
        ThreadContext.put("logId", StringBizUtils.simpleUUID());
        if (!running.compareAndSet(false, true)) {
            log.warn("auto start game -> pre task is processing, skip this task");
            return;
        }
        try {
            //所以有人的，但是还未开始游戏的桌子
            List<TableDO> tableDOList = tableRepository.listAllHasUserTables(TableStatus.OPEN.getCode());
            if (CollectionUtils.isEmpty(tableDOList)) {
                return;
            }
            CountDownLatch countDownLatch = new CountDownLatch(tableDOList.size());
            for (TableDO tableDO : tableDOList) {
                log.info("auto start game，begin check data,tableId={}, tableNo={}", tableDO.getId(), tableDO.getTableNo());
                if (!tableHelper.checkTable(tableDO)) {
                    countDownLatch.countDown();
                    continue;
                }
                AsyncUtils.execute(() -> {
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
                        List<Long> standUserUserIds = this.checkPlayerNeedStandUp(tableDO.getId(), playerList);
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
        }
    }

    private List<Long> checkPlayerNeedStandUp(Long tableId, List<PlayerDO> playerList) {
        List<UserPingBO> pingList = userPingCache.listPing(playerList.stream().map(PlayerDO::getUserId).collect(Collectors.toList()));
        Long current = System.currentTimeMillis();
        List<UserPingBO> needStandUpList = pingList.stream().filter(userPingBO -> current.compareTo(userPingBO.getPingMills() + PING_TIME_OUT) > 0)
                .collect(Collectors.toList());
        log.info("auto start game -> tableId={}, need stand up users={}", tableId, JSON.toJSONString(needStandUpList));
        if (CollectionUtils.isNotEmpty(needStandUpList)) {
            for (UserPingBO pingBO : needStandUpList) {
                holdemPlayerFacade.standUp(pingBO.getUserId(), tableId);
            }
        }
        return CollectionUtils.isEmpty(needStandUpList) ? new ArrayList<>()
                : needStandUpList.stream().map(UserPingBO::getUserId).collect(Collectors.toList());
    }

}
