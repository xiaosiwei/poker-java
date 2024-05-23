package com.nt.repository.user.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.nt.repository.user.AppConfigRepository;
import com.nt.repository.user.domain.AppConfigDO;
import com.nt.repository.user.mapper.AppConfigMapper;
import com.google.common.cache.Cache;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;

import javax.annotation.Resource;

@Repository
@Slf4j
public class AppConfigRepositoryImpl extends ServiceImpl<AppConfigMapper, AppConfigDO> implements AppConfigRepository {


    @Resource
    private Cache<String, AppConfigDO> configCache;

    @Override
    public AppConfigDO getByParamKey(String paramKey) {
        AppConfigDO configDO = configCache.getIfPresent(paramKey);
        if (null == configDO) {
            synchronized (AppConfigRepositoryImpl.class) {
                configDO = configCache.getIfPresent(paramKey);
                if (null == configDO) {
                    LambdaQueryWrapper<AppConfigDO> queryWrapper = new LambdaQueryWrapper<>();
                    queryWrapper.eq(AppConfigDO::getParamKey, paramKey);
                    configDO = getOne(queryWrapper);
                    if (null != configDO) {
                        configCache.put(paramKey, configDO);
                    }
                }
            }
        }
        return configDO;

    }
}
