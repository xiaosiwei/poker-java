package com.nt.repository.user.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.nt.model.query.AppUserQueryParam;
import com.nt.repository.user.AppUserRepository;
import com.nt.repository.user.domain.AppUserDO;
import com.nt.repository.user.mapper.AppUserMapper;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Repository
@Slf4j
public class AppUserRepositoryImpl extends ServiceImpl<AppUserMapper, AppUserDO> implements AppUserRepository {

    @Override
    public AppUserDO getByReferCode(String referCode) {
        LambdaQueryWrapper<AppUserDO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AppUserDO::getReferCode, referCode);
        return getOne(wrapper);
    }

    @Override
    public Long countByReferUserIds(List<Long> userIds) {
        LambdaQueryWrapper<AppUserDO> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(AppUserDO::getReferUserId, userIds);
        return count(wrapper);
    }

    @Override
    public Long countByAdminUserId(Long adminUserId) {
        LambdaQueryWrapper<AppUserDO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AppUserDO::getAdminUserId, adminUserId);
        return count(wrapper);
    }

    @Override
    public Long countByAdminUserIdAndCreateTime(Long adminUserId, LocalDateTime start, LocalDateTime end) {
        LambdaQueryWrapper<AppUserDO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AppUserDO::getAdminUserId, adminUserId);
        if (Objects.nonNull(start)) {
            wrapper.ge(AppUserDO::getCreateTime, start);
        }

        if (Objects.nonNull(end)) {
            wrapper.le(AppUserDO::getCreateTime, end);
        }

        return count(wrapper);
    }

    @Override
    public AppUserDO getByTelegramId(Long telegramUserId) {
        LambdaQueryWrapper<AppUserDO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AppUserDO::getTelegramUserId, telegramUserId);
        return getOne(wrapper);
    }

    @Override
    public IPage<AppUserDO> pageByParam(AppUserQueryParam param, Integer page, Integer pageSize) {
        LambdaQueryWrapper<AppUserDO> wrapper = buildQueryByParam(param);
        IPage<AppUserDO> paramPage = new Page<>(page, pageSize);
        return this.page(paramPage, wrapper);
    }

    @Override
    public Map<Long, AppUserDO> mapByIds(List<Long> userIds) {
        List<AppUserDO> appUserDOS = listByIds(userIds);
        return appUserDOS.stream().collect(Collectors.toMap(AppUserDO::getId, o -> o));
    }

    @Override
    public AppUserDO getOneByParam(AppUserQueryParam userQueryParam) {
        LambdaQueryWrapper<AppUserDO> wrapper = buildQueryByParam(userQueryParam);
        return getOne(wrapper);
    }

    @Override
    public List<AppUserDO> listByParam(AppUserQueryParam userQueryParam) {
        LambdaQueryWrapper<AppUserDO> wrapper = buildQueryByParam(userQueryParam);
        return list(wrapper);
    }

    private LambdaQueryWrapper<AppUserDO> buildQueryByParam(AppUserQueryParam param) {
        LambdaQueryWrapper<AppUserDO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Objects.nonNull(param.getAdminUserId()), AppUserDO::getAdminUserId, param.getAdminUserId());
        wrapper.eq(Objects.nonNull(param.getTelegramUserId()), AppUserDO::getTelegramUserId, param.getTelegramUserId());
        wrapper.like(StringUtils.isNotBlank(param.getName()), AppUserDO::getName, param.getName());
        wrapper.like(StringUtils.isNotBlank(param.getLikeReferCode()), AppUserDO::getReferCode, param.getLikeReferCode());
        wrapper.eq(Objects.nonNull(param.getReferUserId()), AppUserDO::getReferUserId, param.getReferUserId());
        wrapper.eq(Objects.nonNull(param.getStatus()), AppUserDO::getStatus, param.getStatus());
        wrapper.ge(Objects.nonNull(param.getStartCreateTime()), AppUserDO::getCreateTime, param.getStartCreateTime());
        wrapper.le(Objects.nonNull(param.getEndCreateTime()), AppUserDO::getCreateTime, param.getCreateTime());
        wrapper.ge(Objects.nonNull(param.getStartLastLoginTime()), AppUserDO::getLastLoginTime, param.getStartLastLoginTime());
        wrapper.le(Objects.nonNull(param.getEndLastLoginTime()), AppUserDO::getLastLoginTime, param.getStartLastLoginTime());
        return wrapper;
    }
}
