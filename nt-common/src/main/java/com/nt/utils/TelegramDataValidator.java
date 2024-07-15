package com.nt.utils;

import com.alibaba.fastjson2.JSONObject;
import com.nt.common.exception.APIRuntimeException;
import com.nt.common.exception.IResponseStatusMsg;
import lombok.extern.slf4j.Slf4j;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

@Slf4j
public class TelegramDataValidator {

    private static final String WEB_APP_DATA_KEY = "WebAppData";

//    public static void main(String[] args) throws Exception {
//        JSONObject authData = JSON.parseObject("{\"query_id\":\"AAHi8AQpAwAAAOLwBClqVLbR\",\"user\":{\"id\":7130640610,\"first_name\":\"Crar\",\"last_name\":\"tisy\",\"username\":\"crartisy\",\"language_code\":\"en\",\"allows_write_to_pm\":true},\"auth_date\":\"1721008825\",\"hash\":\"6900c6913d6a0d6d73eebd4e95691b88f15f9cef8ab0c7fc775c12394a7dbdda\"}");
//
//        dataIsValid(authData);
//
//        System.out.println("success!!!!!!!!!!!!!!");
//
//    }

    public static void dataIsValid(String botToken, JSONObject authData) {
        try {
            String providedHash = authData.getString("hash");
            String newHash = genHashFromData(botToken, authData);
            if (!newHash.equals(providedHash)) {
                throw new RuntimeException("data is not from tg");
            }
        } catch (Exception e) {
            log.error("check tg data exception", e);
            throw new APIRuntimeException(IResponseStatusMsg.APIEnum.DATA_NOT_FROM_TG);
        }
        Long seconds = authData.getLong("auth_date");
        if (Instant.now().getEpochSecond() - seconds > 86400) {
            throw new APIRuntimeException(IResponseStatusMsg.APIEnum.DATA_TIME_OUT);
        }
    }

    private static String genHashFromData(String botToken, Map<String, Object> authData) throws Exception {
        authData.remove("hash");
        // 构建数据字符串
        List<String> dataCheckArr = new ArrayList<>();
        for (Map.Entry<String, Object> entry : authData.entrySet()) {
            dataCheckArr.add(entry.getKey() + "=" + entry.getValue());
        }
        Collections.sort(dataCheckArr);
        String dataCheckString = String.join("\n", dataCheckArr);

        // 生成密钥和签名
        byte[] secretKey = generateSecretKey(botToken);
        return calculateHmacSHA256(secretKey, dataCheckString);
    }

    private static byte[] generateSecretKey(String botToken) throws Exception {
        Mac mac = Mac.getInstance("HmacSHA256");
        SecretKeySpec secretKeySpec = new SecretKeySpec(WEB_APP_DATA_KEY.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
        mac.init(secretKeySpec);
        return mac.doFinal(botToken.getBytes(StandardCharsets.UTF_8));
    }

    private static String calculateHmacSHA256(byte[] secretKey, String data) throws Exception {
        Mac sha256Hmac = Mac.getInstance("HmacSHA256");
        SecretKeySpec secretKeySpec = new SecretKeySpec(secretKey, "HmacSHA256");
        sha256Hmac.init(secretKeySpec);
        byte[] hashBytes = sha256Hmac.doFinal(data.getBytes(StandardCharsets.UTF_8));
        return bytesToHex(hashBytes);
    }

    private static String bytesToHex(byte[] bytes) {
        StringBuilder hashString = new StringBuilder();
        for (byte b : bytes) {
            hashString.append(String.format("%02x", b));
        }
        return hashString.toString();
    }
}
