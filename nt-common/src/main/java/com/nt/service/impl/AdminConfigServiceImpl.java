package com.nt.service.impl;

import com.alibaba.fastjson2.JSON;
import com.nt.common.enums.UserConfigType;
import com.nt.repository.user.AdminConfigRepository;
import com.nt.repository.user.domain.AdminConfigDO;
import com.nt.service.AdminConfigService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;

@Slf4j
@Service
public class AdminConfigServiceImpl implements AdminConfigService {

    @Resource
    private AdminConfigRepository userConfigRepository;

    @Override
    public BigDecimal getBigDecimal(Long userId, UserConfigType configType) {
        AdminConfigDO configDO = userConfigRepository.getByAdminUserId(userId, configType.name());
        return null == configDO ? null : new BigDecimal(configDO.getParamValue().trim());
    }

    @Override
    public <T> T getObject(Long userId, UserConfigType configType, Class<T> clazz) {
        AdminConfigDO configDO = userConfigRepository.getByAdminUserId(userId, configType.name());
        return null == configDO ? null : JSON.parseObject(configDO.getParamValue(), clazz);
    }

    @Override
    public String getString(Long adminUserId, UserConfigType configType) {
        AdminConfigDO configDO = userConfigRepository.getByAdminUserId(adminUserId, configType.name());
        return null == configDO ? null : configDO.getParamValue();
    }

    @Override
    public void setString(Long adminUserId, UserConfigType configType, String value) {
        AdminConfigDO configDO = userConfigRepository.getByAdminUserId(adminUserId, configType.name());
        if (null == configDO) {
            configDO = new AdminConfigDO();
            configDO.setParamKey(configType.name());
            configDO.setAdminUserId(adminUserId);
            configDO.setParamValue(value);
            userConfigRepository.save(configDO);
        } else {
            configDO.setParamValue(value);
            userConfigRepository.updateById(configDO);
        }
    }
}
