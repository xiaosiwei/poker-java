package com.nt.common.config;

import com.obs.services.ObsClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class HuaweiConfig {
    @Value("${huawei.ak}")
    private String ak;
    @Value("${huawei.sk}")
    private String sk;
    @Value("${huawei.endPoint}")
    private String endPoint;


    @Bean
    public ObsClient obsClient() {
        return new ObsClient(ak, sk,endPoint);
    }
}
