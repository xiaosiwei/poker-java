package com.nt.repository.user.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.nt.common.enums.DividendLogStatus;
import com.nt.repository.user.AppUserDividendLogRepository;
import com.nt.repository.user.domain.AppUserDividendLogDO;
import com.nt.repository.user.mapper.AppUserDividendLogMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
@Slf4j
public class AppUserDividendLogRepositoryImpl extends ServiceImpl<AppUserDividendLogMapper, AppUserDividendLogDO> implements AppUserDividendLogRepository {

    @Override
    public List<AppUserDividendLogDO> listByStatus(DividendLogStatus status, int limit) {
        LambdaQueryWrapper<AppUserDividendLogDO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AppUserDividendLogDO::getStatus, status.getCode());
        wrapper.last("LIMIT " + limit);
        return list(wrapper);
    }

    @Override
    public List<AppUserDividendLogDO> listByBizId(String bizId) {
        LambdaQueryWrapper<AppUserDividendLogDO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AppUserDividendLogDO::getBizId, bizId);
        return list(wrapper);
    }
}
