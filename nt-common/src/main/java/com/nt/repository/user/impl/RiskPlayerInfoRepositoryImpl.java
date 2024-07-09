package com.nt.repository.user.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.nt.repository.user.RiskPlayerInfoRepository;
import com.nt.repository.user.domain.RiskPlayerInfoDO;
import com.nt.repository.user.mapper.AppUserExtMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
@Slf4j
public class RiskPlayerInfoRepositoryImpl extends ServiceImpl<AppUserExtMapper, RiskPlayerInfoDO> implements RiskPlayerInfoRepository {

    @Override
    public List<RiskPlayerInfoDO> listByPlayerIds(List<Long> playerIds) {
        LambdaQueryWrapper<RiskPlayerInfoDO> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(RiskPlayerInfoDO::getPlayerId, playerIds);
        return list(wrapper);
    }

    @Override
    public RiskPlayerInfoDO getByPlayerId(Long playerId) {
        LambdaQueryWrapper<RiskPlayerInfoDO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(RiskPlayerInfoDO::getPlayerId, playerId);
        return getOne(wrapper);
    }
}
