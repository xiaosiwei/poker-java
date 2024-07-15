package com.nt.utils;

import com.alibaba.fastjson2.JSON;
import lombok.extern.slf4j.Slf4j;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import org.apache.commons.collections4.MapUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Slf4j
public class HttpUtil {

    private static OkHttpClient okHttpClient;

    public static String doPostJSON(String url, String json) {
        return doPostJSON(url, json, null);
    }

    public static String doPostJSON(String url, String json, Map<String, String> headers) {
        RequestBody requestBody = RequestBody.create(MediaType.parse("application/json; charset=utf-8"), json);

        Request.Builder requestBuilder = new Request.Builder();
        if (null != headers && !headers.isEmpty()) {
            headers.forEach(requestBuilder::header);
        }
        Request request = requestBuilder.url(url).post(requestBody).build();
        try (okhttp3.Response response = getClient().newCall(request).execute()) {
            String result = response.body() == null ? "null" : response.body().toString();
            if (result.length() > 128) {
                result = result.substring(0, 128);
            }
            log.info("internet request completed，URL={}, jsonParams={}, response={}", url, json, result);
            if (response.isSuccessful()) {
                return response.body().string();
            }
            throw new RuntimeException("resp code is not 200");
        } catch (Exception e) {
            log.error("internet request exception", e);
            throw new RuntimeException("internet request exception");
        }
    }

    public static String doGet(String url, Map<String, Object> params, Map<String, String> headers) {
        Request.Builder requestBuilder = new Request.Builder();
        if (null != headers && !headers.isEmpty()) {
            headers.forEach(requestBuilder::header);
        }

        if (MapUtils.isNotEmpty(params)) {
            List<String> paramsList = new ArrayList<>();
            params.forEach((field, val) -> {
                paramsList.add(field + "=" + val);
            });
            String paramStr = String.join("&", paramsList);
            url = url.concat("?").concat(paramStr);
        }
        Request request = requestBuilder.url(url).get().build();
        try (okhttp3.Response response = getClient().newCall(request).execute()) {

            String result = response.body() == null ? "null" : response.body().toString();
            if (result.length() > 128) {
                result = result.substring(0, 128);
            }
            log.info("internet request completed，URL={}, headers={} response={}",
                    url, headers == null ? "NULL" : JSON.toJSONString(headers), result);
            if (response.isSuccessful()) {
                return response.body().string();
            }
            throw new RuntimeException("resp code is not 200");
        } catch (Exception e) {
            log.error("internet request exception", e);
            throw new RuntimeException("internet request exception!!!");
        }
    }

    private static OkHttpClient getClient() {
        if (okHttpClient == null) {
            synchronized (OkHttpClient.class) {
                if (null == okHttpClient) {
                    okHttpClient = SpringContext.getBean(OkHttpClient.class);
                }
            }
        }
        return okHttpClient;
    }
}

