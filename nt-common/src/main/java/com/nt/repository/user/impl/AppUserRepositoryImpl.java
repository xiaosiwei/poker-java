package com.nt.repository.user.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.nt.repository.user.AppUserRepository;
import com.nt.repository.user.domain.AppUserDO;
import com.nt.repository.user.mapper.AppUserMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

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
}
