package com.nt.common.filter;


import com.nt.utils.RandomCodeUtils;
import com.nt.utils.RequestContext;
import com.nt.utils.ServletUtils;
import com.nt.utils.StringBizUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.logging.log4j.ThreadContext;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@Slf4j
@Component
public class MainInterceptor implements HandlerInterceptor {


    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        String requestId = RandomCodeUtils.genCode(20);
        //写入日志ID
        ThreadContext.put("logId", requestId);
        RequestContext.set(ServletUtils.getClientIp(request), System.currentTimeMillis(), requestId);
        log.info("[http request] request begin,  method:{}, uri:{}", request.getMethod(), request.getRequestURI());
        return true;
    }



    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) throws Exception {
        log.info("[http request] request completed, method:{}, uri:{}, resp:{}, cost:{}ms", request.getMethod(), request.getRequestURI(), response.getStatus(),
                System.currentTimeMillis() - RequestContext.getReqTime());
        RequestContext.remove();
        ThreadContext.remove("logId");
    }
}
