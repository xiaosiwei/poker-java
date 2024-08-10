package com.nt.job;

import com.nt.common.enums.OrderChainType;
import com.nt.components.order.handler.OrderHandler;
import com.nt.model.bo.OrderChainBO;
import com.nt.repository.wallet.domain.ChainChainOrderDO;
import com.nt.service.AppOrderService;
import com.nt.utils.CountDownLatchUtils;
import com.nt.utils.JobAsyncUtils;
import com.nt.utils.StringBizUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.logging.log4j.ThreadContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

@Component
@Slf4j
@ConditionalOnProperty(name = "cds.schedule.enable", havingValue = "true")
public class OrderJob {

    @Autowired
    private List<OrderHandler> handlerList;

    private Map<OrderChainType, OrderHandler> handlerMap;

    private final AtomicBoolean running = new AtomicBoolean(false);

    @Resource
    private AppOrderService appOrderService;

    /**
     * 每秒执行一次
     */
    @Scheduled(fixedDelay = 2, initialDelay = 4, timeUnit = TimeUnit.SECONDS)
    @Async("cdsJobPool")
    public void doJob() {
        ThreadContext.put("logId", StringBizUtils.simpleUUID());
        if (!running.compareAndSet(false, true)) {
            log.warn("[hand orde] pre task is processing, skip this task");
            return;
        }
        log.info("nt job log start -> class={}", this.getClass().getSimpleName());
        try {
            List<OrderChainBO> orderChainBOList = appOrderService.getMinProcessingId();
            if (CollectionUtils.isEmpty(orderChainBOList)) {
                return;
            }

            long begin = System.currentTimeMillis();

            CountDownLatch countDownLatch = new CountDownLatch(orderChainBOList.size());
            Semaphore semaphore = new Semaphore(3);

            for (OrderChainBO orderBO : orderChainBOList) {
                semaphore.acquire();
                JobAsyncUtils.execute(() -> {
                    try {
                        ChainChainOrderDO orderChainDO = appOrderService.getById(orderBO.getId());
                        this.getHandler(OrderChainType.byCode(orderChainDO.getOrderType())).doOrder(orderChainDO);
                    } finally {
                        semaphore.release();
                        countDownLatch.countDown();
                    }
                });
            }
            //等待任务完成，最多等待300S
            CountDownLatchUtils.await("等待订单逻辑处理完成", countDownLatch, begin, orderChainBOList.size(), 300);
        } catch (Throwable t) {
            log.error("[hand orde] exception", t);
        } finally {
            running.set(false);
            log.info("nt job log end -> class={}", this.getClass().getSimpleName());
        }
    }

    private OrderHandler getHandler(OrderChainType orderChainType) {
        if (null == handlerMap) {
            synchronized (OrderJob.class) {
                if (null == handlerMap) {
                    handlerMap = new HashMap<>();
                    for (OrderHandler orderHandler : handlerList) {
                        for (OrderChainType chainType : orderHandler.support()) {
                            handlerMap.put(chainType, orderHandler);
                        }
                    }
                }
            }
        }
        OrderHandler orderHandler = handlerMap.get(orderChainType);
        if (null == orderHandler) {
            throw new RuntimeException("unknow handler:" + orderChainType);
        }
        return orderHandler;
    }
}
