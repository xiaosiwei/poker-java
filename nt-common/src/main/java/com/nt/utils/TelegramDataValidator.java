package com.nt.utils;

import com.alibaba.fastjson2.JSON;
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

//    public static void main(String[] args) {
//        String str = "{\n" +
//                "    \"query_id\": \"AAHi8AQpAwAAAOLwBCkp6X_I\",\n" +
//                "    \"user\": {\n" +
//                "        \"id\": 7130640610,\n" +
//                "        \"first_name\": \"Crar\",\n" +
//                "        \"last_name\": \"tisy\",\n" +
//                "        \"username\": \"crartisy\",\n" +
//                "        \"language_code\": \"en\",\n" +
//                "        \"allows_write_to_pm\": true\n" +
//                "    },\n" +
//                "    \"auth_date\": \"1721035425\",\n" +
//                "    \"hash\": \"19d3b6c5f1f4c2d238e8485eda94ca81a8237cb809674fe0adfeab0a7f886082\"\n" +
//                "}";
//
//
//        dataIsValid("6973725792:AAGShayGnoNnkUL7MCI94-U8J95rbGgPHOo", JSON.parseObject(str));
//
//        System.out.println("success!!!!!!!!!!!!!!");
//    }

    private static String genHashFromData(String botToken, Map<String, Object> authData) throws Exception {
        authData.remove("hash");
        // 构建数据字符串
        List<String> dataCheckArr = new ArrayList<>();
        for (Map.Entry<String, Object> entry : authData.entrySet()) {
            if (entry.getKey().equals("user")) {
                dataCheckArr.add(entry.getKey() + "=" + JSON.toJSONString(entry.getValue()));
            } else {
                dataCheckArr.add(entry.getKey() + "=" + entry.getValue());
            }

        }
        Collections.sort(dataCheckArr);
        String dataCheckString = String.join("\n", dataCheckArr);

        log.debug("botToken -> [{}]", botToken);
        log.debug("dataCheckString -> [{}]", dataCheckString);

        // 生成密钥和签名
        byte[] secretKey = generateSecretKey(botToken);
        log.debug("secretKey -> [{}]", bytesToHex(secretKey));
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
