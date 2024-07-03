package com.nt.repository.admin.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.nt.common.enums.UserTypeEnum;
import com.nt.model.query.AdminSubUserQueryParam;
import com.nt.repository.admin.AdminSubUserRepository;
import com.nt.repository.admin.AdminUserRepository;
import com.nt.repository.admin.domain.AdminSubUserDO;
import com.nt.repository.admin.domain.AdminUserDO;
import com.nt.repository.admin.mapper.AdminSubUserMapper;
import com.nt.repository.admin.mapper.AdminUserMapper;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Objects;

@Repository
@Slf4j
public class AdminSubUserRepositoryImpl extends ServiceImpl<AdminSubUserMapper, AdminSubUserDO> implements AdminSubUserRepository {

    @Override
    public AdminSubUserDO getByUserName(String userName) {
        LambdaQueryWrapper<AdminSubUserDO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AdminSubUserDO::getUserName, userName);
        return getOne(wrapper);
    }

    @Override
    public IPage<AdminSubUserDO> pageByParam(AdminSubUserQueryParam queryParam, Integer page, Integer pageSize){
        LambdaQueryWrapper<AdminSubUserDO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(StringUtils.isNotBlank(queryParam.getUserName()), AdminSubUserDO::getUserName, queryParam.getUserName());
        wrapper.like(StringUtils.isNotBlank(queryParam.getName()), AdminSubUserDO::getName, queryParam.getName());
        wrapper.eq(Objects.nonNull(queryParam.getStatus()), AdminSubUserDO::getStatus, queryParam.getStatus());
        wrapper.eq(Objects.nonNull(queryParam.getUserType()), AdminSubUserDO::getUserType, queryParam.getUserType());
        IPage<AdminSubUserDO> paramPage = new Page<>(page, pageSize);
        return this.page(paramPage, wrapper);
    }

    @Override
    public  boolean updateAdminSubUserPassword(AdminSubUserQueryParam queryParam){
        LambdaUpdateWrapper<AdminSubUserDO> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(AdminSubUserDO::getId, queryParam.getId())
                .eq(AdminSubUserDO::getUserType, queryParam.getUserType())
                .set(AdminSubUserDO::getSalt,queryParam.getSalt() )
                .set(AdminSubUserDO::getLoginPassword, queryParam.getLoginPassword())
                .set(AdminSubUserDO::getUpdateTime, LocalDateTime.now());
        return update(wrapper);

    }

    @Override
    public boolean updateStatus(Long id,Integer oldStatus,Integer newStatus){
        LambdaUpdateWrapper<AdminSubUserDO> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(AdminSubUserDO::getId, id)
                .eq(AdminSubUserDO::getStatus, oldStatus)
                .set(AdminSubUserDO::getUpdateTime, LocalDateTime.now())
                .set(AdminSubUserDO::getStatus, newStatus);
        return update(wrapper);
    }

    @Override
    public boolean updateOperator(AdminSubUserQueryParam queryParam){
        LambdaUpdateWrapper<AdminSubUserDO> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(AdminSubUserDO::getId, queryParam.getId())
                .eq(AdminSubUserDO::getUserType, queryParam.getUserType())
                .set(AdminSubUserDO::getName,queryParam.getName())
                .set(AdminSubUserDO::getUpdateTime, LocalDateTime.now());
        return update(wrapper);
    }
}
