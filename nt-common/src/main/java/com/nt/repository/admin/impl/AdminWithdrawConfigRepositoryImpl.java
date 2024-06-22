package com.nt.repository.admin.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.nt.repository.admin.AdminUserRepository;
import com.nt.repository.admin.AdminWithdrawConfigRepository;
import com.nt.repository.admin.domain.AdminUserDO;
import com.nt.repository.admin.domain.AdminWithdrawConfigDO;
import com.nt.repository.admin.mapper.AdminUserMapper;
import com.nt.repository.admin.mapper.AdminWithdrawConfigMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Repository
@Slf4j
public class AdminWithdrawConfigRepositoryImpl extends ServiceImpl<AdminWithdrawConfigMapper, AdminWithdrawConfigDO> implements AdminWithdrawConfigRepository {

    @Override
    public AdminWithdrawConfigDO getOneByAdminUserId(Long adminUserId) {
        LambdaQueryWrapper<AdminWithdrawConfigDO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AdminWithdrawConfigDO::getAdminUserId, adminUserId);
        return getOne(wrapper);
    }
}
