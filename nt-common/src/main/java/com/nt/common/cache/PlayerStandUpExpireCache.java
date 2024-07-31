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
public class PlayerStandUpExpireCache extends ObjectCache<Long> {


    @Override
    protected String prefix() {
        return "USER_STAND_UP_EXPIRE";
    }

    @Override
    protected Long timeout() {
        return 60L; //60秒有效期
    }

    public Long set(Long userId) {
        long expireMills = System.currentTimeMillis() + (timeout() * 1000);
        super.set(userId.toString(), expireMills);
        return expireMills;
    }


    public Long get(Long userId) {
        String value = valueOperations.get(getKey(userId.toString()));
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
