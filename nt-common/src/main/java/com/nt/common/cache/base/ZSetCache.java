package com.nt.common.cache.base;

import com.nt.model.bo.RankBO;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.DefaultTypedTuple;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ZSetOperations;

import java.util.*;
import java.util.concurrent.TimeUnit;

/**
 * 公会排行榜
 */
public abstract class ZSetCache {

    @Autowired
    protected RedisTemplate<String, Object> redisTemplate;

    @Autowired
    protected ZSetOperations<String, String> zSetOperations;

    protected abstract Long timeout();

    protected String prefix() {
        return this.getClass().getSimpleName().toUpperCase();
    }

    public List<RankBO> topN(Integer n) {
        Set<ZSetOperations.TypedTuple<String>> topNSet = zSetOperations.reverseRangeWithScores(prefix(), 0, (n - 1));
        if (CollectionUtils.isEmpty(topNSet)) {
            return new ArrayList<>();
        }
        List<RankBO> rankBOList = new ArrayList<>();
        for (ZSetOperations.TypedTuple<String> typedTuple : topNSet) {
            rankBOList.add(new RankBO(typedTuple.getValue(), typedTuple.getScore()));
        }
        //根据分数倒序
        rankBOList.sort(Comparator.comparing(RankBO::getScore).reversed());
        return rankBOList;
    }

    public List<RankBO> range(long minScore, long maxScore) {
        Set<ZSetOperations.TypedTuple<String>> topNSet = zSetOperations.rangeByScoreWithScores(prefix(), minScore, maxScore);
        if (CollectionUtils.isEmpty(topNSet)) {
            return new ArrayList<>();
        }
        List<RankBO> rankBOList = new ArrayList<>();
        for (ZSetOperations.TypedTuple<String> typedTuple : topNSet) {
            rankBOList.add(new RankBO(typedTuple.getValue(), typedTuple.getScore()));
        }
        return rankBOList;
    }

    public void del(String... keys) {
        zSetOperations.remove(prefix(), keys);
    }



    public Double get(String key) {
        return zSetOperations.score(prefix(), key);
    }

    public void addBatch(Map<String, Double> valueMap) {
        Set<ZSetOperations.TypedTuple<String>> tuples = new HashSet<>();
        valueMap.forEach((key, val) -> {
            tuples.add(new DefaultTypedTuple<>(key, val));
        });
        zSetOperations.add(prefix(), tuples);
        if (null != timeout()) {
            redisTemplate.expire(prefix(), timeout(), TimeUnit.SECONDS);
        }
    }

    public void add(String key, double score) {
        zSetOperations.add(prefix(), key, score);
        if (null != timeout()) {
            redisTemplate.expire(prefix(), timeout(), TimeUnit.SECONDS);
        }
    }
}
