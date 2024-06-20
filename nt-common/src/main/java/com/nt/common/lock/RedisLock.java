package com.nt.common.lock;


import com.nt.common.enums.RedisLockTypeEnum;

public interface RedisLock {

    AutoReleaseLock tryLockAndWait(RedisLockTypeEnum lockType, Object lockKey, int waitSeconds, int expireSeconds);

    AutoReleaseLock tryLockAndWait(RedisLockTypeEnum lockType, Object lockKey);

}
