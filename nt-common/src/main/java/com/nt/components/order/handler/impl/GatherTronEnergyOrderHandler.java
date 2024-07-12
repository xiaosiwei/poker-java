package com.nt.components.order.handler.impl;

import com.alibaba.fastjson2.JSON;
import com.nt.common.enums.*;
import com.nt.components.order.handler.OrderHandler;
import com.nt.model.bo.GatherUsdtChainOrderBO;
import com.nt.repository.chain.ChainGatherWalletRepository;
import com.nt.repository.chain.domain.ChainUserWalletDO;
import com.nt.repository.wallet.domain.ChainChainOrderDO;
import com.nt.service.AdminGatherOrderService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.tron.trident.proto.Response;

import javax.annotation.Resource;
import java.util.List;

/**
 * @Author tutu
 * @Date 2024/2/13
 **/
@Component
@Slf4j
public class GatherTronEnergyOrderHandler extends OrderHandler {

    @Resource
    private AdminGatherOrderService adminGatherOrderService;

    @Resource
    private ChainGatherWalletRepository gatherWalletRepository;

    @Override
    protected boolean doSubmit(ChainChainOrderDO orderChainDO) {
        GatherUsdtChainOrderBO chainOrderBO = JSON.parseObject(orderChainDO.getBizParam(), GatherUsdtChainOrderBO.class);

        ChainUserWalletDO userWalletDO = chainUserWalletService.getByUserId(orderChainDO.getUserId(), ProtocolTypeEnum.TRC);
        //前提：TRX已经转到用户的钱包地址
        String transHash = tronRequest.transTRC(userWalletDO.getPrivateKey(), orderChainDO.getToAddr(), orderChainDO.getRealAmount());
        if (null == transHash) {
            boolean success = appOrderService.orderException(orderChainDO.getOrderNo(), "区块服务器没有返回transactionHash");
            if (success) {
                adminGatherOrderService.updateStatus(chainOrderBO.getGatherId(), GatherOrderStatusEnum.FEE_EXCEPTION);
            }
            return success;
        }
        boolean success = appOrderService.updateStatus(orderChainDO.getOrderNo(), transHash, OrderChainStatusEnum.WAIT_CONFIRM);
        if (success) {
            adminGatherOrderService.updateStatus(chainOrderBO.getGatherId(), null, null, transHash, GatherOrderStatusEnum.FEE_CONFIRM);
        }
        return success;
    }

    @Override
    protected OrderChainStatusEnum checkOrder(ChainChainOrderDO orderChainDO) {
        Response.TransactionInfo transactionInfo = tronRequest.getTransactionInfo(orderChainDO.getTransHash());
        if (null != transactionInfo) {
            if (transactionInfo.getResult().getNumber() == 0) {
                Response.AccountResourceMessage message = tronRequest.getAccountResources(orderChainDO.getFromAddr());
                if ((message.getEnergyLimit() - 25000) > message.getEnergyUsed()) { //至少保证有25000能量才认为交易成功
                    return OrderChainStatusEnum.SUCCESS;
                }
            } else {
                return OrderChainStatusEnum.FAIL;
            }
        }
        return null;
    }

    @Override
    protected void afterFail(ChainChainOrderDO orderChainDO) {
        log.info("Gather Fee -> gather fee order to fail，order={}", JSON.toJSONString(orderChainDO));
        GatherUsdtChainOrderBO chainOrderBO = JSON.parseObject(orderChainDO.getBizParam(), GatherUsdtChainOrderBO.class);
        adminGatherOrderService.updateStatus(chainOrderBO.getGatherId(), GatherOrderStatusEnum.FEE_FAIL);
        chainUserWalletService.updateWallet(orderChainDO.getUserId(), orderChainDO.getProtocol(), GatherStatusEnum.NONE);
    }

    @Override
    protected void afterSuccess(ChainChainOrderDO orderChainDO) {
        log.info("Gather Fee -> gather fee order to success，order={}", JSON.toJSONString(orderChainDO));
        GatherUsdtChainOrderBO chainOrderBO = JSON.parseObject(orderChainDO.getBizParam(), GatherUsdtChainOrderBO.class);
        adminGatherOrderService.updateStatus(chainOrderBO.getGatherId(), GatherOrderStatusEnum.FEE_SUCCESS);
        chainUserWalletService.updateWallet(orderChainDO.getUserId(), orderChainDO.getProtocol(), GatherStatusEnum.NONE);
    }

    @Override
    public List<OrderChainType> support() {
        return List.of(OrderChainType.GATHER_USDT_ENERGY);
    }

}
