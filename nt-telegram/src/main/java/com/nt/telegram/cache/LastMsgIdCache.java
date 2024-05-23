package com.nt.telegram.cache;

import com.nt.common.cache.base.ObjectCache;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

/**
 * @Author Sword
 * @Date 2024/2/14
 * 如果用户点了返回首页，就把该清的给清掉
 **/
@Component
public class LastMsgIdCache extends ObjectCache<Integer> {
    @Override
    protected String prefix() {
        return "TG:CHAT:LAST:MSGID:";
    }

    @Override
    protected Long timeout() {
        return 60L * 60 * 24;
    }

    @Override
    public Integer get(String key) {
        String value = valueOperations.get(getKey(key));
        return StringUtils.isNumeric(value) ? Integer.parseInt(value) : null;
    }

    @Override
    protected Integer fromJSON(String json, Class<Integer> clazz) {
        return Integer.parseInt(json);
    }
}
