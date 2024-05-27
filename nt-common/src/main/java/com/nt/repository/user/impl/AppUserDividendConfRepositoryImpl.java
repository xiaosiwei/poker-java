package com.nt.repository.user.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.nt.repository.user.AppUserDividendConfRepository;
import com.nt.repository.user.domain.AppUserDividendConfDO;
import com.nt.repository.user.mapper.AppUserDividendConfMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
@Slf4j
public class AppUserDividendConfRepositoryImpl extends ServiceImpl<AppUserDividendConfMapper, AppUserDividendConfDO> implements AppUserDividendConfRepository {



    @Override
    public AppUserDividendConfDO getByUserId(Long userId) {
        LambdaQueryWrapper<AppUserDividendConfDO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AppUserDividendConfDO::getUserId, userId);
        return getOne(wrapper);
    }

    @Override
    public List<AppUserDividendConfDO> getByUserIds(List<Long> userIds) {
        LambdaQueryWrapper<AppUserDividendConfDO> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(AppUserDividendConfDO::getUserId, userIds);
        return list(wrapper);
    }
}
