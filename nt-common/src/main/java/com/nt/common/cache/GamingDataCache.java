package com.nt.common.cache;

import com.nt.common.cache.base.HashCache;
import com.nt.model.bo.game.ActionHandlerBO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 存储用户观战信息
 */
@Slf4j
@Component
public class GamingDataCache extends HashCache<ActionHandlerBO> {

    @Override
    protected String prefix() {
        return "GAMING:DATA";
    }

    @Override
    protected Long timeout() {
        return 24 * 60 * 60 * 1000L; //24小时有效期
    }

}
