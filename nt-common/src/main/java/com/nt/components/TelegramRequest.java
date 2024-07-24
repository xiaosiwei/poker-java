package com.nt.components;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.nt.utils.HttpUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;


@Component
@Slf4j
public class TelegramRequest {


    private static final String DOMAIN = "https://api.telegram.org";

    private static final String SET_WEBHOOK = "/bot%s/setWebhook";

    private static final String REMOVE_WEBHOOK = "/bot%s/deleteWebhook";
    private static final String GET_AVATAR_FIELD = "/bot%s/getUserProfilePhotos";

    private static final String GET_FILE = "/bot%s/getFile";

    private static final String FILE_PREFIX = "https://api.telegram.org/file/bot%s/";

    // /api/telegram/callback/{username}/{callbackKey}
    private static final String CALL_BACK_PATH = "/nt-telegram/api/telegram/callback/%s/%s";


    @Value("${newtoken.telegram.cert}")
    private String sslCert;

    @Value("${project.env}")
    private String env;

    public void bindCallback(String botToken, String domain, String username, String callbackKey) {
        String url = DOMAIN.concat(String.format(SET_WEBHOOK, botToken));
        String callback = domain.concat(String.format(CALL_BACK_PATH, username, callbackKey));
        Map<String, String> paramMap = new HashMap<>();
        paramMap.put("url", callback);
        if (!env.equals("prod")) {
            paramMap.put("certificate", sslCert);
        }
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
