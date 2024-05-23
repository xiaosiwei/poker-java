package com.nt.utils;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import org.apache.commons.lang3.StringUtils;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

/**
 * @Author tutu
 * @Date 2024/4/23
 **/
public class UniswapV3Utils {


    public static BigDecimal getMaticUsdtPrice(){

        Map<String, String> headers = new HashMap<>();
        headers.put("accept", "*/*");
        headers.put("accept-language", "zh-CN,zh;q=0.9");
        headers.put("cache-control", "no-cache");
        headers.put("content-type", "text/plain;charset=UTF-8");
        headers.put("origin", "https://app.uniswap.org");
        headers.put("pragma", "no-cache");
        headers.put("priority", "u=1, i");
        headers.put("referer", "https://app.uniswap.org/");
        headers.put("sec-ch-ua-platform", "macOS");
        headers.put("sec-fetch-dest", "empty");
        headers.put("sec-fetch-mode", "cors");
        headers.put("sec-fetch-site", "same-site");
        headers.put("user-agent", "Mozilla/5.0 (Macintosh; Intel Mac OS X 10_15_7) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Safari/537.36");
        headers.put("x-request-source", "uniswap-web");

        String url = "https://interface.gateway.uniswap.org/v2/quote";
        String body = "{\"tokenInChainId\":137,\"tokenIn\":\"MATIC\",\"tokenOutChainId\":137,\"tokenOut\":\"0xc2132D05D31c914a87C6611C10748AEb04B58e8F\",\"amount\":\"1000000000000000000\",\"sendPortionEnabled\":false,\"type\":\"EXACT_INPUT\",\"intent\":\"quote\",\"configs\":[{\"enableUniversalRouter\":false,\"protocols\":[\"V2\",\"V3\",\"MIXED\"],\"routingType\":\"CLASSIC\",\"enableFeeOnTransferFeeFetching\":false}]}";

        String result = HttpUtil.doPostJSON(url, body, headers);

        if (StringUtils.isNotBlank(result)) {
            JSONObject jsonObject = JSON.parseObject(result);

            if (jsonObject.containsKey("quote")) {
                String priceStr = jsonObject.getJSONObject("quote").getString("quoteDecimals");
                return StringUtils.isBlank(priceStr) ? BigDecimal.ZERO : new BigDecimal(priceStr);
            }
        }
        return BigDecimal.ZERO;
    }

}
