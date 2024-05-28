package com.nt.service;

import com.nt.common.enums.UserConfigType;

import java.math.BigDecimal;

/**
 * @Author tutu
 * @Date 2024/5/27
 **/
public interface AppUserConfigService {

    BigDecimal getBigDecimal(Long userId, UserConfigType configType);

    <T> T getObject(Long userId, UserConfigType configType, Class<T> clazz);

    String getString(Long userId, UserConfigType configType);

}
