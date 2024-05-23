package com.nt.common.config;

import com.nt.repository.user.domain.AppConfigDO;
import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.math.BigInteger;
import java.util.concurrent.TimeUnit;

@Configuration
public class LocalCacheConfig {

    @Bean("configCache")
    public Cache<String, AppConfigDO> cache() {
        return CacheBuilder.newBuilder()
                .maximumSize(200)
                .expireAfterWrite(10, TimeUnit.SECONDS)
                .build();
    }

    @Bean("gasPriceCache")
    public Cache<String, BigInteger> gasPriceCache() {
        return CacheBuilder.newBuilder()
                .maximumSize(1)
                .expireAfterWrite(5, TimeUnit.MINUTES)
                .build();
    }

    @Bean("idempotenceCache")
    public Cache<Long, Integer> idempotenceCache() {
        return CacheBuilder.newBuilder()
                .maximumSize(5000)
                .expireAfterWrite(60, TimeUnit.MINUTES)
                .build();
    }

}
