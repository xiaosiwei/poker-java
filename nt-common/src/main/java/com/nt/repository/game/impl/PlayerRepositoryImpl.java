package com.nt.repository.game.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.google.common.collect.Lists;
import com.nt.common.enums.game.PlayerMarkStatus;
import com.nt.common.enums.game.PlayerStatus;
import com.nt.repository.game.PlayerRepository;
import com.nt.repository.game.RoomRepository;
import com.nt.repository.game.domain.PlayerDO;
import com.nt.repository.game.domain.RoomDO;
import com.nt.repository.game.mapper.PlayerMapper;
import com.nt.repository.game.mapper.RoomMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

@Repository
@Slf4j
public class PlayerRepositoryImpl extends ServiceImpl<PlayerMapper, PlayerDO> implements PlayerRepository {

    @Override
    public List<PlayerDO> listByTableId(Long tableId) {
        LambdaQueryWrapper<PlayerDO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PlayerDO::getTableId, tableId);
        return list(wrapper);
    }

    @Override
    public PlayerDO getByUserIdAndTableId(Long userId, Long tableId) {
        LambdaQueryWrapper<PlayerDO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PlayerDO::getUserId, userId);
        wrapper.eq(PlayerDO::getTableId, tableId);
        return getOne(wrapper);
    }

    @Override
    public int countByStatus(Long tableId, Integer status) {
        LambdaQueryWrapper<PlayerDO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PlayerDO::getTableId, tableId);
        wrapper.eq(PlayerDO::getStatus, status);
        return (int) count(wrapper);
    }

    @Override
    public List<PlayerDO> listOnlineByTableId(Long tableId) {
        LambdaQueryWrapper<PlayerDO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PlayerDO::getTableId, tableId);
        wrapper.in(PlayerDO::getStatus, PlayerStatus.statusCodeOnline());
        return list(wrapper);
    }

    @Override
    public List<PlayerDO> listOnlineByGameId(Long gameId) {
        LambdaQueryWrapper<PlayerDO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PlayerDO::getGameId, gameId);
        wrapper.in(PlayerDO::getStatus, PlayerStatus.statusCodeOnline());
        return list(wrapper);
    }

    @Override
    public List<PlayerDO> listMarkLeaveByGameId(Long gameId) {
        LambdaQueryWrapper<PlayerDO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PlayerDO::getGameId, gameId);
        wrapper.eq(PlayerDO::getMarkStatus, PlayerMarkStatus.LEAVE.getCode());
        return list(wrapper);
    }

    @Override
    public List<PlayerDO> listOnTableByTableId(Long tableId) {
        LambdaQueryWrapper<PlayerDO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PlayerDO::getTableId, tableId);
        wrapper.in(PlayerDO::getStatus, PlayerStatus.statusCodeOnTable());
        return list(wrapper);
    }

    @Override
    public List<PlayerDO> listByTableIdAndStatus(Long tableId, Integer status) {
        LambdaQueryWrapper<PlayerDO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PlayerDO::getTableId, tableId);
        wrapper.eq(PlayerDO::getStatus, status);
        return list(wrapper);
    }

    @Override
    public PlayerDO getOneByUserIdAndGameId(Long userId, Long gameId) {
        LambdaQueryWrapper<PlayerDO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PlayerDO::getGameId, gameId);
        wrapper.eq(PlayerDO::getUserId, userId);
        return getOne(wrapper);
    }

    @Override
    public PlayerDO getOneByUserIdAndTableId(Long userId, Long tableId) {
        LambdaQueryWrapper<PlayerDO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PlayerDO::getTableId, tableId);
        wrapper.eq(PlayerDO::getUserId, userId);
        return getOne(wrapper);
    }

    @Override
    public List<PlayerDO> listByGameId(Long gameId) {
        LambdaQueryWrapper<PlayerDO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PlayerDO::getGameId, gameId);
        return list(wrapper);
    }

    @Override
    public boolean addChipAmount(Long playerId, BigDecimal amount) {
        return baseMapper.addChipAmount(playerId, amount) > 0;
    }

    @Override
    public boolean subChipAmount(Long playerId, BigDecimal amount) {
        return baseMapper.subChipAmount(playerId, amount) > 0;
    }
}
