package com.nt.job.game;

import com.alibaba.fastjson2.JSON;
import com.google.common.collect.Lists;
import com.nt.common.cache.HoldemPlayerReadyCache;
import com.nt.common.enums.RedisLockTypeEnum;
import com.nt.common.enums.game.*;
import com.nt.common.exception.APIRuntimeException;
import com.nt.common.exception.IResponseStatusMsg;
import com.nt.common.lock.AutoReleaseLock;
import com.nt.common.lock.RedisLock;
import com.nt.handler.AbstractEventLogHandler;
import com.nt.helper.TableHelper;
import com.nt.model.dto.HoldemPlayerReadyDTO;
import com.nt.model.res.Holdem.HoldemWssMsgVO;
import com.nt.repository.game.PlayerActionRepository;
import com.nt.repository.game.TableRepository;
import com.nt.repository.game.domain.PlayerActionDO;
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
import java.util.List;
import java.util.Set;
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

    @Resource
    private HoldemPlayerReadyCache playerReadyCache;
    @Resource
    private RedisLock redisLock;

    @Resource
    private TableHelper tableHelper;

    @Resource
    private TableRepository tableRepository;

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
            log.warn("【Log同步】上一个任务正在执行中, 本次调度直接忽略");
            return;
        }

        try {
            List<HoldemPlayerReadyDTO> tableCacheList = playerReadyCache.values();
            if (CollectionUtils.isEmpty(tableCacheList)) {
                return;
            }
            CountDownLatch countDownLatch = new CountDownLatch(tableCacheList.size());
            for (HoldemPlayerReadyDTO readyDTO : tableCacheList) {
                Long cur = System.currentTimeMillis();
                // 游戏超过3秒还没有开始，则强制尝试开始
                if (cur.compareTo(readyDTO.getBeginMatchMills() + 3000) < 0) {
                    continue;
                }

                AsyncUtils.execute(() -> {
                    log.info("定时启动游戏，尝试开始游戏, readyDTO={}", JSON.toJSONString(readyDTO));
                    try (AutoReleaseLock tableLock = redisLock.tryLockAndWait(RedisLockTypeEnum.TABLE_ID, readyDTO.getTableId())) {
                        if (!tableLock.getSuccess()) {
                            log.warn("定时启动游戏，尝试获取分布式锁失败, tableId={}", readyDTO.getTableId());
                            return;
                        }
                        TableDO tableDO = tableRepository.getById(readyDTO.getTableId());
                        // 桌上的游戏正在运行中
                        if (!TableStatus.RUNNING.equalByCode(tableDO.getStatus())) {
                            //开始游戏
                            tableHelper.startGame(tableDO, readyDTO);
                        }
                    } catch (Throwable t) {
                        log.error("未知异常", t);
                    } finally {
                        countDownLatch.countDown();
                    }
                });
            }
            //等待完成
            CountDownLatchUtils.await("定时启动游戏", countDownLatch, System.currentTimeMillis(), tableCacheList.size(), 60);
        } catch (Throwable t) {
            log.error("【开始游戏】异常", t);
        } finally {
            running.set(false);
        }
    }
}
