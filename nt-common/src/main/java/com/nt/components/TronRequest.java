package com.nt.components;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.nt.common.constants.AppConstant;
import com.nt.model.bo.TronTransactionInfo;
import com.nt.model.dto.TronEventLogDTO;
import com.nt.utils.HttpUtil;
import com.nt.utils.TronHttpTransfer;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


@Component
@Slf4j
public class TronRequest {

    public static final String HOST = "https://api.trongrid.io";

    private static final String EVENT_LIST = "/v1/contracts/%s/events";

    private static final String TRANS_INFO = "/walletsolidity/gettransactioninfobyid";

    private static final String accessKey = "110cd8d4-672e-40ee-ac32-a96895501f25";

    public List<TronEventLogDTO> getLogList(String contractAddr, Long minTimestamp, Long maxTimeStamp, String event) {
        String requestUrl = HOST.concat(String.format(EVENT_LIST, contractAddr));
        Map<String, Object> params = new HashMap<>();
        params.put("event_name", event);
        params.put("only_unconfirmed", true);
        params.put("min_block_timestamp", minTimestamp);
        params.put("max_block_timestamp", maxTimeStamp);
        params.put("limit", 200);
        params.put("order_by", "block_timestamp,asc");
        long begin = System.currentTimeMillis();
        String response = HttpUtil.doGet(requestUrl, params, buildHeader());
        log.info("TRON -> 请求日志列表完成，req={}, res={}, cose={}ms", JSON.toJSONString(params), response, System.currentTimeMillis() - begin);
        JSONObject resJSON = JSON.parseObject(response);
        if (resJSON.getBoolean("success")) {
            return resJSON.getJSONArray("data").toJavaList(TronEventLogDTO.class);
        } else {
            throw new RuntimeException("请求 tron 异常，没有正常返回数据");
        }
    }

    public TronTransactionInfo getTransactionInfo(String txHash) {
        String url = TronRequest.HOST + "/wallet/gettransactioninfobyid?value=" + txHash;
        Map<String, Object> params = new HashMap<>();
        params.put("value", txHash);
        String response = HttpUtil.doPostJSON(url, JSON.toJSONString(params), buildHeader());
        return StringUtils.isBlank(response) ? null : JSON.parseObject(response, TronTransactionInfo.class);
    }

    public String transTRC(String contractAddr, String fromPrivateKey, String toAddr, BigDecimal amount) {
        try {
            String fromAddress = TronHttpTransfer.getTronAddress(fromPrivateKey);
            // Convert to hex address and amount
            String toAddressHex = TronHttpTransfer.base58ToHex(toAddr);
            BigInteger amountInSun = amount.multiply(AppConstant.TEN_POW_6).toBigInteger();
            // Create TRC20 transfer function data
            String functionData = TronHttpTransfer.createTransferFunctionData(toAddressHex, amountInSun);
            // Build transaction
            String txJson = createTransactionJson(fromAddress, contractAddr, functionData);
            // Sign the transaction
            String signedTxJson = TronHttpTransfer.signTransaction(txJson, fromPrivateKey);
            // Broadcast the transaction
            return broadcastTransaction(signedTxJson);
        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("TRC20 transfer -> Transaction exception: " + e.getMessage());
        }
        return null;
    }

    public static String createTransactionJson(String fromAddress, String contractAddress, String functionData) throws Exception {
        String url = TronRequest.HOST + "/wallet/triggersmartcontract";
        String body = String.format("{\"owner_address\":\"%s\",\"contract_address\":\"%s\",\"function_selector\":\"%s\",\"parameter\":\"%s\",\"fee_limit\":1000000000,\"call_value\":0}",
                fromAddress, contractAddress, "transfer(address,uint256)", functionData);
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(body))
                .build();

        HttpClient client = HttpClient.newHttpClient();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        JSONObject jsonObject = JSONObject.parseObject(response.body());
        return jsonObject.get("transaction").toString();
    }

    private static String broadcastTransaction(String signedTxJson) throws Exception {
        String url = TronRequest.HOST + "/wallet/broadcasttransaction";
        String response = HttpUtil.doPostJSON(url, signedTxJson, buildHeader());
        JSONObject jsonObject = JSON.parseObject(response);
        return jsonObject.getString("txid");
    }

    public static Map<String, String> buildHeader() {
        Map<String, String> header = new HashMap<>();
        header.put("TRON-PRO-API-KEY", accessKey);
        header.put("accept", "application/json");
        return header;
    }

}
