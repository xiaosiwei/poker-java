// All rights reserved
package com.nt.filter;

import com.alibaba.fastjson2.JSON;
import com.nt.common.cache.AdminAuthCache;
import com.nt.common.enums.UserTypeEnum;
import com.nt.common.exception.APIRuntimeException;
import com.nt.common.exception.IResponseStatusMsg;
import com.nt.model.dto.AdminTokenDTO;
import com.nt.utils.AdminServletUtils;
import com.nt.utils.AssertUtils;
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
 * @version 1.0
 * @created 2023/3/3 上午10:23
 **/
@Slf4j
@Aspect
@Component
public class AdminAuthInterceptor implements Ordered {

    @Resource
    private AdminAuthCache adminAuthCache;

    @Pointcut("within(@com.nt.filter.AdminAuthRequired *)")
    public void beanAnnotatedWith() {
    }

    @Pointcut("@annotation(com.nt.filter.AdminAuthRequired)")
    public void methodAnnotatedWith() {
    }

    @Pointcut("execution(public * *(..))")
    public void publicMethod() {
    }

    @Around("publicMethod() && beanAnnotatedWith()")
    public Object beanAnnotatedAround(ProceedingJoinPoint joinPoint) throws Throwable {
        String machineCode = AdminServletUtils.getToken();
        return beanProcess(joinPoint, machineCode);
    }

    @Around("methodAnnotatedWith()")
    public Object methodAnnotatedAround(ProceedingJoinPoint joinPoint) throws Throwable {
        try {
            String machineCode = AdminServletUtils.getToken();
            return methodProcess(joinPoint, machineCode);
        } finally {
            AdminServletUtils.remove();
        }
    }

    private Object beanProcess(ProceedingJoinPoint joinPoint, String machineCode) throws Throwable {
        AdminAuthRequired authRequired = (AdminAuthRequired) joinPoint.getSignature().getDeclaringType()
                .getAnnotation(AdminAuthRequired.class);
        Method method = ((MethodSignature) joinPoint.getSignature()).getMethod();
        if (method != null) {
            AdminAuthRequired authRequiredInMethod = method.getAnnotation(AdminAuthRequired.class);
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
        AdminAuthRequired authRequired = method.getAnnotation(AdminAuthRequired.class);
        validate(authRequired, machineCode);
        return joinPoint.proceed(joinPoint.getArgs());
    }

    private void validate(AdminAuthRequired authRequired, String token) {
        log.info("Validate -> user auth check, token={}", token);
        if (authRequired == null) {
            return;
        }
        if (StringUtils.isEmpty(token)) {
            if (authRequired.required()) {
                throw new APIRuntimeException(IResponseStatusMsg.APIEnum.LOGIN_REQUIRED);
            }
            log.error("admin_token is empty");
            return;
        }
        AdminTokenDTO tokenDTO = adminAuthCache.get(token);

        // 没取到或者过期
        AssertUtils.notNull(tokenDTO, IResponseStatusMsg.APIEnum.USER_EXPIRE);
        // 判断权限
        boolean hasPermission = true;
        UserTypeEnum[] userTypeArr = authRequired.userTypes();
        if (userTypeArr != null && userTypeArr.length > 0) {
            hasPermission = false;
            for (UserTypeEnum userTypeEnum : userTypeArr) {
                if (userTypeEnum.equalByCode(tokenDTO.getUserType())) {
                    hasPermission = true;
                    break;
                }
            }
        }
        if (!hasPermission) {
            log.error("user request over his permission , token:{}", JSON.toJSONString(tokenDTO));
            throw new APIRuntimeException(IResponseStatusMsg.APIEnum.USER_AUTH_FAIL_ROOT);
        }
//        将操作人信息放入trace
        AdminServletUtils.setUserLogin(tokenDTO);
    }

    @Override
    public int getOrder() {
        return Ordered.HIGHEST_PRECEDENCE;
    }
}