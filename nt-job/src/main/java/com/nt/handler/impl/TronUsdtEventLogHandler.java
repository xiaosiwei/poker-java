package com.nt.handler.impl;

import com.nt.common.enums.AppConfigType;
import com.nt.common.enums.ChainEventType;
import com.nt.common.enums.ProtocolTypeEnum;
import com.nt.components.TronRequest;
import com.nt.model.bo.UsdtTransferEventBO;
import com.nt.model.dto.TronEventLogDTO;
import com.nt.model.dto.TronResultDTO;
import com.nt.utils.ChainUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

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
        Long curBlock = chainNumberCache.get(contractAddr);
        Long lastBlock = tronRequest.getLastBlock();

        if (curBlock == null) {
            curBlock = lastBlock - 100;
        }

        if (lastBlock.compareTo(curBlock) <= 0) {
            try {
                Thread.sleep(2000); //等待2秒
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
            return new ArrayList<>();
        }
        //62915433
        Long nextBlock = curBlock + 1;
        TronResultDTO<TronEventLogDTO> resultDTO = tronRequest.getLogList(contractAddr, nextBlock,
                null, null, "Transfer", null);

        List<TronEventLogDTO> logList = new ArrayList<>();
        while (CollectionUtils.isNotEmpty(resultDTO.getData())) {
            logList.addAll(resultDTO.getData());
            log.info("Log Sync -> class={}, contract={}, blockNo={}, dataSize={}", this.getClass().getSimpleName(),
                    contractAddr, nextBlock, logList.size());
            if (StringUtils.isBlank(resultDTO.getMeta().getFingerprint())) {
                break;
            } else {
                resultDTO = tronRequest.getLogList(contractAddr, nextBlock,
                        null, null, "Transfer", resultDTO.getMeta().getFingerprint());
            }
        }

        List<UsdtTransferEventBO> valuesList = new ArrayList<>();
        if (CollectionUtils.isNotEmpty(logList)) {
            for (TronEventLogDTO tronEventLogDTO : logList) {
                valuesList.add(transferBO(tronEventLogDTO));
            }
        }
        //更新下次扫描的起始区块
        chainNumberCache.set(contractAddr, nextBlock);
        return valuesList;
    }

    protected UsdtTransferEventBO transferBO(TronEventLogDTO logDTO) {
        Map<String, String> result = logDTO.getResult();
        // tron hex地址，是41开头，而我们数据库实际需要 0x开头
        String from = result.get("from");
        String to = result.get("to");
        from = from.startsWith("41") ? "0x".concat(from) : "0x41".concat(from);
        to = to.startsWith("41") ? "0x".concat(to) : "0x41".concat(to);
        return buildUsdtTransferEventBO(ProtocolTypeEnum.TRC, from, to,
                ChainUtils.toTronPlatformVal(new BigDecimal(result.get("value"))),
                logDTO.getTransaction_id(), ChainEventType.TRC_USDT_TRANS);
    }
}
