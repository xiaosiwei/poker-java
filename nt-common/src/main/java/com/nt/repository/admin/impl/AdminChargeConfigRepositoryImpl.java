package com.nt.repository.admin.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.nt.repository.admin.AdminChargeConfigRepository;
import com.nt.repository.admin.domain.AdminChargeConfigDO;
import com.nt.repository.admin.mapper.AdminChargeConfigMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;

@Repository
@Slf4j
public class AdminChargeConfigRepositoryImpl extends ServiceImpl<AdminChargeConfigMapper, AdminChargeConfigDO> implements AdminChargeConfigRepository {

    @Override
    public AdminChargeConfigDO getOneByAdminUserId(Long adminUserId) {
        LambdaQueryWrapper<AdminChargeConfigDO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AdminChargeConfigDO::getAdminUserId, adminUserId);
        return getOne(wrapper);
    }
}
