package com.nt.common.cache;

import com.nt.common.cache.base.ObjectCache;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.redisson.api.RBucket;
import org.springframework.stereotype.Component;

import java.time.Duration;

/**
 * @Author tutu
 * @Date 2024/6/21
 **/
@Component
@Slf4j
public class GameActionExpireCache extends ObjectCache<Long> {

    @Override
    protected String prefix() {
        return "GAME_ACTION_EXPIRE";
    }

    @Override
    protected Long timeout() {
        return 30L;
    }

    public void set(String key, Long value, Long timeout) {
        RBucket<String> bucket = redissonClient.getBucket(getKey(key));
        bucket.set(super.toJSON(value), Duration.ofSeconds(timeout));
    }


    @Override
    public Long get(String key) {
        RBucket<String> bucket = redissonClient.getBucket(getKey(key));
        String value = bucket.get();
        return !StringUtils.isNumeric(value) ? null : fromJSON(value, supportClazz);
    }

    @Override
    protected Long fromJSON(String json, Class<Long> clazz) {
        return Long.parseLong(json);
    }

    public String getPrefixKey() {
        return prefix().concat(":");
    }

    public boolean fromThisCache(String key) {
        return key != null && key.startsWith(getPrefixKey());
    }

}
