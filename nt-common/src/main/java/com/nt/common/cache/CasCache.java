package com.nt.common.cache;

import com.nt.common.cache.base.ObjectCache;
import org.redisson.api.RAtomicLong;
import org.springframework.stereotype.Component;

/**
 * 用来生成唯一自增key
 */
@Component
public class CasCache extends ObjectCache<Long> {
    @Override
    protected String prefix() {
        return "CAS_CACHE";
    }

    @Override
    protected Long timeout() {
        return null;
    }

    @Override
    public void set(String key, Long value) {
        RAtomicLong atomicLong = redissonClient.getAtomicLong(getKey(key));
        atomicLong.set(value);
    }

    @Override
    public Long get(String key) {
        RAtomicLong atomicLong = redissonClient.getAtomicLong(getKey(key));
        return atomicLong.get();
    }

    @Override
    protected Long fromJSON(String json, Class<Long> clazz) {
        return Long.valueOf(json);
    }

    public Long increaseAndGet(String key) {
        RAtomicLong atomicLong = redissonClient.getAtomicLong(getKey(key));
        return atomicLong.incrementAndGet();
    }
}
