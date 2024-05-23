package com.nt.utils;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.LinkedBlockingDeque;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

public abstract class AsyncUtils {

    private static final Logger logger = LoggerFactory.getLogger(AsyncUtils.class);

    private static final ExecutorService executorService = new ThreadPoolExecutor(20, 20, 60L, TimeUnit.SECONDS, new LinkedBlockingDeque<>(1024));

    /**
     * 异步执行任务
     *
     * @param task 任务
     */
    public static void execute(Task task) {
        executorService.execute(() -> {
            try {
                task.doTask();
            } catch (Exception e) {
                logger.error("[task execute error]", e);
            }
        });
    }

    public interface Task {
        void doTask();
    }

}
