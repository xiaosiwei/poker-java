package com.nt.components.order.handler.impl;

import com.alibaba.fastjson2.JSON;
import com.nt.common.enums.*;
import com.nt.components.Erc20Request;
import com.nt.components.TronRequest;
import com.nt.components.order.handler.OrderHandler;
import com.nt.model.bo.TronTransactionInfo;
import com.nt.model.bo.UsdtAccountWithdrawConfigBO;
import com.nt.model.bo.WithdrawChainOrderBO;
import com.nt.repository.chain.ChainEventLogRepository;
import com.nt.repository.wallet.AppUserWalletChargeRepository;
import com.nt.repository.wallet.domain.AppOrderChainDO;
import com.nt.service.AppChargeWalletService;
import com.nt.service.AppConfigService;
import com.nt.service.AppUserWalletService;
import com.nt.utils.HexUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;
import org.web3j.protocol.core.methods.response.TransactionReceipt;

import javax.annotation.Resource;
import java.util.Arrays;
import java.util.List;

/**
 * @Author tutu
 * @Date 2024/2/13
 **/
@Component
@Slf4j
public class WithdrawUsdtOrderHandler extends OrderHandler {
    @Resource
    private AppUserWalletChargeRepository userWalletChargeRepository;

    @Resource
    private Erc20Request erc20Request;

    @Resource
    private TronRequest tronRequest;

    @Resource
    private AppConfigService appConfigService;

    @Override
    protected boolean doSubmit(AppOrderChainDO orderChainDO) {
        WithdrawChainOrderBO chainOrderBO = JSON.parseObject(orderChainDO.getBizParam(), WithdrawChainOrderBO.class);
        String transHash = null;
        if (ProtocolTypeEnum.ERC.equals(chainOrderBO.getProtocolType())) {
            UsdtAccountWithdrawConfigBO withdrawConfigBO = appConfigService.getObject(AppConfigType.ERC_WITHDRAW_ACCOUNT, UsdtAccountWithdrawConfigBO.class);
            String contractAddr = appConfigService.getString(AppConfigType.ERC_USDT_ADDR);
            transHash = erc20Request.transERC20(contractAddr, withdrawConfigBO.getPrivateKey(), chainOrderBO.getRecptAddr(), chainOrderBO.getAmount());
        } else {
            UsdtAccountWithdrawConfigBO withdrawConfigBO = appConfigService.getObject(AppConfigType.TRC_WITHDRAW_ACCOUNT, UsdtAccountWithdrawConfigBO.class);
            String contractAddr = appConfigService.getString(AppConfigType.TRC_USDT_ADDR);
            transHash = tronRequest.transTRC(contractAddr, withdrawConfigBO.getPrivateKey(), chainOrderBO.getRecptAddr(), chainOrderBO.getAmount());
        }
        if (null == transHash) {
            return appOrderService.orderException(orderChainDO.getOrderNo(), "区块服务器没有返回transactionHash");
        }
        return appOrderService.updateStatus(orderChainDO.getOrderNo(), transHash, OrderChainStatusEnum.WAIT_CONFIRM);
    }

    @Override
    protected OrderChainStatusEnum checkOrder(AppOrderChainDO orderChainDO) {
        WithdrawChainOrderBO chainOrderBO = JSON.parseObject(orderChainDO.getBizParam(), WithdrawChainOrderBO.class);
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

        log.info("数字钱包提现 -> 更新提现单状态为失败，order={}", JSON.toJSONString(orderChainDO));
        WithdrawChainOrderBO orderBO = JSON.parseObject(orderChainDO.getBizParam(), WithdrawChainOrderBO.class);
        //创建充值单
        userWalletChargeRepository.create(orderChainDO.getUserId(), orderBO.getWalletType(),
                WalletBizTypeEnum.WITHDRAW_FAIL, orderChainDO.getId() + "", orderBO.getAmount());
    }

    @Override
    protected void afterSuccess(AppOrderChainDO orderChainDO) {
        // do nothing
    }

    @Override
    public List<OrderChainType> support() {
        return Arrays.asList(OrderChainType.WITHDRAW_USDT);
    }
}
