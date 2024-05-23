package com.nt.common.cache.base;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.ListOperations;
import org.springframework.data.redis.core.RedisTemplate;

import java.util.List;
import java.util.concurrent.TimeUnit;

public abstract class ListCache {

    protected abstract String prefix();

    protected abstract Long timeout();

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Autowired
    private ListOperations<String, Object> listOperations;

    public void addToList(String listName, Object element) {
        listOperations.rightPush(listName, element);
        if (null != timeout()) {
            redisTemplate.expire(listName, timeout(), TimeUnit.SECONDS);
        }
    }

    public List<Object> getList(String listName) {
        return listOperations.range(listName, 0, -1);
    }

    public Object popHeader(String listName) {
        return listOperations.leftPop(listName);
    }

    public Object popTail(String listName) {
        return listOperations.rightPop(listName);
    }

    public void deleteList(String listName) {
        redisTemplate.delete(listName);
    }

    public Long size(String listName) {
        return listOperations.size(listName);
    }
}