package com.nt.job;

import com.nt.common.enums.GatherOrderStatusEnum;
import com.nt.common.enums.OrderChainStatusEnum;
import com.nt.common.enums.OrderChainType;
import com.nt.common.enums.ProtocolTypeEnum;
import com.nt.model.bo.GatherUsdtChainOrderBO;
import com.nt.repository.admin.domain.AdminGatherOrderDO;
import com.nt.service.AdminGatherOrderService;
import com.nt.service.AppOrderService;
import com.nt.utils.CountDownLatchUtils;
import com.nt.utils.ParaUtils;
import com.nt.utils.StringBizUtils;
import com.nt.utils.Work;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.logging.log4j.ThreadContext;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionTemplate;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

@Component
@Slf4j
@ConditionalOnProperty(name = "cds.schedule.enable", havingValue = "true")
public class GatherOrderJob {

    private static final BigDecimal ERC20_FEE = BigDecimal.valueOf(0.0005); //默认手续费定为0.0005 ETH 约$2

    private static final BigDecimal TRC20_ENERGY = BigDecimal.valueOf(40000); //默认能量数量

    private final AtomicBoolean running = new AtomicBoolean(false);

    @Resource
    private AdminGatherOrderService gatherOrderService;

    @Resource
    private AppOrderService appOrderService;

    @Resource
    private TransactionTemplate transactionTemplate;

    /**
     * 每分钟执行一次
     */
    @Scheduled(cron = "0 0/1 * * * ?")
    @Async("cdsJobPool")
    public void doJob() {
        ThreadContext.put("logId", StringBizUtils.simpleUUID());
        if (!running.compareAndSet(false, true)) {
            log.warn("【Gather Order】上一个任务正在执行中, 本次调度直接忽略");
            return;
        }
        try {
            Work[] works = new Work[2];
            works[0] = this::doInit;
            works[1] = this::doFeeSuccess;
            ParaUtils.work(60, works); //最多运行等待60秒
        } catch (Throwable t) {
            log.error("【Gather Order】处理异常", t);
        } finally {
            running.set(false);
        }
    }

    private void doInit() {
        List<AdminGatherOrderDO> orderList = gatherOrderService.listByStatus(GatherOrderStatusEnum.INIT);
        if (CollectionUtils.isEmpty(orderList)) {
            return;
        }
        for (AdminGatherOrderDO orderDO : orderList) {
            try {
                GatherUsdtChainOrderBO orderBO = new GatherUsdtChainOrderBO();
                orderBO.setGatherId(orderDO.getId());
                BigDecimal fee = ProtocolTypeEnum.ERC.equalByCode(orderDO.getProtocol()) ? ERC20_FEE : TRC20_ENERGY;
                transactionTemplate.executeWithoutResult(transactionStatus -> {
                    //创建链上订单,进行手续费转入
                    appOrderService.createOrder(orderDO.getAdminUserId(), orderDO.getFromUserId(), orderDO.getFromUserId(),
                            OrderChainType.GATHER_USDT_FEE, orderDO.getFromAddr(), orderDO.getToAddr(),
                            orderBO, OrderChainStatusEnum.WAIT_SUBMIT, fee, BigDecimal.ZERO, ProtocolTypeEnum.byCode(orderDO.getProtocol()));
                    //更新交易状态
                    gatherOrderService.updateStatus(orderDO.getId(), GatherOrderStatusEnum.FEE_WAIT_SUBMIT);
                });
            } catch (Throwable t) {
                log.error("Gather -> 手续费交易提交异常, gatherOrderId=" + orderDO.getOrderId(), t);
            }
        }
    }

    private void doFeeSuccess() {
        List<AdminGatherOrderDO> orderList = gatherOrderService.listByStatus(GatherOrderStatusEnum.FEE_SUCCESS);
        if (CollectionUtils.isEmpty(orderList)) {
            return;
        }
        for (AdminGatherOrderDO orderDO : orderList) {
            try {
                GatherUsdtChainOrderBO orderBO = new GatherUsdtChainOrderBO();
                orderBO.setGatherId(orderDO.getId());
                transactionTemplate.executeWithoutResult(transactionStatus -> {
                    //创建链上订单,将目标用户地址的金额转入归集地址
                    //创建链上订单,进行手续费转入
                    appOrderService.createOrder(orderDO.getAdminUserId(), orderDO.getFromUserId(), orderDO.getFromUserId(),
                            OrderChainType.GATHER_USDT_FEE, orderDO.getFromAddr(), orderDO.getToAddr(),
                            orderBO, OrderChainStatusEnum.WAIT_SUBMIT, orderDO.getAmount(), BigDecimal.ZERO, ProtocolTypeEnum.byCode(orderDO.getProtocol()));
                    //更新交易状态
                    gatherOrderService.updateStatus(orderDO.getId(), GatherOrderStatusEnum.WAIT_SUBMIT);
                });
            } catch (Throwable t) {
                log.error("Gather -> 归集交易提交异常, gatherOrderId=" + orderDO.getOrderId(), t);
            }
        }
    }

}
