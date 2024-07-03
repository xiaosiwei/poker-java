package com.nt.repository.admin.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.nt.common.enums.UserTypeEnum;
import com.nt.model.query.AdminUserQueryParam;
import com.nt.repository.admin.AdminUserRepository;
import com.nt.repository.admin.domain.AdminSubUserDO;
import com.nt.repository.admin.domain.AdminUserDO;

import com.nt.repository.admin.mapper.AdminUserMapper;

import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

@Repository
@Slf4j
public class AdminUserRepositoryImpl extends ServiceImpl<AdminUserMapper, AdminUserDO> implements AdminUserRepository {

    @Override
    public AdminUserDO getByAppUserId(Long appUserId) {
        LambdaQueryWrapper<AdminUserDO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AdminUserDO::getAppUserId, appUserId);
        wrapper.last("LIMIT 1");
        return getOne(wrapper);
    }

    @Override
    public AdminUserDO getByUserName(String userName) {
        LambdaQueryWrapper<AdminUserDO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AdminUserDO::getUserName, userName);
        return getOne(wrapper);
    }

    @Override
    public List<AdminUserDO> listOnlineAgent() {
        LambdaQueryWrapper<AdminUserDO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AdminUserDO::getStatus, 1);
        return list(wrapper);
    }

    @Override
    public Map<Long, AdminUserDO> mapByIds(List<Long> adminUserIds) {
        List<AdminUserDO> adminUserDOS = listByIds(adminUserIds);
        return adminUserDOS.stream().collect(Collectors.toMap(AdminUserDO::getId, Function.identity()));
    }

    @Override
    public IPage<AdminUserDO> pageByParam(AdminUserQueryParam queryParam, Integer page, Integer pageSize){
        LambdaQueryWrapper<AdminUserDO> wrapper = new LambdaQueryWrapper<>();

        wrapper.eq(StringUtils.isNotBlank(queryParam.getUserName()), AdminUserDO::getUserName, queryParam.getUserName());
        wrapper.like(StringUtils.isNotBlank(queryParam.getName()), AdminUserDO::getUserName, queryParam.getName());
        wrapper.eq(Objects.nonNull(queryParam.getStatus()), AdminUserDO::getStatus, queryParam.getStatus());
        wrapper.eq(Objects.nonNull(queryParam.getUserType()), AdminUserDO::getUserType, queryParam.getUserType());

        IPage<AdminUserDO> paramPage = new Page<>(page, pageSize);
        return this.page(paramPage, wrapper);
    }

    @Override
    public  boolean updateStatus(Long id,Integer oldStatus,Integer newStatus){
        LambdaUpdateWrapper<AdminUserDO> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(AdminUserDO::getId, id)
                .eq(AdminUserDO::getStatus, oldStatus)
                .set(AdminUserDO::getUpdateTime, LocalDateTime.now())
                .set(AdminUserDO::getStatus, newStatus);
        return update(wrapper);
    }
    @Override
    public  boolean updateAdminUserPassword(AdminUserQueryParam param){
        LambdaUpdateWrapper<AdminUserDO> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(AdminUserDO::getId, param.getId())
                .eq(AdminUserDO::getUserType, param.getUserType())
                .set(AdminUserDO::getSalt,param.getSalt())
                .set(AdminUserDO::getLoginPassword, param.getLoginPassword())
                .set(AdminUserDO::getUpdateTime, LocalDateTime.now());
        return update(wrapper);

    }

    @Override
    public  boolean updateAgent(Long id, String name, Long telegramUserId, BigDecimal dividendRate){
        LambdaUpdateWrapper<AdminUserDO> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(AdminUserDO::getId, id)
                .set(AdminUserDO::getName,name )
                .set(AdminUserDO::getTelegramUserId, telegramUserId)
                .set(AdminUserDO::getDividendRate, dividendRate)
                .set(AdminUserDO::getUpdateTime, LocalDateTime.now());
        return update(wrapper);
    }


}
