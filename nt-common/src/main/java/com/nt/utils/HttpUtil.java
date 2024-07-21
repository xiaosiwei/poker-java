package com.nt.utils;

import com.alibaba.fastjson2.JSON;
import lombok.extern.slf4j.Slf4j;
import okhttp3.*;
import org.apache.commons.collections4.MapUtils;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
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
            log.info("internet request completed，URL={}, jsonParams={}, response={}", url, json, response.code());
            if (response.isSuccessful() && null != response.body()) {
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
            log.info("internet request completed，URL={}, headers={} response={}",
                    url, headers == null ? "NULL" : JSON.toJSONString(headers), response.code());
            if (response.isSuccessful() && null != response.body()) {
                return response.body().string();
            }
            throw new RuntimeException("resp code is not 200");
        } catch (Exception e) {
            log.error("internet request exception", e);
            throw new RuntimeException("internet request exception!!!");
        }
    }

    public static File downloadImage(String imageUrl) {
        Request request = new Request.Builder()
                .url(imageUrl)
                .build();
        try (okhttp3.Response response = getClient().newCall(request).execute()) {
            log.info("internet request completed，URL={}, response={}", imageUrl, response.code());
            if (!response.isSuccessful()) {
                return null;
            }
            File tempFile = File.createTempFile("image", ".jpg");
            try (ResponseBody body = response.body();
                 InputStream inputStream = body.byteStream();
                 FileOutputStream outputStream = new FileOutputStream(tempFile)) {
                byte[] buffer = new byte[4096];
                int bytesRead;
                while ((bytesRead = inputStream.read(buffer)) != -1) {
                    outputStream.write(buffer, 0, bytesRead);
                }
                outputStream.flush();
            }
            return tempFile;
        } catch (Exception e) {
            log.error("internet request exception", e);
            return null;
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

