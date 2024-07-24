package com.nt.components;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.nt.utils.HttpUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;


@Component
@Slf4j
public class TelegramRequest {

    private static final String SSL_CERT = "-----BEGIN CERTIFICATE-----\\nMIIFBTCCA+2gAwIBAgISAwqpXoIB33zjndGWz2Msm7wnMA0GCSqGSIb3DQEBCwUA \\nMDMxCzAJBgNVBAYTAlVTMRYwFAYDVQQKEw1MZXQncyBFbmNyeXB0MQwwCgYDVQQD \\nEwNSMTAwHhcNMjQwNjI0MTIzMTA2WhcNMjQwOTIyMTIzMTA1WjAmMSQwIgYDVQQD \\nExt3d3cuc3dvcmRzYXJ0aXN0MDAxLmRpZ2l0YWwwggEiMA0GCSqGSIb3DQEBAQUA \\nA4IBDwAwggEKAoIBAQDA7U67LpDtzj7CN4+ugZl7FcB4RR/srhJeLfAX5YxC1lBT \\nLzbiflm4xnZGXAXjkNpo0w064cK//IjVBsGenX79yBSVeEBtL/nc7Ri3WOPsxcr+\\nkQHXZBPX5Ygd185h4AIN7fjXWkmev0R3S8ojfyJbd7JSfnuZZNwTLSw9lV2O+avG\\n8T+sBtA7mpodDtqbbuIxO5BJKrwEluQC9yJCpr0KdiWbrpho33rvex53HF34n4wD\\n7zfPiPqBL3jHRMZgOBZx4w8JGlb6gIczSTNN1okVv5c8xdriSB5f+aotgCVh2Itx\\nxT5n8lgwfqlI1YttXQb8HKPm3KICEpv3bhOEmG/LAgMBAAGjggIeMIICGjAOBgNV\\nHQ8BAf8EBAMCBaAwHQYDVR0lBBYwFAYIKwYBBQUHAwEGCCsGAQUFBwMCMAwGA1Ud\\nEwEB/wQCMAAwHQYDVR0OBBYEFCJqPowSEfUQe+5mOU8/+WltnnSpMB8GA1UdIwQY\\nMBaAFLu8w0el5LypxsOkcgwQjaI14cjoMFcGCCsGAQUFBwEBBEswSTAiBggrBgEF\\nBQcwAYYWaHR0cDovL3IxMC5vLmxlbmNyLm9yZzAjBggrBgEFBQcwAoYXaHR0cDov\\nL3IxMC5pLmxlbmNyLm9yZy8wJgYDVR0RBB8wHYIbd3d3LnN3b3Jkc2FydGlzdDAw\\nMS5kaWdpdGFsMBMGA1UdIAQMMAowCAYGZ4EMAQIBMIIBAwYKKwYBBAHWeQIEAgSB\\n9ASB8QDvAHUASLDja9qmRzQP5WoC+p0w6xxSActW3SyB2bu/qznYhHMAAAGQSnFu\\n7gAABAMARjBEAiAgsJ2W+S1DwJ35ElrdZqYsl+KbDXlUMfqKUk8Ab9zkkwIgRUuZ\\neuHNJxcXkWgrTWIkYmjWX/QAOHvadvv5EI3zgDUAdgAZmBBxCfDWUi4wgNKeP2S7\\ng24ozPkPUo7u385KPxa0ygAAAZBKcW78AAAEAwBHMEUCIQDtQr5KGIyCCS0kTScr\\nrqP1yOtr3SsLTCcY55TZRLkHzAIgU8EOjVqgvB1LDvIEpWajBEdgGJrijQM6PCH3\\nWVb1zfowDQYJKoZIhvcNAQELBQADggEBAJ0mFKL3uw/ade5pSsTXi6BPdxC6Ke1G\\nVkAE73QQiC7QJ5ltwQyUA23hFTQjTBR2ZQlOJ4ygy+orgnqDL4SYJBrDDm0nkBYd\\nDoNeHk+Jus7hM5G4nqA0LXtCgTDci4BJiKrBNjEack3qYMgF0f9H/wnBB1/ziCpM\\n2rUXudwO0amD2iFH5TlIRIPdJNLoXr1/wkGmIf3AJuFs4mE1HFQID7xk+p2F8G+b\\ndIqKBSt3th1My01NEk1MUXLJNGWqLUUxsSyU2PfJrJAUxgVLVDM3Fako6+oELQEW\\n4eQDnWS9gW+O4+WIel0qLgcB4KIuy8/uGBpYArKViXBTMin/bCmIsTs=\\n-----END CERTIFICATE-----";

    private static final String DOMAIN = "https://api.telegram.org";

    private static final String SET_WEBHOOK = "/bot%s/setWebhook";

    private static final String REMOVE_WEBHOOK = "/bot%s/deleteWebhook";
    private static final String GET_AVATAR_FIELD = "/bot%s/getUserProfilePhotos";

    private static final String GET_FILE = "/bot%s/getFile";

    private static final String FILE_PREFIX = "https://api.telegram.org/file/bot%s/";

    // /api/telegram/callback/{username}/{callbackKey}
    private static final String CALL_BACK_PATH = "/nt-telegram/api/telegram/callback/%s/%s";


    public void bindCallback(String botToken, String domain, String username, String callbackKey) {
        String url = DOMAIN.concat(String.format(SET_WEBHOOK, botToken));
        String callback = domain.concat(String.format(CALL_BACK_PATH, username, callbackKey));
        Map<String, String> paramMap = new HashMap<>();
        paramMap.put("url", callback);
        paramMap.put("certificate", SSL_CERT);
        String result = HttpUtil.doPostJSON(url, JSON.toJSONString(paramMap));
        log.info("request tg completed，url={}, param:{}, result={}", url, JSON.toJSONString(paramMap), result);
    }

    public void removeCallback(String botToken) {
        String url = DOMAIN.concat(String.format(REMOVE_WEBHOOK, botToken));
        String result = HttpUtil.doPostJSON(url, JSON.toJSONString(new HashMap<>()));
        log.info("request tg completed，url={}, param:{}, result={}", url, JSON.toJSONString(new HashMap<>()), result);
    }

    public String getAvatar(String botToken, long tgUserId) {
        String avatarId = this.getAvatarFileId(botToken, tgUserId);
        log.info("TG request -> tgUserId={}, 获取到的头像ID:{}", tgUserId, botToken);
        if (StringUtils.isNotBlank(avatarId)) {
            return getFileUrlById(botToken, avatarId);
        }
        return null;
    }

    private String getAvatarFileId(String botToken, long tgUserId) {
        String url = DOMAIN.concat(String.format(GET_AVATAR_FIELD, botToken));
        Map<String, Object> paramMap = new HashMap<>();
        paramMap.put("user_id", tgUserId);
        paramMap.put("offset", 0);
        paramMap.put("limit", 1);
        String result = HttpUtil.doPostJSON(url, JSON.toJSONString(paramMap));
        log.info("request tg completed，url={}, param:{}, result={}", url, JSON.toJSONString(paramMap), result);
        if (StringUtils.isNotBlank(result)) {
            JSONObject fileObj = JSON.parseObject(result);
            if (fileObj.getBoolean("ok") && fileObj.containsKey("result")) {
                JSONObject resultObj = fileObj.getJSONObject("result");
                // 有设置自己的头像
                if (resultObj.containsKey("photos") && resultObj.getInteger("total_count") > 0) {
                    JSONObject avatarObj = resultObj.getJSONArray("photos").getJSONArray(0).getJSONObject(0);
                    return avatarObj.getString("file_id");
                }
            }
        }
        return null;
    }

    private String getFileUrlById(String botToken, String fileId) {
        String url = DOMAIN.concat(String.format(GET_FILE, botToken));
        Map<String, Object> paramMap = new HashMap<>();
        paramMap.put("file_id", fileId);
        String result = HttpUtil.doPostJSON(url, JSON.toJSONString(paramMap));
        log.info("request tg completed，url={}, param:{}, result={}", url, JSON.toJSONString(paramMap), result);
        if (StringUtils.isNotBlank(result)) {
            JSONObject fileObj = JSON.parseObject(result);
            if (fileObj.getBoolean("ok") && fileObj.containsKey("result")) {
                JSONObject resultObj = fileObj.getJSONObject("result");
                // 有设置自己的头像
                if (resultObj.containsKey("file_path")) {
                    return String.format(FILE_PREFIX, botToken).concat(resultObj.getString("file_path"));
                }
            }
        }
        return null;
    }

}
