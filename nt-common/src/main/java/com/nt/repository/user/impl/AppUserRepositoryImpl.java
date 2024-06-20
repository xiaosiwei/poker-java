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
    public List<Long> listIdByType(Integer userType, int offset, int limit) {
        return baseMapper.listIdByType(userType, offset, limit);
    }

    @Override
    public Long countByReferUserIds(List<Long> userIds) {
        LambdaQueryWrapper<AppUserDO> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(AppUserDO::getReferUserId, userIds);
        return count(wrapper);
    }

    @Override
    public List<String> existAddr(List<String> addrList) {
        return baseMapper.existAddr(addrList);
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

    private LambdaQueryWrapper<AppUserDO> buildQueryByParam(AppUserQueryParam param) {
        LambdaQueryWrapper<AppUserDO> wrapper = new LambdaQueryWrapper<>();
        if (Objects.nonNull(param.getAdminUserId())) {
            wrapper.eq(AppUserDO::getAdminUserId, param.getAdminUserId());
        }
        if (Objects.nonNull(param.getTelegramUserId())) {
            wrapper.eq(AppUserDO::getTelegramUserId, param.getTelegramUserId());
        }
        if (StringUtils.isNotBlank(param.getName())) {
            wrapper.like(AppUserDO::getName, param.getName());
        }
        if (StringUtils.isNotBlank(param.getLikeReferCode())) {
            wrapper.like(AppUserDO::getReferCode, param.getLikeReferCode());
        }
        if (Objects.nonNull(param.getReferUserId())) {
            wrapper.eq(AppUserDO::getReferUserId, param.getReferUserId());
        }
        if (Objects.nonNull(param.getStatus())) {
            wrapper.eq(AppUserDO::getStatus, param.getStatus());
        }
        if (Objects.nonNull(param.getStartCreateTime())) {
            wrapper.ge(AppUserDO::getCreateTime, param.getStartCreateTime());
        }
        if (Objects.nonNull(param.getEndCreateTime())) {
            wrapper.le(AppUserDO::getCreateTime, param.getCreateTime());
        }
        if (Objects.nonNull(param.getStartLastLoginTime())) {
            wrapper.ge(AppUserDO::getLastLoginTime, param.getStartLastLoginTime());
        }
        if (Objects.nonNull(param.getEndLastLoginTime())) {
            wrapper.le(AppUserDO::getLastLoginTime, param.getStartLastLoginTime());
        }

        return wrapper;
    }
}
