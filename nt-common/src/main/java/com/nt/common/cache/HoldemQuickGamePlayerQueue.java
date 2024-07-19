package com.nt.common.cache;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.ZSetOperations;
import org.springframework.stereotype.Component;

import java.util.Set;
import java.util.stream.Collectors;


@Component
public class HoldemQuickGamePlayerQueue {

    @Autowired
    protected ZSetOperations<String, String> zSetOperations;

    private void add(String queueKey, String key, double score) {
        zSetOperations.add(prefix().concat(queueKey), key, score);
    }

    private void del(String queueKey, String key) {
        zSetOperations.remove(prefix().concat(queueKey), key);
    }

    public void leave(String queueKey, Long userId) {
        this.del(queueKey, userId.toString());
    }

    public void joinQueue(String queueKey, Long userId) {
        this.add(queueKey, userId.toString(), System.currentTimeMillis());
    }

    public Set<Long> listPlayerIds(String queueKey, int n) {
        String key = prefix().concat(queueKey);
        Set<String> userIds = zSetOperations.range(key, 0, (n - 1));
        if (userIds != null && userIds.size() > 0) {
            return userIds.stream().map(Long::parseLong).collect(Collectors.toSet());
        }
        return null;
    }

    protected String prefix() {
        return "HOLDEM_QUICK_QUEUE:";
    }

}
