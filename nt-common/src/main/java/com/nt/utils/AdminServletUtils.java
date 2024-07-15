// All rights reserved
package com.nt.utils;

import com.nt.common.enums.UserTypeEnum;
import com.nt.model.dto.AdminTokenDTO;
import org.apache.commons.lang3.StringUtils;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.HttpServletRequest;

/**
 * @version 1.0
 * @created 2023/3/3 上午10:26
 **/
public class AdminServletUtils {
    private static final ThreadLocal<AdminTokenDTO> currentUser = new ThreadLocal<>();

    public static HttpServletRequest getRequest() {
        if(RequestContextHolder.getRequestAttributes() == null){
            return null;
        }
        return ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes()).getRequest();
    }

    public static void setUserLogin(AdminTokenDTO userLogin) {
        currentUser.set(userLogin);
    }

    public static void remove() {
        currentUser.remove();
    }

    public static AdminTokenDTO getUserLogin() {
        return currentUser.get();
    }

    public static Long getAdminUserId() {
        AdminTokenDTO tokenDTO = currentUser.get();
        if (null == tokenDTO) {
            return null;
        }
        return UserTypeEnum.MANAGER_OPERATOR.equalByCode(tokenDTO.getUserType())
                || UserTypeEnum.AGENT_OPERATOR.equalByCode(tokenDTO.getUserType()) ? tokenDTO.getAdminUserId() : tokenDTO.getId();
    }

    public static String getToken() {
        return getToken(getRequest());
    }

    public static String getToken(HttpServletRequest request) {
        if (request == null) {
            return null;
        }

        String headerToken = request.getHeader("ntoken");
        if (StringUtils.isNotEmpty(headerToken)) {
            return headerToken;
        }

        return null;
    }

    /**
     * 获取客户机的ip地址
     * @param request
     * @return
     */
    public static String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("x-forwarded-for");
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("http_client_ip");
        }
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("HTTP_X_FORWARDED_FOR");
        }
        // 如果是多级代理，那么取第一个ip为客户ip
        if (ip != null && ip.indexOf(",") != -1) {
            ip = ip.substring(ip.lastIndexOf(",") + 1, ip.length()).trim();
        }
        return ip;
    }
}
