package com.nt.service;

import com.nt.common.enums.UserConfigType;

/**
 * @Author tutu
 * @Date 2024/5/27
 **/
public interface AdminConfigService {

    String getString(Long adminUserId, UserConfigType configType);

    void setString(Long adminUserId, UserConfigType configType, String value);

}
