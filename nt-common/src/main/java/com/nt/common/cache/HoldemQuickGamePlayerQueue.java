package com.nt.common.cache;

import com.nt.common.cache.base.ZSetCache;
import org.springframework.stereotype.Component;

/**
 * @Author tutu
 * @Date 2024/6/21
 **/
@Component
public class HoldemQuickGamePlayerQueue extends ZSetCache {

    @Override
    protected Long timeout() {
        return null;
    }

    @Override
    protected String prefix() {
        return "QUICK:GAME:PLAYER:QUEUE";
    }

}
