package com.nt.common.cache.base;

import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

public abstract class ObjectCache<V> extends BaseCache<V> {

    @Autowired
    protected RedisTemplate<String, Object> redisTemplate;

    @Autowired
    protected ValueOperations<String, String> valueOperations;

    protected String prefix() {
        return this.getClass().getSimpleName().toUpperCase();
    }

    protected abstract Long timeout();

    public void set(String key, V value) {
        valueOperations.set(getKey(key), super.toJSON(value));
        if (null != timeout()) {
            redisTemplate.expire(getKey(key), timeout(), TimeUnit.SECONDS);
        }
    }

    public List<String> keys() {
        Set<String> keyList = redisTemplate.keys(prefix() + "*");
        return CollectionUtils.isEmpty(keyList) ? new ArrayList<>() : new ArrayList<>(keyList);
    }

    public void remove(String... keys) {
        List<String> keyList = Arrays.stream(keys).map(this::getKey).collect(Collectors.toList());
        redisTemplate.delete(keyList);
    }

    public V get(String key) {
        String value = valueOperations.get(getKey(key));
        if (null != timeout()) {
            redisTemplate.expire(getKey(key), timeout(), TimeUnit.SECONDS);
        }
        return StringUtils.isBlank(value) ? null : fromJSON(value, supportClazz);
    }

    protected String getKey(String key) {
        return prefix().concat(":").concat(null == key ? "null" : key);
    }

}
