package com.nt.job;

import com.alibaba.fastjson2.JSONObject;
import com.nt.common.enums.AppConfigType;
import com.nt.service.AppConfigService;
import com.nt.utils.HttpUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

@Component
@Slf4j
@ConditionalOnProperty(name = "cds.schedule.enable", havingValue = "true")
public class CryptoJob {
    @Value("${currency.url}")
    private String currencyUrl;
    @Resource
    private AppConfigService appConfigService;


    /**
     * 10分钟执行一次，刷新汇率
     */
    @Scheduled(cron = "0 0/10 * * * ?")
    @Async("cdsJobPool")
    public void doJob() {
        log.info("【CryptoJob】Start!!!");
        String response = HttpUtil.doGet(currencyUrl, null, null);
        JSONObject jo = JSONObject.parseObject(response);
        BigDecimal rate = jo.getBigDecimal("CNY");
        appConfigService.setBigDecimal(AppConfigType.RATE_USDT_2_COIN, rate);
        log.info("【CryptoJob】Finish!!! Rate is {}.", rate);
    }
}
