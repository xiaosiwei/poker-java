package com.nt.common.cache;

import com.nt.common.cache.base.HashCache;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;


@Component
public class UserTableCache extends HashCache<Long> {
    @Override
    protected String prefix() {
        return "GAME:PLAYER:TABLE";
    }

    @Override
    protected Long timeout() {
        return 24 * 60 * 60 * 1000L; //24小时有效期
    }

    @Override
    protected String toJSON(Object object) {
        return null == object ? null : object.toString();
    }

    @Override
    protected Long fromJSON(String json, Class<Long> clazz) {
       return StringUtils.isBlank(json) ? null : Long.parseLong(json);
    }

    public void bind(Long userId, Long tableId) {
        this.put(userId.toString(), tableId);
    }

    public Long get(Long userId) {
        return super.get(userId.toString());
    }

    public void unbind(Long userId, Long tableId) {
        Long bindTableId = this.get(userId.toString());
        if (bindTableId.compareTo(tableId) == 0) {
            this.remove(userId.toString(), tableId);
        }
    }
}
