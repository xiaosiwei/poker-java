package com.nt.service;

import com.nt.common.enums.AppConfigType;
import com.nt.common.enums.ChainPlatWalletEnum;
import com.nt.model.dto.PlatformWalletConfigBO;

public interface AppConfigService {
    PlatformWalletConfigBO getPlatformConfig(ChainPlatWalletEnum walletEnum);

    String getString(AppConfigType configType);

    <T> T getObject(AppConfigType configType, Class<T> clazz);

}
