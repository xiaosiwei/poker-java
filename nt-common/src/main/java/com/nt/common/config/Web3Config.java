package com.nt.common.config;

import okhttp3.OkHttpClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.web3j.protocol.Web3j;
import org.web3j.protocol.http.HttpService;

/**
 * @Author tutu
 * @Date 2024/2/4
 **/
@Configuration
public class Web3Config {

    @Value("${chain.endpoint}")
    private String endpoint;


    @Bean
    public Web3j web3j(OkHttpClient okHttpClient) {
        return Web3j.build(new HttpService(endpoint, okHttpClient));
    }


}
