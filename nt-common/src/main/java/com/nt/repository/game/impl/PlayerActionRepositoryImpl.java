package com.nt.repository.game.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.nt.repository.game.PlayerActionRepository;
import com.nt.repository.game.PlayerRepository;
import com.nt.repository.game.domain.PlayerActionDO;
import com.nt.repository.game.domain.PlayerDO;
import com.nt.repository.game.mapper.PlayerActionMapper;
import com.nt.repository.game.mapper.PlayerMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
@Slf4j
public class PlayerActionRepositoryImpl extends ServiceImpl<PlayerActionMapper, PlayerActionDO> implements PlayerActionRepository {
    @Override
    public List<PlayerActionDO> listByGameId(Long gameId) {
        LambdaQueryWrapper<PlayerActionDO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PlayerActionDO::getGameId, gameId);
        return list(wrapper);
    }

    @Override
    public List<PlayerActionDO> listByStatusListAndRoomType(List<Integer> statusList, Integer roomType) {
        LambdaQueryWrapper<PlayerActionDO> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(PlayerActionDO::getStatus, statusList);
        wrapper.eq(PlayerActionDO::getRoomType, roomType);
        return list(wrapper);
    }
}
