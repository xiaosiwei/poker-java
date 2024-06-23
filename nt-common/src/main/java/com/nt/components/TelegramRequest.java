package com.nt.components;

import com.alibaba.fastjson2.JSON;
import com.nt.utils.HttpUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;


@Component
@Slf4j
public class TelegramRequest {

    private static final String DOMAIN = "https://api.telegram.org";

    private static final String SET_WEBHOOK = "/bot%s/setWebhook";

    // /api/telegram/callback/{username}/{callbackKey}
    private static final String CALL_BACK_PATH = "/api/telegram/callback/%s/%s";


    public void bindCallback(String botToken, String domain, String username, String callbackKey) {
        String url = DOMAIN.concat(String.format(SET_WEBHOOK, botToken));
        String callback = domain.concat(String.format(CALL_BACK_PATH, username, callbackKey));
        Map<String, String> paramMap = new HashMap<>();
        paramMap.put("url", callback);
        String result = HttpUtil.doPostJSON(url, JSON.toJSONString(paramMap));
        log.info("请求telegram完成，url={}, param:{}, result={}", url, JSON.toJSONString(paramMap), result);
    }

}
