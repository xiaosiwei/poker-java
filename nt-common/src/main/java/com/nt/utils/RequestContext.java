// All rights reserved
package com.nt.utils;

import lombok.Data;

/**
 * @version 1.0
 * @created 2023/3/3 上午10:26
 **/
public class RequestContext {
    private static final ThreadLocal<ReqContext> CONTEXT = new ThreadLocal<>();

    public static Long getReqTime() {
        ReqContext context = CONTEXT.get();
        return null == context ? 0L : context.getRequestTime();
    }

    public static String getIp() {
        ReqContext context = CONTEXT.get();
        return null == context ? "" : context.getIp();
    }

    public static String getRequestId() {
        ReqContext context = CONTEXT.get();
        return null == context ? "" : context.getRequestId();
    }

    public static void set(String ip, long mills, String requestId) {
        ReqContext context = new ReqContext();
        context.setRequestTime(mills);
        context.setIp(ip);
        context.setRequestId(requestId);
        CONTEXT.set(context);
    }

    public static void remove(){
        CONTEXT.remove();
    }

    @Data
    static class ReqContext {
        private Long requestTime;

        private String ip;

        private String requestId;
    }

}
