package com.nt.service.impl;

import com.alibaba.fastjson2.JSON;
import com.nt.common.enums.UserConfigType;
import com.nt.repository.user.AppUserConfigRepository;
import com.nt.repository.user.domain.AppUserConfigDO;
import com.nt.repository.user.domain.AppUserDO;
import com.nt.service.AppUserConfigService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;

@Slf4j
@Service
public class AppUserConfigServiceImpl implements AppUserConfigService {

    @Resource
    private AppUserConfigRepository userConfigRepository;

    @Override
    public BigDecimal getBigDecimal(Long userId, UserConfigType configType) {
        AppUserConfigDO configDO = userConfigRepository.getByUserId(userId, configType.name());
        return null == configDO ? null : new BigDecimal(configDO.getParamValue().trim());
    }

    @Override
    public <T> T getObject(Long userId, UserConfigType configType, Class<T> clazz) {
        AppUserConfigDO configDO = userConfigRepository.getByUserId(userId, configType.name());
        return null == configDO ? null : JSON.parseObject(configDO.getParamValue(), clazz);
    }

    @Override
    public String getString(Long userId, UserConfigType configType) {
        AppUserConfigDO configDO = userConfigRepository.getByUserId(userId, configType.name());
        return null == configDO ? null : configDO.getParamValue();
    }

    @Override
    public void setString(AppUserDO userDO, UserConfigType configType, String value) {
        AppUserConfigDO configDO = userConfigRepository.getByUserId(userDO.getId(), configType.name());
        if (null == configDO) {
            configDO = new AppUserConfigDO();
            configDO.setUserId(userDO.getId());
            configDO.setParamKey(configType.name());
            configDO.setAdminUserId(userDO.getAdminUserId());
            configDO.setParamValue(value);
            userConfigRepository.save(configDO);
        } else {
            configDO.setParamValue(value);
            userConfigRepository.updateById(configDO);
        }
    }
}
