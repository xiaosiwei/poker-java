package com.nt.common.filter;


import com.nt.utils.StringBizUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.logging.log4j.ThreadContext;

import javax.servlet.*;
import javax.servlet.annotation.WebFilter;
import java.io.IOException;

@Slf4j
@WebFilter(filterName = "mainFilter", urlPatterns = {"/api/*"})
public class MainFilter implements Filter {


    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) throws IOException, ServletException {
        //写入日志ID
        ThreadContext.put("logId", StringBizUtils.simpleUUID());
        chain.doFilter(request, response);
    }

}
