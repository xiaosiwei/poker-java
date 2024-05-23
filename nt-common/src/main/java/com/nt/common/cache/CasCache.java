package com.nt.common.cache;

import com.nt.common.cache.base.ObjectCache;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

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
    public Long get(String key) {
        String value = valueOperations.get(getKey(key));
        return StringUtils.isNumeric(value) ? Long.parseLong(value) : 0;
    }

    @Override
    protected Long fromJSON(String json, Class<Long> clazz) {
        return Long.valueOf(json);
    }

    public Long increaseAndGet(String key, Integer num){
        return valueOperations.increment(super.getKey(key), num);
    }

    public Long increaseAndGet(String key, Integer num, Long timeout){
        Long value = valueOperations.increment(super.getKey(key), num);
        redisTemplate.expire(super.getKey(key), timeout, TimeUnit.SECONDS);
        return value;
    }
}
