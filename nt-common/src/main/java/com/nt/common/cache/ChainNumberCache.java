package com.nt.common.cache;

import com.nt.common.cache.base.ObjectCache;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;


@Component
public class ChainNumberCache extends ObjectCache<Long> {
    @Override
    protected String prefix() {
        return "BLOCK_SYNC_OFFSET";
    }

    @Override
    protected Long timeout() {
        return null;
    }

    @Override
    public Long get(String key) {
        String value = valueOperations.get(getKey(key));
        return StringUtils.isNumeric(value) ? Long.parseLong(value) : null;
    }

    @Override
    protected Long fromJSON(String json, Class<Long> clazz) {
        return Long.parseLong(json);
    }

}
