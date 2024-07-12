package com.nt.common.lock.impl;

import com.nt.common.enums.RedisLockTypeEnum;
import com.nt.common.lock.AutoReleaseLock;
import com.nt.common.lock.RedisLock;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

@Slf4j
@Component
public class RedisLockImpl implements RedisLock {

    @Autowired
    private RedissonClient redissonClient;

    @Override
    public AutoReleaseLock tryLockAndWait(RedisLockTypeEnum lockType, Object lockKey, int waitSeconds, int expireSeconds) {
        String key = getKey(lockType, lockKey == null ? "NULL" : lockKey.toString());
        log.info("[wait lock]，type={}, key={}", lockType, key);
        RLock lock = redissonClient.getLock(key);
        try {
            if (lock.tryLock(waitSeconds, expireSeconds, TimeUnit.SECONDS)) {
                log.info("[get lock]，lock success， type={}, key={}", lockType, key);
                return AutoReleaseLock.success(lock);
            } else {
                log.info("[get lock]，lock fail， type={}, key={}", lockType, key);
                return AutoReleaseLock.fail(lock);
            }
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }

    }

    @Override
    public AutoReleaseLock tryLockAndWait(RedisLockTypeEnum lockType, Object lockKey) {
        return this.tryLockAndWait(lockType, lockKey, 5, 10);
    }

    private String getKey(RedisLockTypeEnum lockType, String lockKey) {
        return String.format(lockType.getKey(), lockKey);
    }
}
