package com.nt.repository.game.impl;

import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.nt.repository.game.HoldemPlayerStatRepository;
import com.nt.repository.game.domain.holdem.HoldemPlayerStatDO;
import com.nt.repository.game.mapper.HoldemPlayerStatMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
@Slf4j
public class HoldemPlayerStatRepositoryImpl extends ServiceImpl<HoldemPlayerStatMapper, HoldemPlayerStatDO> implements HoldemPlayerStatRepository {

    @Override
    public List<HoldemPlayerStatDO> listByUserId(Long userId, Integer walletType, LocalDateTime minCreateTime) {
        LambdaUpdateWrapper<HoldemPlayerStatDO> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(HoldemPlayerStatDO::getUserId, userId);
        wrapper.eq(HoldemPlayerStatDO::getStatus, 1); //只查询统计完成的数据
        if (null != walletType) {
            wrapper.eq(HoldemPlayerStatDO::getWalletType, walletType);
        }

        if (null != minCreateTime) {
            wrapper.ge(HoldemPlayerStatDO::getCreateTime, minCreateTime);
        }
        return list(wrapper);
    }
}
