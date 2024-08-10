package com.nt.job;

import com.nt.common.constants.AppConstant;
import com.nt.common.enums.*;
import com.nt.components.Erc20Request;
import com.nt.model.bo.GatherUsdtChainOrderBO;
import com.nt.repository.admin.domain.AdminGatherOrderDO;
import com.nt.service.AdminGatherOrderService;
import com.nt.service.AppConfigService;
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
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

@Component
@Slf4j
@ConditionalOnProperty(name = "cds.schedule.enable", havingValue = "true")
public class GatherOrderJob {

    private final AtomicBoolean running = new AtomicBoolean(false);

    @Resource
    private AdminGatherOrderService gatherOrderService;

    @Resource
    private AppOrderService appOrderService;

    @Resource
    private TransactionTemplate transactionTemplate;

    @Resource
    private Erc20Request erc20Request;

    @Resource
    private AppConfigService appConfigService;

    /**
     * 每分钟执行一次
     */
    @Scheduled(fixedDelay = 60, initialDelay = 15, timeUnit = TimeUnit.SECONDS)
    @Async("cdsJobPool")
    public void doJob() {
        ThreadContext.put("logId", StringBizUtils.simpleUUID());
        if (!running.compareAndSet(false, true)) {
            log.warn("[Gather Order]pre task is processing, skip this task");
            return;
        }
        log.info("nt job log start -> class={}", this.getClass().getSimpleName());
        try {
            Work[] works = new Work[3];
            works[0] = this::doInit;
            works[1] = this::doTrxFeeSuccess;
            works[2] = this::doFeeSuccess;
            ParaUtils.work(600, works); //最多运行等待10分钟
        } catch (Throwable t) {
            log.error("[Gather Order]exception", t);
        } finally {
            running.set(false);
            log.info("nt job log end -> class={}", this.getClass().getSimpleName());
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
                BigDecimal fee = AppConstant.TRX_FEE;
                if (ProtocolTypeEnum.ERC.equalByCode(orderDO.getProtocol())) {
                    String contractAddr = appConfigService.getString(AppConfigType.ERC_USDT_ADDR);
                    //预估所需手续费
                    fee = erc20Request.ethEstimateGasOfETH(contractAddr, orderDO.getFromAddr(), orderDO.getToAddr());
                }
                //final
                BigDecimal finalFee = fee;
                transactionTemplate.executeWithoutResult(transactionStatus -> {
                    //创建链上订单,进行手续费转入,这里的 to 和 from 要反过来，因为是向用户的钱包转入手续费
                    appOrderService.createOrder(orderDO.getAdminUserId(), orderDO.getFromUserId(), orderDO.getFromUserId(),
                            OrderChainType.GATHER_USDT_FEE, orderDO.getToAddr(), orderDO.getFromAddr(),
                            orderBO, OrderChainStatusEnum.WAIT_SUBMIT, finalFee, BigDecimal.ZERO, ProtocolTypeEnum.byCode(orderDO.getProtocol()));
                    //更新交易状态
                    gatherOrderService.updateStatus(orderDO.getId(), GatherOrderStatusEnum.FEE_WAIT_SUBMIT);
                });
            } catch (Throwable t) {
                log.error("Gather -> gas fee submit exception , gatherOrderId=" + orderDO.getOrderId(), t);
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
                            OrderChainType.GATHER_USDT, orderDO.getFromAddr(), orderDO.getToAddr(),
                            orderBO, OrderChainStatusEnum.WAIT_SUBMIT, orderDO.getAmount(), BigDecimal.ZERO, ProtocolTypeEnum.byCode(orderDO.getProtocol()));
                    //更新交易状态
                    gatherOrderService.updateStatus(orderDO.getId(), GatherOrderStatusEnum.WAIT_SUBMIT);
                });
            } catch (Throwable t) {
                log.error("Gather -> order submit exception, gatherOrderId=" + orderDO.getOrderId(), t);
            }
        }
    }

    private void doTrxFeeSuccess() {
        List<AdminGatherOrderDO> orderList = gatherOrderService.listByStatus(GatherOrderStatusEnum.TRX_TRANS_SUCCESS);
        if (CollectionUtils.isEmpty(orderList)) {
            return;
        }
        for (AdminGatherOrderDO orderDO : orderList) {
            try {
                GatherUsdtChainOrderBO orderBO = new GatherUsdtChainOrderBO();
                orderBO.setGatherId(orderDO.getId());
                transactionTemplate.executeWithoutResult(transactionStatus -> {
                    //创建订单，将手续费转入到能量地址
                    appOrderService.createOrder(orderDO.getAdminUserId(), orderDO.getFromUserId(), orderDO.getFromUserId(),
                            OrderChainType.GATHER_USDT_ENERGY, orderDO.getFromAddr(), AppConstant.ENERGY_ADDR,
                            orderBO, OrderChainStatusEnum.WAIT_SUBMIT, AppConstant.ENERGY_FEE, BigDecimal.ZERO, ProtocolTypeEnum.byCode(orderDO.getProtocol()));
                    //更新交易状态
                    gatherOrderService.updateStatus(orderDO.getId(), GatherOrderStatusEnum.WAIT_SUBMIT_ENERGY);
                });
            } catch (Throwable t) {
                log.error("Gather -> order submit exception, gatherOrderId=" + orderDO.getOrderId(), t);
            }
        }
    }

}
