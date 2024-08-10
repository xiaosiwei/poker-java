package com.nt.utils;

import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.ThreadContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.LinkedBlockingDeque;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

public abstract class JobAsyncUtils {

    private static final Logger logger = LoggerFactory.getLogger(JobAsyncUtils.class);

    private static final ExecutorService executorService = new ThreadPoolExecutor(10, 50, 60L, TimeUnit.SECONDS, new LinkedBlockingDeque<>(1024));

    /**
     * 异步执行任务
     *
     * @param task 任务
     */
    public static void execute(Task task) {
        String requestId = RequestContext.getRequestId();
        executorService.execute(() -> {
            try {
                String logId = ThreadContext.get("logId");
                if (StringUtils.isBlank(logId)) {
                    logId = StringUtils.isBlank(requestId) ? RandomCodeUtils.genCode(20) : requestId;
                }
                ThreadContext.put("logId", logId);
                task.doTask();
            } catch (Exception e) {
                logger.error("[task execute error]", e);
            } finally {
                ThreadContext.remove("logId");
            }
        });
    }

    public interface Task {
        void doTask();
    }

}
