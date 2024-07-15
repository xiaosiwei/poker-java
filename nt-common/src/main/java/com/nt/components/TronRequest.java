package com.nt.components;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.TypeReference;
import com.nt.common.constants.AppConstant;
import com.nt.model.dto.TronEventLogDTO;
import com.nt.model.dto.TronResultDTO;
import com.nt.utils.ChainUtils;
import com.nt.utils.HttpUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;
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
import java.net.URLEncoder;
import java.nio.charset.Charset;
import java.util.HashMap;
import java.util.Map;


@Component
@Slf4j
public class TronRequest {

    private static final String DEF_ERC_PRIVATE_KEY = "fd8f6084b292cb45de7db4fe31a5741317dc6237496ae373868c08fc16f01091";

    private static final String DEF_TRC_PRIVATE_KEY = "823148d693e15d052878a2d08367d5b112e8da7800be80e513a781a6f6078b18";

    public static final String HOST = "https://api.trongrid.io";

    private static final String EVENT_LIST = "/v1/contracts/%s/events";

    private static final String LAST_BLOCK = "/wallet/getblock";

    private static final String accessKey = "a78affb8-7e0d-4a40-8260-97920463a857";


    public Long getLastBlock() {
        ApiWrapper wrapper = this.getWrapper(DEF_ERC_PRIVATE_KEY);
        try {
            Chain.Block block = wrapper.getNowBlock();
            long lastBlock = block.getBlockHeader().getRawData().getNumber();
            return lastBlock - 3; //至少等待3个区块
        } catch (Exception e) {
            log.error("trc transfer -> trans exception", e);
        } finally {
            wrapper.close();
        }
        return null;
    }

    public BigDecimal getTrcBalance(String fromPrivateKey) {
        ApiWrapper wrapper = this.getWrapper(fromPrivateKey);
        try {
            KeyPair keyPair = new KeyPair(fromPrivateKey);

            long balance = wrapper.getAccountBalance(keyPair.toBase58CheckAddress());
            return BigDecimal.valueOf(balance).divide(AppConstant.TEN_POW_6, 4, RoundingMode.HALF_DOWN);
        } catch (Exception e) {
            log.error("trc transfer -> trans exception", e);
        } finally {
            wrapper.close();
        }
        return null;
    }

    public BigDecimal getTokenBalance(String contractAddr, String fromPrivateKey) {
        ApiWrapper wrapper = this.getWrapper(fromPrivateKey);
        try {
            KeyPair keyPair = new KeyPair(fromPrivateKey);
            Contract contract = wrapper.getContract(contractAddr);
            Trc20Contract token = new Trc20Contract(contract, keyPair.toBase58CheckAddress(), wrapper);
            BigInteger balance = token.balanceOf(keyPair.toBase58CheckAddress());
            return new BigDecimal(balance).divide(AppConstant.TEN_POW_6, 4, RoundingMode.HALF_DOWN);
        } catch (Exception e) {
            log.error("trc transfer -> trans exception", e);
        } finally {
            wrapper.close();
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
            params.put("fingerprint", URLEncoder.encode(fingerprint, Charset.defaultCharset()));
        }
        params.put("order_by", "block_timestamp,asc");
        long begin = System.currentTimeMillis();
        String response = HttpUtil.doGet(requestUrl, params, buildHeader());

        String logBody = response.length() > 128 ? response.substring(0, 128) : response;

        log.info("TRON -> request log completed，req={}, res={}, cose={}ms", JSON.toJSONString(params), logBody
                , System.currentTimeMillis() - begin);
        return JSON.parseObject(response, new TypeReference<>() {
        });
    }

    public Response.TransactionInfo getTransactionInfo(String txHash) {
        ApiWrapper wrapper = this.getWrapper(DEF_TRC_PRIVATE_KEY);
        try {
            return wrapper.getTransactionInfoById(txHash);
        } catch (Throwable t) {
            log.error("request tron log exception", t);
            return null;
        } finally {
            wrapper.close();
        }
    }

    public Response.AccountResourceMessage getAccountResources(String address) {
        ApiWrapper wrapper = this.getWrapper(DEF_TRC_PRIVATE_KEY);
        try {
            Response.AccountResourceMessage message = wrapper.getAccountResource(address);
            return message;
        } catch (Throwable t) {
            log.error("get tron trans exception", t);
            return null;
        } finally {
            wrapper.close();
        }
    }

    public String transTRC(String fromPrivateKey, String toAddr, BigDecimal amount) {
        ApiWrapper wrapper = this.getWrapper(fromPrivateKey);
        try {
            KeyPair keyPair = new KeyPair(fromPrivateKey);
            Response.TransactionExtention transactionExtention = wrapper.transfer(keyPair.toBase58CheckAddress(),
                    toAddr, ChainUtils.toTronChainVal(amount).longValue());
            Chain.Transaction signedTxn = wrapper.signTransaction(transactionExtention);
            return wrapper.broadcastTransaction(signedTxn);
        } catch (Exception e) {
            log.error("trc transfer -> trans exception", e);
        } finally {
            wrapper.close();
        }
        return null;
    }

    public String transToken(String contractAddr, String fromPrivateKey, String toAddr, BigDecimal amount) {
        ApiWrapper wrapper = this.getWrapper(fromPrivateKey);
        try {
            KeyPair keyPair = new KeyPair(fromPrivateKey);
            Contract contract = wrapper.getContract(contractAddr);
            Trc20Contract token = new Trc20Contract(contract, keyPair.toBase58CheckAddress(), wrapper);
            BigInteger balance = token.balanceOf(keyPair.toBase58CheckAddress());
            BigInteger sunAmount = Convert.toSun(amount, Convert.Unit.TRX).toBigInteger();
            if (balance.compareTo(sunAmount) >= 0) {
                Response.AccountResourceMessage message = this.getAccountResources(keyPair.toBase58CheckAddress());
                // limit 为当前账号剩余的所有能量
                long feeLimit = message.getEnergyLimit() - message.getEnergyUsed();
                return token.transfer(toAddr, sunAmount.longValue(), 0, "", feeLimit);
            } else {
                log.warn("this address balance is not enough，addr={}, balance={}, amount={}", keyPair.toBase58CheckAddress(), balance, sunAmount);
                return null;
            }
        } catch (Exception e) {
            log.error("trc transfer -> tran exception", e);
        } finally {
            wrapper.close();
        }
        return null;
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

}
