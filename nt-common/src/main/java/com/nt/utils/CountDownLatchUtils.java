package com.nt.utils;

import lombok.extern.slf4j.Slf4j;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;


@Slf4j
public class CountDownLatchUtils {

    public static boolean await(String task, CountDownLatch countDownLatch, long begin, Integer dataSize, Integer timeoutSeconds) {
        try {
            if (!countDownLatch.await(timeoutSeconds, TimeUnit.SECONDS)) {
                log.warn(task + "，wait timeout，taskNum={}，please check!!!", dataSize, countDownLatch.getCount());
                return false;
            } else {
                log.info(task + "，wait success，taskNum={}, time={}", dataSize, System.currentTimeMillis() - begin);
                return true;
            }
        }catch (Throwable t) {
            log.error(task + "，exception", t);
            return false;
        }
    }

}
