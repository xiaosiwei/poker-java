package com.nt.common.cache;

import com.nt.common.cache.base.ObjectCache;
import org.apache.commons.lang3.StringUtils;
import org.redisson.api.RBucket;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;


@Component
public class WalletWithdrawTimesCache extends ObjectCache<Integer> {
    @Override
    protected String prefix() {
        //日期为key
        return "TG:WITHDRAW:TIMES:".concat(LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
    }

    @Override
    protected Long timeout() {
        return 48 * 60 * 60 * 1000L; //缓存48小时
    }

    @Override
    public Integer get(String key) {
        RBucket<String> bucket = redissonClient.getBucket(getKey(key));
        String value = bucket.get();
        return StringUtils.isNumeric(value) ? Integer.parseInt(value) : 0;
    }

    @Override
    protected Integer fromJSON(String json, Class<Integer> clazz) {
        return Integer.parseInt(json);
    }

}
