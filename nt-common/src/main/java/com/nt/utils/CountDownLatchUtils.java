package com.nt.utils;

import lombok.extern.slf4j.Slf4j;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;


@Slf4j
public class CountDownLatchUtils {

    public static boolean await(String task, CountDownLatch countDownLatch, long begin, Integer dataSize, Integer timeoutSeconds) {
        try {
            if (!countDownLatch.await(timeoutSeconds, TimeUnit.SECONDS)) {
                log.warn(task + "，等待失败，当前任务数量={}, 等待时间超过15秒，请确认!!!", dataSize, countDownLatch.getCount());
                return false;
            } else {
                log.info(task + "，等待完成，当前任务数量={}, 等待时间={}", dataSize, System.currentTimeMillis() - begin);
                return true;
            }
        }catch (Throwable t) {
            log.error(task + "，等待异常", t);
            return false;
        }
    }

}
