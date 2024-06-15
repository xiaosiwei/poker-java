package com.nt.repository.admin.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.nt.repository.admin.AdminSubUserRepository;
import com.nt.repository.admin.AdminUserRepository;
import com.nt.repository.admin.domain.AdminSubUserDO;
import com.nt.repository.admin.domain.AdminUserDO;
import com.nt.repository.admin.mapper.AdminSubUserMapper;
import com.nt.repository.admin.mapper.AdminUserMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;

@Repository
@Slf4j
public class AdminSubUserRepositoryImpl extends ServiceImpl<AdminSubUserMapper, AdminSubUserDO> implements AdminSubUserRepository {

    @Override
    public AdminSubUserDO getByUserName(String userName) {
        LambdaQueryWrapper<AdminSubUserDO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AdminSubUserDO::getUserName, userName);
        return getOne(wrapper);
    }
}
