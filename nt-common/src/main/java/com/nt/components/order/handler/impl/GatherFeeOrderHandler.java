package com.nt.components.order.handler.impl;

import com.alibaba.fastjson2.JSON;
import com.nt.common.enums.*;
import com.nt.components.order.handler.OrderHandler;
import com.nt.model.bo.GatherUsdtChainOrderBO;
import com.nt.repository.chain.ChainGatherWalletRepository;
import com.nt.repository.chain.domain.ChainGatherWalletDO;
import com.nt.repository.wallet.domain.ChainChainOrderDO;
import com.nt.service.AdminGatherOrderService;
import com.nt.utils.HexUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.tron.trident.proto.Response;
import org.web3j.protocol.core.methods.response.TransactionReceipt;

import javax.annotation.Resource;
import java.util.List;

/**
 * @Author tutu
 * @Date 2024/2/13
 **/
@Component
@Slf4j
public class GatherFeeOrderHandler extends OrderHandler {

    @Resource
    private AdminGatherOrderService adminGatherOrderService;

    @Resource
    private ChainGatherWalletRepository gatherWalletRepository;

    @Override
    protected boolean doSubmit(ChainChainOrderDO orderChainDO) {
        GatherUsdtChainOrderBO chainOrderBO = JSON.parseObject(orderChainDO.getBizParam(), GatherUsdtChainOrderBO.class);
        //归集钱包出手续费
        ChainGatherWalletDO gatherWalletDO = gatherWalletRepository.getByAdminUserId(orderChainDO.getAdminUserId(), orderChainDO.getProtocol());
        String transHash;
        if (ProtocolTypeEnum.ERC.equalByCode(orderChainDO.getProtocol())) {
            transHash = erc20Request.transETH(gatherWalletDO.getPrivateKey(), orderChainDO.getToAddr(), orderChainDO.getRealAmount());
        } else {
            transHash = tronRequest.transTRC(gatherWalletDO.getPrivateKey(), orderChainDO.getToAddr(), orderChainDO.getRealAmount());
        }
        if (null == transHash) {
            boolean success = appOrderService.orderException(orderChainDO.getOrderNo(), "区块服务器没有返回transactionHash");
            if (success) {
                adminGatherOrderService.updateStatus(chainOrderBO.getGatherId(), GatherOrderStatusEnum.FEE_EXCEPTION);
            }
            return success;
        }
        boolean success = appOrderService.updateStatus(orderChainDO.getOrderNo(), transHash, OrderChainStatusEnum.WAIT_CONFIRM);
        if (success) {
            adminGatherOrderService.updateStatus(chainOrderBO.getGatherId(), null, transHash,
                    ProtocolTypeEnum.ERC.equalByCode(orderChainDO.getProtocol()) ? GatherOrderStatusEnum.FEE_CONFIRM : GatherOrderStatusEnum.TRX_WAIT_CONFIRM);
        }
        return success;
    }

    @Override
    protected OrderChainStatusEnum checkOrder(ChainChainOrderDO orderChainDO) {
        if (ProtocolTypeEnum.ERC.equalByCode(orderChainDO.getProtocol())) {
            TransactionReceipt receipt = erc20Request.getTransactionReceipt(orderChainDO.getTransHash());
            if (null != receipt) {
                return HexUtils.trans16To10(receipt.getStatus()) == 1 ? OrderChainStatusEnum.SUCCESS : OrderChainStatusEnum.FAIL;
            }
        } else {
            Response.TransactionInfo transactionInfo = tronRequest.getTransactionInfo(orderChainDO.getTransHash());
            if (null != transactionInfo) {
                return transactionInfo.getResult().getNumber() == 0 ? OrderChainStatusEnum.SUCCESS : OrderChainStatusEnum.FAIL;
            }
        }
        return null;
    }

    @Override
    protected void afterFail(ChainChainOrderDO orderChainDO) {
        log.info("Gather Fee -> 更新归集单状态为失败，order={}", JSON.toJSONString(orderChainDO));
        GatherUsdtChainOrderBO chainOrderBO = JSON.parseObject(orderChainDO.getBizParam(), GatherUsdtChainOrderBO.class);
        adminGatherOrderService.updateStatus(chainOrderBO.getGatherId(), GatherOrderStatusEnum.FEE_FAIL);
        chainUserWalletService.updateWallet(orderChainDO.getUserId(), orderChainDO.getProtocol(), GatherStatusEnum.NONE);
    }

    @Override
    protected void afterSuccess(ChainChainOrderDO orderChainDO) {
        log.info("Gather Fee -> 更新归集单状态为成功，order={}", JSON.toJSONString(orderChainDO));
        GatherUsdtChainOrderBO chainOrderBO = JSON.parseObject(orderChainDO.getBizParam(), GatherUsdtChainOrderBO.class);
        if (ProtocolTypeEnum.ERC.equalByCode(orderChainDO.getProtocol())) {
            adminGatherOrderService.updateStatus(chainOrderBO.getGatherId(), GatherOrderStatusEnum.FEE_SUCCESS);
        } else {
            adminGatherOrderService.updateStatus(chainOrderBO.getGatherId(), GatherOrderStatusEnum.TRX_TRANS_SUCCESS);
        }
        chainUserWalletService.updateWallet(orderChainDO.getUserId(), orderChainDO.getProtocol(), GatherStatusEnum.NONE);
    }

    @Override
    public List<OrderChainType> support() {
        return List.of(OrderChainType.GATHER_USDT_FEE);
    }

    private String leaseEnergy(ChainChainOrderDO orderChainDO) {
        // TODO: 2024/6/15 待实现租借逻辑
        return "";
    }

}
