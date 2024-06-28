package com.nt.repository.game.impl;

import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.nt.common.enums.WalletTypeEnum;
import com.nt.repository.game.GameRepository;
import com.nt.repository.game.RoomRepository;
import com.nt.repository.game.domain.GameDO;
import com.nt.repository.game.domain.RoomDO;
import com.nt.repository.game.mapper.GameMapper;
import com.nt.repository.game.mapper.RoomMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Objects;

@Repository
@Slf4j
public class GameRepositoryImpl extends ServiceImpl<GameMapper, GameDO> implements GameRepository {

    @Override
    public boolean updateStatus(Long id, Integer oldStatus, Integer newStatus) {
        LambdaUpdateWrapper<GameDO> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(GameDO::getId, id)
                .eq(GameDO::getStatus, oldStatus)
                .set(GameDO::getUpdateTime, LocalDateTime.now())
                .set(GameDO::getStatus, newStatus);
        return update(wrapper);
    }

    @Override
    public Long countByTime(Long adminUserId, WalletTypeEnum walletType, LocalDateTime start, LocalDateTime end) {
        LambdaUpdateWrapper<GameDO> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(Objects.nonNull(adminUserId), GameDO::getAdminUserId, adminUserId);
        wrapper.eq(Objects.nonNull(walletType), GameDO::getWalletType, walletType.getCode());
        wrapper.ge(Objects.nonNull(start), GameDO::getCreateTime, start);
        wrapper.le(Objects.nonNull(end), GameDO::getCreateTime, end);

        return count(wrapper);
    }
}
