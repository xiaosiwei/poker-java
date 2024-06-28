package com.nt.handler.impl;

import com.alibaba.fastjson2.JSON;
import com.nt.common.cache.ChainNumberCache;
import com.nt.common.enums.*;
import com.nt.components.Erc20Request;
import com.nt.handler.AbstractEventLogHandler;
import com.nt.model.bo.ChargeUsdtOrderBO;
import com.nt.model.bo.UsdtTransferEventBO;
import com.nt.repository.chain.domain.ChainEventLogDO;
import com.nt.repository.chain.domain.ChainUserWalletDO;
import com.nt.repository.wallet.AppUserWalletChargeRepository;
import com.nt.repository.wallet.domain.ChainChainOrderDO;
import com.nt.service.AppConfigService;
import com.nt.service.AppOrderService;
import com.nt.utils.ChainUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.checkerframework.checker.units.qual.K;
import org.springframework.stereotype.Component;
import org.tron.trident.core.key.KeyPair;
import org.web3j.abi.EventValues;
import org.web3j.abi.TypeReference;
import org.web3j.abi.datatypes.Address;
import org.web3j.abi.datatypes.Event;
import org.web3j.abi.datatypes.generated.Uint256;
import org.web3j.protocol.core.methods.response.EthLog;
import org.web3j.protocol.core.methods.response.Log;
import org.web3j.tx.Contract;

import javax.annotation.Resource;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @Date 2024/2/1
 **/
@Component
@Slf4j
public class ErcUsdtEventLogHandler extends AbstractEventLogHandler<UsdtTransferEventBO> {

    @Resource
    protected AppConfigService appConfigService;

    @Resource
    protected AppOrderService appOrderService;

    @Resource
    protected AppUserWalletChargeRepository userWalletChargeRepository;

    @Resource
    protected ChainNumberCache chainNumberCache;

    @Resource
    private Erc20Request erc20Request;

    private static final Event transferEvent = new Event(ChainEventType.ERC_USDT_TRANS.getEvent(), List.of(
            new TypeReference<Address>(true) {
            },
            new TypeReference<Address>(true) {
            },
            new TypeReference<Uint256>() {
            })
    );

    protected UsdtTransferEventBO transferBO(Log eventLog) {
        EventValues eventValues = Contract.staticExtractEventParameters(transferEvent, eventLog);
        Address from = (Address) eventValues.getIndexedValues().get(0);
        Address to = (Address) eventValues.getIndexedValues().get(1);
        Uint256 amount = (Uint256) eventValues.getNonIndexedValues().get(0);
        return buildUsdtTransferEventBO(ProtocolTypeEnum.ERC, from.getValue(), to.getValue(),
                ChainUtils.toPlatformVal4Usdt(new BigDecimal(amount.getValue())),
                eventLog.getTransactionHash(), ChainEventType.ERC_USDT_TRANS);
    }

    public static void main(String[] args) {
        KeyPair keyPair = new KeyPair("fd8f6084b292cb45de7db4fe31a5741317dc6237496ae373868c08fc16f01091");
        System.out.println(keyPair.toPublicKey());
        System.out.println(keyPair.toHexAddress());
        System.out.println(keyPair.toBase58CheckAddress());
    }

    @Override
    protected boolean consume(ChainEventLogDO values) {
        UsdtTransferEventBO eventBO = JSON.parseObject(values.getContent(), UsdtTransferEventBO.class);

        ChainUserWalletDO walletDO = chainUserWalletService.getByHexAddress(eventBO.getTo(), eventBO.getProtocolType());

        if (null == walletDO) {
            log.warn("充值失败，没有找到对应的充值钱包信息:{}", JSON.toJSONString(values));
            return false;
        }
        List<ChainChainOrderDO> orderChainDOList = appOrderService.listByToAddrAndType(walletDO.getAddr(), OrderChainType.CHARGE_USDT, OrderChainStatusEnum.WAIT_PAY, 100);
        //处理订单状态
        boolean success = false;
        if (CollectionUtils.isNotEmpty(orderChainDOList)) {
            for (ChainChainOrderDO orderChainDO : orderChainDOList) {
                ChargeUsdtOrderBO orderBO = JSON.parseObject(orderChainDO.getBizParam(), ChargeUsdtOrderBO.class);
                if (orderBO.getAmount().compareTo(eventBO.getAmount()) == 0) { //金额相同
                    //更新订单状态为完成
                    appOrderService.updateStatus(orderChainDO.getOrderNo(), values.getTransactionHash(), OrderChainStatusEnum.SUCCESS);
                    success = true;
                    break;
                }
            }
        }
        //wallet的钱包余额更新
        chainUserWalletService.updateWallet(walletDO.getId(), null);
        if (!success) {
            log.warn("钱包收到USDT，但是没有创建订单，系统自动创建充值单，event={}", JSON.toJSONString(values));
            UsdtTransferEventBO newEvent = buildUsdtTransferEventBO(eventBO.getProtocolType(), eventBO.getFrom(), eventBO.getTo(),
                    eventBO.getAmount(), values.getTransactionHash(), ChainEventType.valueOf(values.getEventType()));
            //创建订单,并且状态为SUCCESS
            appOrderService.createOrder(walletDO.getAdminUserId(), walletDO.getUserId(), walletDO.getUserId(), OrderChainType.CHARGE_USDT,
                    eventBO.getFrom(), eventBO.getTo(), newEvent, OrderChainStatusEnum.SUCCESS, newEvent.getProtocolType());
        }
        // TODO: 2024/6/23 最小金额判断
        //创建充值单
        userWalletChargeRepository.create(walletDO.getAdminUserId(), walletDO.getUserId(), WalletTypeEnum.USDT, WalletBizTypeEnum.USDT_CHARGE,
                values.getTransactionHash(), eventBO.getAmount());
        return true;
    }

    @Override
    protected List<UsdtTransferEventBO> filter(List<UsdtTransferEventBO> dataList) {

        if (CollectionUtils.isEmpty(dataList)) {
            return dataList;
        }

        List<String> recptAddrList = dataList.stream().map(UsdtTransferEventBO::getTo).collect(Collectors.toList());

        List<String> hashList = chainUserWalletService.existAddr(recptAddrList);

        if (CollectionUtils.isEmpty(hashList)) {
            return new ArrayList<>();
        }
        return dataList.stream().filter(data -> hashList.contains(data.getTo()))
                .collect(Collectors.toList());
    }

    @Override
    public List<ChainEventType> supportEvent() {
        return Arrays.asList(ChainEventType.ERC_USDT_TRANS);
    }

    @Override
    protected List<UsdtTransferEventBO> getLogList() throws IOException {

        String contractAddr = appConfigService.getString(AppConfigType.ERC_USDT_ADDR);

        Long beginBlock = chainNumberCache.get(contractAddr);
        // 获取当前最新的区块，缓存5分钟，300个区块
        Long lastBlock = erc20Request.getBlockNumber();
        if (null == beginBlock) {
            beginBlock = lastBlock - 100; //如果开始没有首个区块，则默认查询前100个区块
        }
        Long endBlock = Math.min(lastBlock, beginBlock + 100); //每次最多扫描100个区块
        log.info("Log同步 -> class={}, contract={}, begin={}, end={}, last={}", this.getClass().getSimpleName(),
                contractAddr, beginBlock, endBlock, lastBlock);

        EthLog ethLog = erc20Request.getEventLogs(beginBlock, endBlock, contractAddr, transferEvent);
        //更新下次请求的开始区块~
        Long nextBeginBlock = Math.min(lastBlock - 60, endBlock);
        if (null == ethLog) {
            log.info("Log同步 -> class={}, 没有返回有效的日志数据对象， 放弃本次请求。", this.getClass().getSimpleName());
            return new ArrayList<>();
        }
        List<UsdtTransferEventBO> valuesList = new ArrayList<>();

        if (CollectionUtils.isNotEmpty(ethLog.getLogs())) {
            log.info("Log同步 -> class={}, 获取到的交易数量为:{}", this.getClass().getSimpleName(), ethLog.getLogs().size());
            for (EthLog.LogResult log : ethLog.getLogs()) {
                Log eventLog = (Log) log.get();
                nextBeginBlock = Math.max(eventLog.getBlockNumber().longValue(), nextBeginBlock);
                UsdtTransferEventBO val = this.transferBO(eventLog);
                if (null != val) {
                    valuesList.add(val);
                }
            }
        }
        //更新下次扫描的起始区块
        chainNumberCache.set(contractAddr, nextBeginBlock);
        return valuesList;
    }

    protected UsdtTransferEventBO buildUsdtTransferEventBO(ProtocolTypeEnum protocolType, String from, String to,
                                                           BigDecimal amount, String hash, ChainEventType eventType) {
        UsdtTransferEventBO eventBO = UsdtTransferEventBO.builder()
                .from(from)
                .to(to)
                .amount(amount)
                .build();
        eventBO.setProtocolType(protocolType);
        eventBO.setEventType(eventType);
        eventBO.setTransactionHash(hash);
        return eventBO;
    }
}
