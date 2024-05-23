package com.nt.common.response;

import org.springframework.core.MethodParameter;
import org.springframework.http.MediaType;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseBodyAdvice;

import java.util.Objects;

@ControllerAdvice
public class ResponseHandler implements ResponseBodyAdvice<Object> {

    private static final String[] swaggerPath = {"swagger-resources", "/v2/api-docs", "/doc.html"};

    @Override
    public boolean supports(MethodParameter methodParameter, Class<? extends HttpMessageConverter<?>> aClass) {
        return true;
    }

    @Override
    public Object beforeBodyWrite(Object body, MethodParameter methodParameter, MediaType mediaType, Class<? extends HttpMessageConverter<?>> aClass, ServerHttpRequest serverHttpRequest, ServerHttpResponse serverHttpResponse) {
        return (isSwagger(serverHttpRequest)
                || !mediaType.includes(MediaType.APPLICATION_JSON)
                || body instanceof RespModel
                || null != Objects.requireNonNull(methodParameter.getMethod()).getAnnotation(NormalResponse.class))
                ? body : RespModel.success(body);
    }

    private Boolean isSwagger(ServerHttpRequest request) {
        for (String path : swaggerPath) {
            if (request.getURI().getPath().contains(path)) {
                return true;
            }
        }
        return false;
    }

}
