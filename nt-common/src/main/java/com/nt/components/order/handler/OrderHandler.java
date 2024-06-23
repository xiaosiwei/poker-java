package com.nt.components.order.handler;

import com.nt.common.enums.*;
import com.nt.components.Erc20Request;
import com.nt.components.TronRequest;
import com.nt.repository.chain.domain.ChainUserWalletDO;
import com.nt.repository.wallet.domain.AppOrderChainDO;
import com.nt.service.AppConfigService;
import com.nt.service.AppOrderService;
import com.nt.service.ChainUserWalletService;
import com.nt.utils.StringBizUtils;
import org.apache.logging.log4j.ThreadContext;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.List;

/**
 * @Author tutu
 * @Date 2024/2/12
 **/
public abstract class OrderHandler {

    @Resource
    protected AppOrderService appOrderService;

    @Resource
    protected ChainUserWalletService chainUserWalletService;

    @Resource
    protected TronRequest tronRequest;

    @Resource
    protected Erc20Request erc20Request;

    @Resource
    protected AppConfigService appConfigService;

    /**
     * 执行提交订单，仅处理订单状态为：待提交
     */
    protected abstract boolean doSubmit(AppOrderChainDO orderChainDO);

    /**
     * 执行初始化订单，仅处理订单状态为：待确认状态
     */
    protected abstract OrderChainStatusEnum checkOrder(AppOrderChainDO orderChainDO);

    /**
     * 区块订单执行失败时触发
     */
    protected abstract void afterFail(AppOrderChainDO orderChainDO);

    /**
     * 区块订单执行成功时触发
     */
    protected abstract void afterSuccess(AppOrderChainDO orderChainDO);

    /**
     * 支持的订单类型
     *
     * @return
     */
    public abstract List<OrderChainType> support();

    @Transactional(rollbackFor = Throwable.class)
    public void doOrder(AppOrderChainDO orderChainDO) {
        ThreadContext.put("logId", StringBizUtils.simpleUUID());
        if (OrderChainStatusEnum.WAIT_SUBMIT.getCode().equals(orderChainDO.getStatus())) {
            this.doSubmit(orderChainDO);
            return;
        }
        if (OrderChainStatusEnum.WAIT_CONFIRM.getCode().equals(orderChainDO.getStatus())) {
            OrderChainStatusEnum statusEnum = this.checkOrder(orderChainDO);
            if (null == statusEnum) {
                return;
            }
            if (OrderChainStatusEnum.SUCCESS.equals(statusEnum)) {
                this.afterSuccess(orderChainDO);
            } else {
                this.afterFail(orderChainDO);
            }
            appOrderService.updateStatus(orderChainDO.getOrderNo(), null, statusEnum);
        }
    }

}
