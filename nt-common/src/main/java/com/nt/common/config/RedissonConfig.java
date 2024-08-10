package com.nt.common.config;

import org.apache.commons.lang3.StringUtils;
import org.redisson.Redisson;
import org.redisson.api.RedissonClient;
import org.redisson.codec.Kryo5Codec;
import org.redisson.config.Config;
import org.redisson.config.SingleServerConfig;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RedissonConfig {

    @Value("${spring.redis.host}")
    private String host;

    @Value("${spring.redis.port}")
    private String port;

    @Value("${spring.redis.password}")
    private String password;

    @Value("${spring.redis.database}")
    private Integer redisDBNo;

    @Bean
    public RedissonClient getRedisson() {
        Config config = new Config();
        config.setCodec(new Kryo5Codec(false));
        //单机模式
        SingleServerConfig singleServerConfig = config.useSingleServer();
        singleServerConfig.setAddress("redis://" + host + ":" + port)
                .setConnectionPoolSize(32)
                .setDatabase(redisDBNo)
                .setSubscriptionConnectionPoolSize(20)
                .setConnectionMinimumIdleSize(5)
                .setConnectTimeout(5000)
                .setIdleConnectionTimeout(5000)
                .setTimeout(3000);
        if (StringUtils.isNotBlank(password)) {
            singleServerConfig.setPassword(password);
        }
        return Redisson.create(config);
    }
}
