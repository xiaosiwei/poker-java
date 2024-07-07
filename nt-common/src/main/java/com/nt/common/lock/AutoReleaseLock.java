package com.nt.common.lock;

import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RLock;

/**
 * @Author peng.tu
 * @Date 2023/7/18
 **/
@Data
@Slf4j
public class AutoReleaseLock implements AutoCloseable {

    private RLock lock;

    private Boolean success;

    private long beginMills;

    public static AutoReleaseLock fail(RLock lock) {
        return new AutoReleaseLock(lock, false);
    }

    public static AutoReleaseLock success(RLock key) {
        return new AutoReleaseLock(key, true);
    }

    public AutoReleaseLock(RLock lock, Boolean success) {
        this.lock = lock;
        this.success = success;
        this.beginMills = System.currentTimeMillis();
    }

    @Override
    public void close() throws Exception {
        try {
            if (null != lock) {
                if (lock.isHeldByCurrentThread()) {
                    lock.unlock();
                    log.info("自动释放锁，key={}, 持有锁时长:{}", lock.getName(), System.currentTimeMillis() - this.beginMills);
                }
            }
        } catch (Throwable t) {
            log.error("释放锁失败，当前KEY=" + lock.getName(), t);
        }
    }
}
