package com.nt.components;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.TypeReference;
import com.nt.common.constants.AppConstant;
import com.nt.model.bo.TronTransactionInfo;
import com.nt.model.dto.TronEventLogDTO;
import com.nt.model.dto.TronResultDTO;
import com.nt.utils.HexUtils;
import com.nt.utils.HttpUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;
import org.tron.trident.abi.datatypes.Address;
import org.tron.trident.abi.datatypes.Function;
import org.tron.trident.abi.datatypes.generated.Uint256;
import org.tron.trident.core.ApiWrapper;
import org.tron.trident.core.contract.Contract;
import org.tron.trident.core.contract.Trc20Contract;
import org.tron.trident.core.key.KeyPair;
import org.tron.trident.proto.Chain;
import org.tron.trident.proto.Response;
import org.tron.trident.utils.Convert;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.RoundingMode;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


@Component
@Slf4j
public class TronRequest {

    public static final String HOST = "https://api.trongrid.io";

    private static final String EVENT_LIST = "/v1/contracts/%s/events";

    private static final String LAST_BLOCK = "/wallet/getblock";

    private static final String accessKey = "a78affb8-7e0d-4a40-8260-97920463a857";


    public Long getLastBlock() {
        try {
            ApiWrapper wrapper = this.getWrapper("");
            Chain.Block block = wrapper.getNowBlock();
            Long lastBlock = block.getBlockHeader().getRawData().getNumber();
            return lastBlock - 3; //至少等待3个区块
        } catch (Exception e) {
            log.error("TRC20 transfer -> 发送交易异常", e);
        }
        return null;
    }

    public BigDecimal getTrcBalance(String fromPrivateKey) {
        try {
            KeyPair keyPair = new KeyPair(fromPrivateKey);
            ApiWrapper wrapper = this.getWrapper(fromPrivateKey);
            long balance = wrapper.getAccountBalance(keyPair.toPublicKey());
            return BigDecimal.valueOf(balance).divide(AppConstant.TEN_POW_6, 4, RoundingMode.HALF_DOWN);
        } catch (Exception e) {
            log.error("TRC20 transfer -> 发送交易异常", e);
        }
        return null;
    }

    public BigDecimal getTokenBalance(String contractAddr, String fromPrivateKey) {
        try {
            KeyPair keyPair = new KeyPair(fromPrivateKey);
            ApiWrapper wrapper = this.getWrapper(fromPrivateKey);
            Contract contract = wrapper.getContract(contractAddr);
            Trc20Contract token = new Trc20Contract(contract, keyPair.toPublicKey(), wrapper);
            BigInteger balance = token.balanceOf(keyPair.toPublicKey());
            return new BigDecimal(balance).divide(AppConstant.TEN_POW_6, 4, RoundingMode.HALF_DOWN);
        } catch (Exception e) {
            log.error("TRC20 transfer -> 发送交易异常", e);
        }
        return null;
    }


    public TronResultDTO<TronEventLogDTO> getLogList(String contractAddr,
                                                     Long blockNumber,
                                                     Long minTimestamp,
                                                     Long maxTimeStamp,
                                                     String event, String fingerprint) {
        String requestUrl = HOST.concat(String.format(EVENT_LIST, contractAddr));
        Map<String, Object> params = new HashMap<>();
        params.put("event_name", event);
        params.put("only_unconfirmed", true);
        if (null != blockNumber) {
            params.put("block_number", blockNumber);
        }
        if (null != minTimestamp) {
            params.put("min_block_timestamp", minTimestamp);
        }
        if (null != maxTimeStamp) {
            params.put("max_block_timestamp", maxTimeStamp);
        }
        params.put("limit", 200);
        if (StringUtils.isNotBlank(fingerprint)) {
            params.put("fingerprint", fingerprint);
        }
        params.put("order_by", "block_timestamp,asc");
        long begin = System.currentTimeMillis();
        String response = HttpUtil.doGet(requestUrl, params, buildHeader());
        log.info("TRON -> 请求日志列表完成，req={}, res={}, cose={}ms", JSON.toJSONString(params), response, System.currentTimeMillis() - begin);
        return JSON.parseObject(response, new TypeReference<>() {
        });
    }

    public TronTransactionInfo getTransactionInfo(String txHash) {
        String url = TronRequest.HOST + "/wallet/gettransactioninfobyid?value=" + txHash;
        Map<String, Object> params = new HashMap<>();
        params.put("value", txHash);
        String response = HttpUtil.doPostJSON(url, JSON.toJSONString(params), buildHeader());
        return StringUtils.isBlank(response) ? null : JSON.parseObject(response, TronTransactionInfo.class);
    }

    public String transToken(String contractAddr, String fromPrivateKey, String toAddr, BigDecimal amount) {
        try {
            KeyPair keyPair = new KeyPair(fromPrivateKey);
            ApiWrapper wrapper = this.getWrapper(fromPrivateKey);
            Contract contract = wrapper.getContract(contractAddr);
            Trc20Contract token = new Trc20Contract(contract, keyPair.toPublicKey(), wrapper);
            BigInteger balance = token.balanceOf(keyPair.toPublicKey());
            BigInteger sunAmount = Convert.toSun(amount, Convert.Unit.TRX).toBigInteger();
            if (balance.compareTo(sunAmount) >= 0) {
                long feeLimit = Convert.toSun("100", Convert.Unit.TRX).longValue();
                return token.transfer(toAddr, sunAmount.longValue(), 0, "", feeLimit);
            } else {
                log.warn("当前地址没有足够的余额，addr={}, balance={}, amount={}", keyPair.toPublicKey(), balance, sunAmount);
                return null;
            }
        } catch (Exception e) {
            log.error("TRC20 transfer -> 发送交易异常", e);
        }
        return null;
    }

    private void leaseEnergy(String contractAddr, String fromPrivateKey, String toAddr, BigDecimal amount) {
        ApiWrapper wrapper = this.getWrapper(fromPrivateKey);
        KeyPair keyPair = new KeyPair(fromPrivateKey);
        Function function = new Function(
                "transfer",
                List.of(new Address(toAddr),
                        new Uint256(amount.multiply(AppConstant.TEN_POW_6).toBigInteger())
                ), List.of()
        );
        //获取预估能量
        Response.EstimateEnergyMessage energyMessage = wrapper.estimateEnergy(keyPair.toPublicKey(), contractAddr, function);
        long energyAmount = energyMessage.getEnergyRequired();
        //租用能量
        this.leaseEnergy(keyPair.toPublicKey(), energyAmount + 1000); //多租用1000能量，防止不够用
    }


    public static Map<String, String> buildHeader() {
        Map<String, String> header = new HashMap<>();
        header.put("TRON-PRO-API-KEY", accessKey);
        header.put("accept", "application/json");
        return header;
    }

    private ApiWrapper getWrapper(String privateKey) {
        return ApiWrapper.ofMainnet(privateKey, accessKey);
    }

    private void leaseEnergy(String recptAddress, long energyAmount) {
        // TODO: 2024/6/15 待实现
    }

    public static void main(String[] args) {
        KeyPair keyPair = new KeyPair("fd8f6084b292cb45de7db4fe31a5741317dc6237496ae373868c08fc16f01091");
        System.out.println(keyPair.getRawPair().getPublicKey());
//        System.out.println(HexUtils.stringToHex("TDiyK1PSFRh5SikAgLvs9EdVREK139CgUN"));
    }

}
