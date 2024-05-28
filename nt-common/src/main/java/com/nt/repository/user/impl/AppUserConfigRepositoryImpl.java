package com.nt.repository.user.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.nt.common.enums.UserConfigType;
import com.nt.repository.user.AppUserConfigRepository;
import com.nt.repository.user.domain.AppUserConfigDO;
import com.nt.repository.user.mapper.AppUserConfigMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;

@Repository
@Slf4j
public class AppUserConfigRepositoryImpl extends ServiceImpl<AppUserConfigMapper, AppUserConfigDO> implements AppUserConfigRepository {


    @Override
    public AppUserConfigDO getByUserId(Long userId, String key) {
        LambdaQueryWrapper<AppUserConfigDO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AppUserConfigDO::getParamKey, key);
        wrapper.eq(AppUserConfigDO::getUserId, userId);
        wrapper.last("LIMIT 1");
        return getOne(wrapper);
    }
}
