// Copyright (C) 2023 Meituan
// All rights reserved
package com.nt.common.filter;

import com.alibaba.fastjson2.JSON;
import com.nt.common.cache.AuthCache;
import com.nt.common.enums.UserTypeEnum;
import com.nt.common.exception.APIRuntimeException;
import com.nt.common.exception.IResponseStatusMsg;
import com.nt.common.filter.AuthRequired;
import com.nt.repository.user.domain.AppUserDO;
import com.nt.utils.AssertUtils;
import com.nt.utils.ServletUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.core.Ordered;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.lang.reflect.Method;

/**
 * @author xiaosiwei
 * @version 1.0
 * @created 2023/3/3 上午10:23
 **/
@Slf4j
@Aspect
@Component
public class AuthInterceptor implements Ordered {

    @Resource
    private AuthCache authCache;

    @Pointcut("within(@com.nt.common.filter.AuthRequired *)")
    public void beanAnnotatedWith() {
    }

    @Pointcut("@annotation(com.nt.common.filter.AuthRequired)")
    public void methodAnnotatedWith() {
    }

    @Pointcut("execution(public * *(..))")
    public void publicMethod() {
    }

    @Around("publicMethod() && beanAnnotatedWith()")
    public Object beanAnnotatedAround(ProceedingJoinPoint joinPoint) throws Throwable {
        String machineCode = ServletUtils.getToken();
        return beanProcess(joinPoint, machineCode);
    }

    @Around("methodAnnotatedWith()")
    public Object methodAnnotatedAround(ProceedingJoinPoint joinPoint) throws Throwable {
        try {
            String machineCode = ServletUtils.getToken();
            return methodProcess(joinPoint, machineCode);
        } finally {
            ServletUtils.remove();
        }
    }

    private Object beanProcess(ProceedingJoinPoint joinPoint, String machineCode) throws Throwable {
        AuthRequired authRequired = (AuthRequired) joinPoint.getSignature().getDeclaringType()
                .getAnnotation(AuthRequired.class);
        Method method = ((MethodSignature) joinPoint.getSignature()).getMethod();
        if (method != null) {
            AuthRequired authRequiredInMethod = method.getAnnotation(AuthRequired.class);
            if (authRequiredInMethod != null) {
                validate(authRequiredInMethod, machineCode);
                return joinPoint.proceed(joinPoint.getArgs());
            }
        }
        validate(authRequired, machineCode);
        return joinPoint.proceed(joinPoint.getArgs());
    }

    private Object methodProcess(ProceedingJoinPoint joinPoint, String machineCode) throws Throwable {
        Method method = ((MethodSignature) joinPoint.getSignature()).getMethod();
        AuthRequired authRequired = method.getAnnotation(AuthRequired.class);
        validate(authRequired, machineCode);
        return joinPoint.proceed(joinPoint.getArgs());
    }

    private void validate(AuthRequired authRequired, String token) {
        log.info("Validate -> 用户权限校验, token={}", token);
        if (authRequired == null) {
            return;
        }
        if (StringUtils.isEmpty(token)) {
            if (authRequired.required()) {
                throw new APIRuntimeException(IResponseStatusMsg.APIEnum.LOGIN_REQUIRED);
            }
            log.error("d09token为空");
            return;
        }
        AppUserDO userDO = authCache.get(token);

        // 没取到或者过期
        AssertUtils.notNull(userDO, IResponseStatusMsg.APIEnum.USER_EXPIRE);
        // 判断权限
        boolean hasPermission = true;
        UserTypeEnum[] userTypeArr = authRequired.userTypes();
        if (userTypeArr != null && userTypeArr.length > 0) {
            hasPermission = false;
            for (UserTypeEnum userTypeEnum : userTypeArr) {
                if (userTypeEnum.equalByCode(userDO.getUserType())) {
                    hasPermission = true;
                    break;
                }
            }
        }
        if (!hasPermission) {
            log.error("有用户尝试越权访问!!! 用户信息:{}", JSON.toJSONString(userDO));
            throw new APIRuntimeException(IResponseStatusMsg.APIEnum.USER_AUTH_FAIL_ROOT);
        }
//        将操作人信息放入trace
        ServletUtils.setUserLogin(userDO);
    }

    @Override
    public int getOrder() {
        return Ordered.HIGHEST_PRECEDENCE;
    }
}