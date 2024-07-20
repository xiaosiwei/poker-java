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

    private static final String BASE_URL = "http://127.0.0.1:8761/nt-beehive/api/beehive";


    public static void sendMsg(SendMessageReqVO reqVO) {
        AsyncUtils.execute(() -> {
            log.info("Bee -> send mess:{}", JSON.toJSONString(reqVO));
            String url = BASE_URL.concat("/msg/send");
            HttpUtil.doPostJSON(url, JSON.toJSONString(reqVO));
        });
    }

    public static void closeChannel(CloseChannelReqVO reqVO) {
        String url = BASE_URL.concat("/close/channel");
        HttpUtil.doPostJSON(url, JSON.toJSONString(reqVO));
    }

    public static Long getTableSerialNo(TableSerialNoReqVO reqVO) {
//        String url = BASE_URL.concat("/table/serialNo");
//        String res = HttpUtil.doPostJSON(url, JSON.toJSONString(reqVO));
//        if (StringUtils.isNotBlank(res)) {
//            JSONObject resJSON = JSON.parseObject(res);
//            return resJSON.getLong("data");
//        }
//        throw new RuntimeException("invoke beehive error!!!");
        return 1L;
    }

    public static Boolean isLive(Long userId) {
        String url = BASE_URL.concat("/live");
        String res = HttpUtil.doPostJSON(url, JSON.toJSONString(IsLiveReqVO.builder().userId(userId).build()));
        if (StringUtils.isNotBlank(res)) {
            JSONObject resJSON = JSON.parseObject(res);
            return resJSON.getBoolean("data");
        }
        throw new RuntimeException("invoke beehive error!!!");
    }

    public static IsLivesResVO isLives(List<Long> userIds) {
        String url = BASE_URL.concat("/lives");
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
