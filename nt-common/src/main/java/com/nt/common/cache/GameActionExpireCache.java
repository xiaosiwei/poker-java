package com.nt.common.cache;

import com.nt.common.cache.base.ObjectCache;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

/**
 * @Author tutu
 * @Date 2024/6/21
 **/
@Component
@Slf4j
public class GameActionExpireCache extends ObjectCache<Integer> {

    @Override
    protected String prefix() {
        return "GAME_ACTION_EXPIRE";
    }

    @Override
    protected Long timeout() {
        return 10L; //10秒有效期
    }

    public void set(String key, Integer value, Long timeout) {
        valueOperations.set(getKey(key), super.toJSON(value));
        if (null != timeout) {
            redisTemplate.expire(getKey(key), timeout, TimeUnit.SECONDS);
        }
    }


    @Override
    public Integer get(String key) {
        String value = valueOperations.get(getKey(key));
        return !StringUtils.isNumeric(value) ? null : fromJSON(value, supportClazz);
    }

    @Override
    protected Integer fromJSON(String json, Class<Integer> clazz) {
        return Integer.parseInt(json);
    }

    public String getPrefixKey() {
        return prefix().concat(":");
    }

    public boolean fromThisCache(String key) {
        return key != null && key.startsWith(getPrefixKey());
    }

}
