package com.nt.common.cache;

import com.nt.common.cache.base.ObjectCache;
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
    protected Long fromJSON(String json, Class<Long> clazz) {
        return Long.parseLong(json);
    }

}
