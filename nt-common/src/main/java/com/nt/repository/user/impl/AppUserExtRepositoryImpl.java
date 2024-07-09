package com.nt.repository.user.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.nt.repository.user.AppUserExtRepository;
import com.nt.repository.user.domain.AppUserExtDO;
import com.nt.repository.user.mapper.AppUserExtMapper;
import kotlin.jvm.internal.Lambda;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
@Slf4j
public class AppUserExtRepositoryImpl extends ServiceImpl<AppUserExtMapper, AppUserExtDO> implements AppUserExtRepository {

    @Override
    public List<AppUserExtDO> listByPlayerIds(List<Long> playerIds) {
        LambdaQueryWrapper<AppUserExtDO> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(AppUserExtDO::getPlayerId, playerIds);
        return list(wrapper);
    }

    @Override
    public AppUserExtDO getByPlayerId(Long playerId) {
        LambdaQueryWrapper<AppUserExtDO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AppUserExtDO::getPlayerId, playerId);
        return getOne(wrapper);
    }
}
