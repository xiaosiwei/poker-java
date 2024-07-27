package com.nt.common.cache;

import com.nt.common.cache.base.HashCache;
import com.nt.model.bo.UserPingBO;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;


@Component
public class UserPingCache extends HashCache<UserPingBO> {


    @Override
    protected String prefix() {
        return "PLAYER_PING";
    }

    @Override
    protected Long timeout() {
        return null;
    }

    public void addPing(Long userId) {
        UserPingBO pingBO = new UserPingBO();
        pingBO.setPingMills(System.currentTimeMillis());
        pingBO.setUserId(userId);
        super.put(userId.toString(), pingBO);
    }

    public UserPingBO getPing(Long userId) {
        return super.get(userId.toString());
    }

    public List<UserPingBO> listPing(List<Long> userIds) {
        if (CollectionUtils.isEmpty(userIds)) {
            return new ArrayList<>();
        }
        List<String> keys = userIds.stream().map(String::valueOf).collect(Collectors.toList());
        return multiGet(keys);
    }

}
