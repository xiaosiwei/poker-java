package com.nt.service.impl;

import com.alibaba.fastjson2.JSON;
import com.nt.common.enums.AppConfigType;
import com.nt.common.enums.ChainPlatWalletEnum;
import com.nt.model.dto.PlatformWalletConfigBO;
import com.nt.repository.user.AppConfigRepository;
import com.nt.repository.user.domain.AppConfigDO;
import com.nt.service.AppConfigService;
import com.nt.utils.NtWalletUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.Objects;

@Slf4j
@Service
public class AppConfigServiceImpl implements AppConfigService {

    private static final String D09_CONTRACT = "D09_CONTRACT";

    @Resource
    private AppConfigRepository configRepository;

    @Override
    public String getString(AppConfigType configType) {
        AppConfigDO configDO = configRepository.getByParamKey(configType.name());
        return null == configDO ? null : configDO.getParamValue();
    }

    @Override
    public BigDecimal getBigDecimal(AppConfigType configType) {
        AppConfigDO configDO = configRepository.getByParamKey(configType.name());
        return null == configDO || StringUtils.isBlank(configDO.getParamValue()) ? null : new BigDecimal(configDO.getParamValue().trim());
    }

    @Override
    public void setBigDecimal(AppConfigType configType, BigDecimal value) {
        AppConfigDO configDO = configRepository.getByParamKey(configType.name());
        if (null == configDO) {
            configDO = new AppConfigDO();
            configDO.setStatus(1);
            configDO.setParamKey(configType.name());
            configDO.setParamValue(value == null ? null : value.toPlainString());
            configRepository.save(configDO);
        } else {
            configDO.setParamValue(value == null ? null : value.toPlainString());
            configRepository.updateById(configDO);
        }
    }

}
