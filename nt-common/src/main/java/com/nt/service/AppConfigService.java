package com.nt.service;

import com.nt.common.enums.AppConfigType;
import com.nt.common.enums.ChainPlatWalletEnum;
import com.nt.model.dto.PlatformWalletConfigBO;

import java.math.BigDecimal;

public interface AppConfigService {
    PlatformWalletConfigBO getPlatformConfig(ChainPlatWalletEnum walletEnum);

    String getString(AppConfigType configType);

    BigDecimal getBigDecimal(AppConfigType configType);

    void setBigDecimal(AppConfigType configType, BigDecimal value);

    <T> T getObject(AppConfigType configType, Class<T> clazz);

}
