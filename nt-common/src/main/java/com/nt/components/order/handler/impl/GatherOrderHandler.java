package com.nt.components.order.handler.impl;

import com.alibaba.fastjson2.JSON;
import com.nt.common.enums.*;
import com.nt.components.Erc20Request;
import com.nt.components.TronRequest;
import com.nt.components.order.handler.OrderHandler;
import com.nt.model.bo.GatherUsdtChainOrderBO;
import com.nt.model.bo.TronTransactionInfo;
import com.nt.repository.chain.domain.ChainUserWalletDO;
import com.nt.repository.wallet.domain.AppOrderChainDO;
import com.nt.service.AdminGatherOrderService;
import com.nt.service.AppConfigService;
import com.nt.service.ChainUserWalletService;
import com.nt.utils.HexUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;
import org.web3j.protocol.core.methods.response.TransactionReceipt;

import javax.annotation.Resource;
import java.util.List;

/**
 * @Author tutu
 * @Date 2024/2/13
 **/
@Component
@Slf4j
public class GatherOrderHandler extends OrderHandler {
    @Resource
    private Erc20Request erc20Request;
    @Resource
    private TronRequest tronRequest;
    @Resource
    private AppConfigService appConfigService;
    @Resource
    private ChainUserWalletService chainUserWalletService;
    @Resource
    private AdminGatherOrderService adminGatherOrderService;

    @Override
    protected boolean doSubmit(AppOrderChainDO orderChainDO) {
        GatherUsdtChainOrderBO chainOrderBO = JSON.parseObject(orderChainDO.getBizParam(), GatherUsdtChainOrderBO.class);
        ChainUserWalletDO chainUserWalletDO = chainUserWalletService.getByUserId(orderChainDO.getUserId(), chainOrderBO.getProtocolType());
        String transHash;
        if (ProtocolTypeEnum.ERC.equals(chainOrderBO.getProtocolType())) {
            String contractAddr = appConfigService.getString(AppConfigType.ERC_USDT_ADDR);
            transHash = erc20Request.transERC20(contractAddr, chainUserWalletDO.getPrivateKey(), chainOrderBO.getRecptAddr(), chainOrderBO.getAmount());
        } else {
            String contractAddr = appConfigService.getString(AppConfigType.TRC_USDT_ADDR);
            transHash = tronRequest.transToken(contractAddr, chainUserWalletDO.getPrivateKey(), chainOrderBO.getRecptAddr(), chainOrderBO.getAmount());
        }

        if (null == transHash) {
            boolean success = appOrderService.orderException(orderChainDO.getOrderNo(), "区块服务器没有返回transactionHash");
            if (success) {
                adminGatherOrderService.updateStatus(chainOrderBO.getGatherId(), GatherOrderStatusEnum.SUBMIT_EXCEPTION);
            }
            return success;
        }
        boolean success = appOrderService.updateStatus(orderChainDO.getOrderNo(), transHash, OrderChainStatusEnum.WAIT_CONFIRM);
        if (success) {
            adminGatherOrderService.updateStatus(chainOrderBO.getGatherId(), transHash, null, GatherOrderStatusEnum.WAIT_CONFIRM);
        }
        return success;
    }

    @Override
    protected OrderChainStatusEnum checkOrder(AppOrderChainDO orderChainDO) {
        GatherUsdtChainOrderBO chainOrderBO = JSON.parseObject(orderChainDO.getBizParam(), GatherUsdtChainOrderBO.class);
        if (ProtocolTypeEnum.ERC.equals(chainOrderBO.getProtocolType())) {
            TransactionReceipt receipt = erc20Request.getTransactionReceipt(orderChainDO.getTransHash());
            if (null != receipt) {
                return HexUtils.trans16To10(receipt.getStatus()) == 1 ? OrderChainStatusEnum.SUCCESS : OrderChainStatusEnum.FAIL;
            }
        } else {
            TronTransactionInfo receipt = tronRequest.getTransactionInfo(orderChainDO.getTransHash());
            if (null != receipt && null != receipt.getReceipt() && StringUtils.isNotBlank(receipt.getReceipt().getResult())) {
                if ("SUCCESS".equals(receipt.getReceipt().getResult())) {
                    return OrderChainStatusEnum.SUCCESS;
                } else {
                    return OrderChainStatusEnum.FAIL;
                }
            }
        }
        return null;
    }

    @Override
    protected void afterFail(AppOrderChainDO orderChainDO) {
        log.info("Gather -> 更新归集单状态为失败，order={}", JSON.toJSONString(orderChainDO));
        GatherUsdtChainOrderBO chainOrderBO = JSON.parseObject(orderChainDO.getBizParam(), GatherUsdtChainOrderBO.class);
        adminGatherOrderService.updateStatus(chainOrderBO.getGatherId(), GatherOrderStatusEnum.FAIL);
    }

    @Override
    protected void afterSuccess(AppOrderChainDO orderChainDO) {
        log.info("Gather -> 更新归集单状态为成功，order={}", JSON.toJSONString(orderChainDO));
        GatherUsdtChainOrderBO chainOrderBO = JSON.parseObject(orderChainDO.getBizParam(), GatherUsdtChainOrderBO.class);
        adminGatherOrderService.updateStatus(chainOrderBO.getGatherId(), GatherOrderStatusEnum.SUCCESS);
    }

    @Override
    public List<OrderChainType> support() {
        return List.of(OrderChainType.GATHER_USDT);
    }

}
