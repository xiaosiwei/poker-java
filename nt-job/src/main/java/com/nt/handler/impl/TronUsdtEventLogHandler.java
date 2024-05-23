package com.nt.handler.impl;

import com.nt.common.cache.ChainNumberCache;
import com.nt.common.enums.AppConfigType;
import com.nt.common.enums.ChainEventType;
import com.nt.components.TronRequest;
import com.nt.model.bo.UsdtTransferEventBO;
import com.nt.model.dto.TronEventLogDTO;
import com.nt.service.AppConfigService;
import com.nt.utils.ChainUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.web3j.abi.EventValues;
import org.web3j.abi.datatypes.Address;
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
import java.util.Map;

/**
 * @Date 2024/2/1
 **/
@Component
@Slf4j
public class TronUsdtEventLogHandler extends ErcUsdtEventLogHandler {

    @Resource
    private TronRequest tronRequest;

    @Override
    public List<ChainEventType> supportEvent() {
        return Arrays.asList(ChainEventType.TRC_USDT_TRANS);
    }

    @Override
    protected List<UsdtTransferEventBO> getLogList() throws IOException {
        String contractAddr = appConfigService.getString(AppConfigType.TRC_USDT_ADDR);
        Long beginTimestamp = chainNumberCache.get(contractAddr);
        if (null == beginTimestamp) {
            beginTimestamp = System.currentTimeMillis() - 3600000L; //如果当前缓存中没有任何数据，则查询一小时前的数据
        }

        List<TronEventLogDTO> logList = tronRequest.getLogList(contractAddr, beginTimestamp, null, "Transfer");
        Long nextBeginTime = beginTimestamp;

        List<UsdtTransferEventBO> valuesList = new ArrayList<>();
        if (CollectionUtils.isNotEmpty(logList)) {
            for (TronEventLogDTO tronEventLogDTO : logList) {
                nextBeginTime = tronEventLogDTO.getBlock_timestamp();
                valuesList.add(transferBO(tronEventLogDTO));
            }
        }
        //更新下次扫描的起始区块
        chainNumberCache.set(contractAddr, nextBeginTime);
        return valuesList;
    }

    protected UsdtTransferEventBO transferBO(TronEventLogDTO logDTO) {
        Map<String, String> result = logDTO.getResult();
        return buildUsdtTransferEventBO(result.get("from"),
                result.get("to"),
                ChainUtils.toPlatformVal(new BigDecimal(result.get("value"))),
                logDTO.getTransaction_id(), ChainEventType.TRC_USDT_TRANS);
    }
}
