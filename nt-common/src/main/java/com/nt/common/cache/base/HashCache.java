package com.nt.common.cache.base;

import com.alibaba.fastjson2.JSON;
import com.nt.model.dto.BaseHashCacheDTO;
import com.nt.utils.AsyncUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.HashOperations;

import java.util.*;
import java.util.stream.Collectors;

@Slf4j
public abstract class HashCache<V> extends BaseCache<V> {

    @Autowired
    private HashOperations<String, String, String> hashOperations;

    protected abstract String prefix();

    protected abstract Long timeout();


    public V get(String key) {
        String result = hashOperations.get(prefix(), key);
        if (StringUtils.isNotBlank(result)) {
            BaseHashCacheDTO cacheDTO = JSON.parseObject(result, BaseHashCacheDTO.class);
//            log.info("get auth info -> key = {}, data={}, cacheDTO={}", key, result, JSON.toJSONString(cacheDTO));
            if (cacheDTO.hasExpired() || StringUtils.isBlank(cacheDTO.getData())) {
                this.remove(key);
                return null;
            }
            return fromJSON(cacheDTO.getData(), supportClazz);
        }
        return null;
    }

    public List<V> multiGet(List<String> keys) {
        List<String> valueList = hashOperations.multiGet(prefix(), keys);
        if (CollectionUtils.isEmpty(valueList)) {
            return new ArrayList<>();
        } else {
            List<BaseHashCacheDTO> cacheList = valueList.stream()
                    .filter(Objects::nonNull)
                    .map(val -> JSON.parseObject(val, BaseHashCacheDTO.class)).collect(Collectors.toList());

            List<BaseHashCacheDTO> expireList = cacheList.stream()
                    .filter(BaseHashCacheDTO::hasExpired)
                    .filter(dto -> StringUtils.isBlank(dto.getData()))
                    .collect(Collectors.toList());

            if (CollectionUtils.isNotEmpty(expireList)) {
                this.remove(expireList.stream().map(BaseHashCacheDTO::getKey).toArray());
                cacheList.removeAll(expireList);
            }
            return CollectionUtils.isEmpty(cacheList) ? new ArrayList<>()
                    : cacheList.stream().map(dto -> super.fromJSON(dto.getData(), supportClazz)).collect(Collectors.toList());
        }
    }

    public void put(String key, V value) {
        if (null == value) {
            throw new IllegalArgumentException("value can not be null");
        }
        BaseHashCacheDTO hashCacheDTO = this.buildBaseHashCacheDTO(key, value);
        hashOperations.put(prefix(), key, JSON.toJSONString(hashCacheDTO));
    }

    public void putAll(Map<String, V> valueMap) {
        Map<String, String> strValueMap = new HashMap<>();
        valueMap.forEach((key, vale) -> {
            BaseHashCacheDTO cacheDTO = this.buildBaseHashCacheDTO(key, vale);
            strValueMap.put(key, super.toJSON(cacheDTO));
        });
        hashOperations.putAll(prefix(), strValueMap);
    }

    public void remove(Object... keys) {
        if (null == keys || keys.length < 1) {
            return;
        }
        hashOperations.delete(prefix(), keys);
    }

    public List<String> keys() {
        Set<String> keySet = hashOperations.keys(prefix());
        return new ArrayList<>(keySet);
    }

    public List<V> values() {
        List<String> valueList = hashOperations.values(prefix());
        if (CollectionUtils.isEmpty(valueList)) {
            return new ArrayList<>();
        } else {
            List<BaseHashCacheDTO> resList = valueList.stream().map(value -> JSON.parseObject(value, BaseHashCacheDTO.class))
                    .collect(Collectors.toList());
            return resList.stream().map(dto -> fromJSON(dto.getData(), supportClazz)).collect(Collectors.toList());
        }
    }

    public void clearExpireKey() {
        List<String> valueList = hashOperations.values(prefix());
        if (CollectionUtils.isNotEmpty(valueList)) {
            List<BaseHashCacheDTO> resList = valueList.stream().map(value -> JSON.parseObject(value, BaseHashCacheDTO.class))
                    .collect(Collectors.toList());
            List<String> expireKeys = new ArrayList<>();
            for (BaseHashCacheDTO cacheDTO : resList) {
                if (cacheDTO.hasExpired()) {
                    expireKeys.add(cacheDTO.getKey());
                }
            }
            this.remove(expireKeys.toArray());
        }
    }

    private BaseHashCacheDTO buildBaseHashCacheDTO(String key, V value) {
        BaseHashCacheDTO cacheDTO = new BaseHashCacheDTO();
        cacheDTO.setData(toJSON(value));
        cacheDTO.setKey(key);
        if (null != timeout() && !timeout().equals(-1L)) {
            cacheDTO.setExpireMills(System.currentTimeMillis() + timeout());
        }
        return cacheDTO;
    }


}
