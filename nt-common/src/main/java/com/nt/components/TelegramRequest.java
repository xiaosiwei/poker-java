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

    private static final String SSL_CERT = "-----BEGIN CERTIFICATE-----\\nMIIFBTCCA+2gAwIBAgISAwqpXoIB33zjndGWz2Msm7wnMA0GCSqGSIb3DQEBCwUA \\nMDMxCzAJBgNVBAYTAlVTMRYwFAYDVQQKEw1MZXQncyBFbmNyeXB0MQwwCgYDVQQD \\nEwNSMTAwHhcNMjQwNjI0MTIzMTA2WhcNMjQwOTIyMTIzMTA1WjAmMSQwIgYDVQQD \\nExt3d3cuc3dvcmRzYXJ0aXN0MDAxLmRpZ2l0YWwwggEiMA0GCSqGSIb3DQEBAQUA \\nA4IBDwAwggEKAoIBAQDA7U67LpDtzj7CN4+ugZl7FcB4RR/srhJeLfAX5YxC1lBT \\nLzbiflm4xnZGXAXjkNpo0w064cK//IjVBsGenX79yBSVeEBtL/nc7Ri3WOPsxcr+\\nkQHXZBPX5Ygd185h4AIN7fjXWkmev0R3S8ojfyJbd7JSfnuZZNwTLSw9lV2O+avG\\n8T+sBtA7mpodDtqbbuIxO5BJKrwEluQC9yJCpr0KdiWbrpho33rvex53HF34n4wD\\n7zfPiPqBL3jHRMZgOBZx4w8JGlb6gIczSTNN1okVv5c8xdriSB5f+aotgCVh2Itx\\nxT5n8lgwfqlI1YttXQb8HKPm3KICEpv3bhOEmG/LAgMBAAGjggIeMIICGjAOBgNV\\nHQ8BAf8EBAMCBaAwHQYDVR0lBBYwFAYIKwYBBQUHAwEGCCsGAQUFBwMCMAwGA1Ud\\nEwEB/wQCMAAwHQYDVR0OBBYEFCJqPowSEfUQe+5mOU8/+WltnnSpMB8GA1UdIwQY\\nMBaAFLu8w0el5LypxsOkcgwQjaI14cjoMFcGCCsGAQUFBwEBBEswSTAiBggrBgEF\\nBQcwAYYWaHR0cDovL3IxMC5vLmxlbmNyLm9yZzAjBggrBgEFBQcwAoYXaHR0cDov\\nL3IxMC5pLmxlbmNyLm9yZy8wJgYDVR0RBB8wHYIbd3d3LnN3b3Jkc2FydGlzdDAw\\nMS5kaWdpdGFsMBMGA1UdIAQMMAowCAYGZ4EMAQIBMIIBAwYKKwYBBAHWeQIEAgSB\\n9ASB8QDvAHUASLDja9qmRzQP5WoC+p0w6xxSActW3SyB2bu/qznYhHMAAAGQSnFu\\n7gAABAMARjBEAiAgsJ2W+S1DwJ35ElrdZqYsl+KbDXlUMfqKUk8Ab9zkkwIgRUuZ\\neuHNJxcXkWgrTWIkYmjWX/QAOHvadvv5EI3zgDUAdgAZmBBxCfDWUi4wgNKeP2S7\\ng24ozPkPUo7u385KPxa0ygAAAZBKcW78AAAEAwBHMEUCIQDtQr5KGIyCCS0kTScr\\nrqP1yOtr3SsLTCcY55TZRLkHzAIgU8EOjVqgvB1LDvIEpWajBEdgGJrijQM6PCH3\\nWVb1zfowDQYJKoZIhvcNAQELBQADggEBAJ0mFKL3uw/ade5pSsTXi6BPdxC6Ke1G\\nVkAE73QQiC7QJ5ltwQyUA23hFTQjTBR2ZQlOJ4ygy+orgnqDL4SYJBrDDm0nkBYd\\nDoNeHk+Jus7hM5G4nqA0LXtCgTDci4BJiKrBNjEack3qYMgF0f9H/wnBB1/ziCpM\\n2rUXudwO0amD2iFH5TlIRIPdJNLoXr1/wkGmIf3AJuFs4mE1HFQID7xk+p2F8G+b\\ndIqKBSt3th1My01NEk1MUXLJNGWqLUUxsSyU2PfJrJAUxgVLVDM3Fako6+oELQEW\\n4eQDnWS9gW+O4+WIel0qLgcB4KIuy8/uGBpYArKViXBTMin/bCmIsTs=\\n-----END CERTIFICATE-----";

    private static final String DOMAIN = "https://api.telegram.org";

    private static final String SET_WEBHOOK = "/bot%s/setWebhook";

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

}
