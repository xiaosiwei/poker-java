package com.nt.utils;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.nt.model.req.beehive.*;
import com.nt.model.res.beehive.IsLivesResVO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.util.List;

/**
 * @Author tutu
 * @Date 2024/5/23
 **/
@Slf4j
public class BeehiveUtils {

    private static final String BASE_URL = "/nt-beehive/api/beehive";


    public static void sendMsg(String host, SendMessageReqVO reqVO) {
        AsyncUtils.execute(() -> {
            log.info("Bee -> send mess:{}", JSON.toJSONString(reqVO));
            String url = host.concat(BASE_URL).concat("/msg/send");
            HttpUtil.doPostJSON(url, JSON.toJSONString(reqVO));
        });
    }

    public static void closeChannel(String host, CloseChannelReqVO reqVO) {
        String url = host.concat(BASE_URL).concat("/close/channel");
        HttpUtil.doPostJSON(url, JSON.toJSONString(reqVO));
    }

    public static Long getTableSerialNo(String host, TableSerialNoReqVO reqVO) {
        String url = host.concat(BASE_URL).concat("/table/serialNo");
        String res = HttpUtil.doPostJSON(url, JSON.toJSONString(reqVO));
        if (StringUtils.isNotBlank(res)) {
            JSONObject resJSON = JSON.parseObject(res);
            return resJSON.getLong("data");
        }
        throw new RuntimeException("invoke beehive error!!!");
    }

    public static Boolean isLive(String host, Long userId) {
        String url = host.concat(BASE_URL).concat("/live");
        String res = HttpUtil.doPostJSON(url, JSON.toJSONString(IsLiveReqVO.builder().userId(userId).build()));
        if (StringUtils.isNotBlank(res)) {
            JSONObject resJSON = JSON.parseObject(res);
            return resJSON.getBoolean("data");
        }
        throw new RuntimeException("invoke beehive error!!!");
    }

    public static IsLivesResVO isLives(String host, List<Long> userIds) {
        String url = host.concat(BASE_URL).concat("/lives");
        String res = HttpUtil.doPostJSON(url, JSON.toJSONString(IsLivesReqVO.builder().userIds(userIds).build()));
        if (StringUtils.isNotBlank(res)) {
            JSONObject resJSON = JSON.parseObject(res);
            if (resJSON.containsKey("data")) {
                return resJSON.getJSONObject("data").toJavaObject(IsLivesResVO.class);
            }
        }
        throw new RuntimeException("invoke beehive error!!!");
    }
}
