// Copyright (C) 2023 Meituan
// All rights reserved
package com.nt.interceptor;

import com.nt.common.exception.IBizException;
import com.nt.common.exception.IResponseStatusMsg;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.Ordered;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerExceptionResolver;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.view.json.MappingJackson2JsonView;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.lang.reflect.UndeclaredThrowableException;
import java.util.HashMap;
import java.util.Map;

/**
 * @author xiaosiwei
 * @version 1.0
 * @created 2023/3/2 下午9:39
 **/
@Slf4j
@Component
public class ErrorHandler implements HandlerExceptionResolver, Ordered {
    @Override
    public ModelAndView resolveException(HttpServletRequest request, HttpServletResponse response, Object o,
            Exception e) {
        Throwable realEx = e;
        Integer status = IResponseStatusMsg.APIEnum.SERVER_ERROR.getCode();
        String message = IResponseStatusMsg.APIEnum.SERVER_ERROR.getMessage();
        if (e instanceof UndeclaredThrowableException) {
            realEx = ((UndeclaredThrowableException) e).getUndeclaredThrowable();
        }
        if (realEx instanceof IBizException) {
            IBizException bizException = (IBizException) realEx;
            status = bizException.getCode();
            message = bizException.getMessage();
        }
        log.error("{} error, status:{}. ", request.getRequestURI(), status, e);
        Map<String, Object> map = new HashMap<>(8);
        map.put("status", status);
        map.put("message", message);
        map.put("data", null);
        MappingJackson2JsonView view = new MappingJackson2JsonView();
        view.setAttributesMap(map);
        return new ModelAndView(view);
    }

    @Override
    public int getOrder() {
        return Ordered.LOWEST_PRECEDENCE;
    }
}
