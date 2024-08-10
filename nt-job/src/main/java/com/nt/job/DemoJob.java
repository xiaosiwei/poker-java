package com.nt.job;

import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;


@Component
@Slf4j
//@ConditionalOnProperty(name = "cds.schedule.enable", havingValue = "true")
public class DemoJob {

    /**
     * 每2秒执行一次，轮询日志
     */
    @Scheduled(fixedDelay = 1, initialDelay = 1, timeUnit = TimeUnit.SECONDS)
    @Async("cdsJobPool")
    public void doChainLog() {
        log.info("Demo job run1..........");
    }

    @Scheduled(fixedDelay = 1, initialDelay = 1, timeUnit = TimeUnit.SECONDS)
    @Async("cdsJobPool")
    public void doChainLog2() {
        log.info("Demo job run2..........");
    }

    @Scheduled(fixedDelay = 1, initialDelay = 1, timeUnit = TimeUnit.SECONDS)
    @Async("cdsJobPool")
    public void doChainLog3() {
        log.info("Demo job run3..........");
    }

}
