package com.nt.job.game;

import com.alibaba.fastjson2.JSON;
import com.nt.common.cache.HoldemPlayerReadyCache;
import com.nt.common.enums.RedisLockTypeEnum;
import com.nt.common.enums.game.TableStatus;
import com.nt.common.enums.game.holdem.TableType;
import com.nt.common.lock.AutoReleaseLock;
import com.nt.common.lock.RedisLock;
import com.nt.helper.TableHelper;
import com.nt.model.dto.HoldemPlayerReadyDTO;
import com.nt.repository.game.TableRepository;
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
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicBoolean;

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
            log.warn("[Log sync]pre task is processing, skip this task");
            return;
        }

        try {
            List<HoldemPlayerReadyDTO> tableCacheList = playerReadyCache.values();
            if (CollectionUtils.isEmpty(tableCacheList)) {
                return;
            }
            CountDownLatch countDownLatch = new CountDownLatch(tableCacheList.size());
            Long cur = System.currentTimeMillis();
            for (HoldemPlayerReadyDTO readyDTO : tableCacheList) {
                log.info("auto start game，begin check data, cur={}, readyDTO={}", cur, JSON.toJSONString(readyDTO));
                // 只有游戏超过5秒 && ready 人数大于2才能开始
                if (cur.compareTo(readyDTO.getBeginMatchMills() + 5000) < 0 || readyDTO.getPlayerIds().size() < 2) {
                    this.tryClearCache(readyDTO);
                    countDownLatch.countDown();
                    continue;
                }
                if (!tableHelper.checkTable(tableRepository.getById(readyDTO.getTableId()))) {
                    countDownLatch.countDown();
                    continue;
                }
                AsyncUtils.execute(() -> {
                    log.info("auto start game，prepare to start, readyDTO={}", JSON.toJSONString(readyDTO));
                    try (AutoReleaseLock tableLock = redisLock.tryLockAndWait(RedisLockTypeEnum.TABLE_ID, readyDTO.getTableId())) {
                        if (!tableLock.getSuccess()) {
                            log.warn("auto start game，lock fail, tableId={}", readyDTO.getTableId());
                            return;
                        }
                        TableDO tableDO = tableRepository.getById(readyDTO.getTableId());
                        //开始游戏
                        tableHelper.startGame(tableDO, readyDTO);
                    } catch (Throwable t) {
                        log.error("unknow exception", t);
                    } finally {
                        countDownLatch.countDown();
                    }
                });
            }
            //等待完成
            CountDownLatchUtils.await("auto start game", countDownLatch, System.currentTimeMillis(), tableCacheList.size(), 60);
        } catch (Throwable t) {
            log.error("[auto start game]exception", t);
        } finally {
            running.set(false);
        }
    }

    private void tryClearCache(HoldemPlayerReadyDTO readyDTO) {
        if (CollectionUtils.isNotEmpty(readyDTO.getPlayerIds())) {
            return;
        }

        try (AutoReleaseLock tableLock = redisLock.tryLockAndWait(RedisLockTypeEnum.TABLE_ID, readyDTO.getTableId())) {
            if (!tableLock.getSuccess()) {
                log.warn("auto start game -> clear empty cache，lock fail, tableId={}", readyDTO.getTableId());
                return;
            }
            readyDTO = playerReadyCache.get(readyDTO.getTableId().toString());
            if (null != readyDTO && CollectionUtils.isEmpty(readyDTO.getPlayerIds())) {
                log.warn("auto start game -> table ready cache exist, but player is empty, clear it , tableId={}", readyDTO.getTableId());
                playerReadyCache.remove(readyDTO.getTableId());
            }
        } catch (Throwable t) {
            log.error("unknow exception", t);
        }
    }


}
