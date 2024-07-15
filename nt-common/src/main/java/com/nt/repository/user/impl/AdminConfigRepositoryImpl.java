package com.nt.repository.user.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.nt.repository.user.AdminConfigRepository;
import com.nt.repository.user.domain.AdminConfigDO;
import com.nt.repository.user.mapper.AdminConfigMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;

@Repository
@Slf4j
public class AdminConfigRepositoryImpl extends ServiceImpl<AdminConfigMapper, AdminConfigDO> implements AdminConfigRepository {

    @Override
    public AdminConfigDO getByAdminUserId(Long adminUserId, String key) {
        LambdaQueryWrapper<AdminConfigDO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AdminConfigDO::getParamKey, key);
        wrapper.eq(AdminConfigDO::getAdminUserId, adminUserId);
        wrapper.last("LIMIT 1");
        return getOne(wrapper);
    }
}
