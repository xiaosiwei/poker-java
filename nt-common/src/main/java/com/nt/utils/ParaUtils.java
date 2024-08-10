package com.nt.utils;

import lombok.extern.slf4j.Slf4j;

import java.util.concurrent.CountDownLatch;

/**
 * @Author tutu
 * @Date 2024/4/28
 **/
@Slf4j
public class ParaUtils {

    public static void work(Integer waitSeconds, Work... works) {
        try {
            if (works.length == 1) {
                works[0].work();
            } else {
                CountDownLatch countDownLatch = new CountDownLatch(works.length);
                long begin = System.currentTimeMillis();
                for (Work work : works) {
                    JobAsyncUtils.execute(() -> {
                        try {
                            work.work();
                        } finally {
                            countDownLatch.countDown();
                        }
                    });
                }
                CountDownLatchUtils.await("para invoke", countDownLatch, begin, works.length, waitSeconds);
            }
        } catch (Exception e) {
            log.error("para invoke exception", e);
            throw new RuntimeException("para invoke exception");
        }
    }
}
