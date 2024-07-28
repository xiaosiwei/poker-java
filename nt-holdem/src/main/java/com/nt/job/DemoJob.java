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

@Component
@Slf4j
public class DemoJob {

    /**
     * 10分钟执行一次，刷新汇率
     */
    @Scheduled(cron = "0/3 * * * * ?")
    public void doJob() {
        log.info("[DomoJOB]GO!!! haha, i am holdem server.......");
    }
}
