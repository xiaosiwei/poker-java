package com.nt.repository.game.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.nt.common.enums.game.PlayerMarkStatus;
import com.nt.common.enums.game.PlayerStatus;
import com.nt.repository.game.PlayerRepository;
import com.nt.repository.game.domain.PlayerDO;
import com.nt.repository.game.mapper.PlayerMapper;
import com.nt.repository.user.domain.AppUserDO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Repository
@Slf4j
public class PlayerRepositoryImpl extends ServiceImpl<PlayerMapper, PlayerDO> implements PlayerRepository {

    @Override
    public PlayerDO getByUserId(Long userId) {
        LambdaQueryWrapper<PlayerDO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PlayerDO::getUserId, userId);
        return getOne(wrapper);
    }

    @Override
    public PlayerDO getOrCreate(AppUserDO userDO) {
        PlayerDO playerDO = this.getByUserId(userDO.getId());
        if (null == playerDO) {
            playerDO = new PlayerDO();
            playerDO.setAdminUserId(userDO.getAdminUserId());
            playerDO.setChipAmount(BigDecimal.ZERO);
            playerDO.setTotalChipAmount(BigDecimal.ZERO);
            playerDO.setUserId(userDO.getId());
            playerDO.setAvatar(userDO.getAvatar());
            playerDO.setName(userDO.getName());
            playerDO.setSex(userDO.getSex());
            playerDO.setTableId(-1L);
            playerDO.setRoomType(-1);
            playerDO.setSeatNo(-1);
            playerDO.setStatus(PlayerStatus.LEAVE.getCode());
            this.save(playerDO);
        }
        return playerDO;
    }

    @Override
    public List<PlayerDO> listOnTableByTableId(Long tableId) {
        LambdaQueryWrapper<PlayerDO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PlayerDO::getTableId, tableId);
        wrapper.in(PlayerDO::getStatus, PlayerStatus.statusCodeOnTable());
        return list(wrapper);
    }

    @Override
    public List<PlayerDO> listAllByTableId(Long tableId) {
        LambdaQueryWrapper<PlayerDO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PlayerDO::getTableId, tableId);
        wrapper.in(PlayerDO::getStatus, PlayerStatus.statusCodeOnline());
        return list(wrapper);
    }

    @Override
    public List<PlayerDO> listByTableIdAndStatus(Long tableId, Integer status) {
        LambdaQueryWrapper<PlayerDO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PlayerDO::getTableId, tableId);
        wrapper.eq(PlayerDO::getStatus, PlayerStatus.ONLINE.getCode());
        return list(wrapper);
    }

    @Override
    public List<PlayerDO> listByTableIdAndStatusList(Long tableId, List<Integer> statusList) {
        LambdaQueryWrapper<PlayerDO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PlayerDO::getTableId, tableId);
        wrapper.in(PlayerDO::getStatus, statusList);
        return list(wrapper);
    }

    @Override
    public long countByStatus(Long tableId, Integer status) {
        LambdaQueryWrapper<PlayerDO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PlayerDO::getTableId, tableId);
        wrapper.eq(PlayerDO::getStatus, status);
        return count(wrapper);
    }

    @Override
    public void updateStatus(List<Long> ids, Integer status) {
        LambdaUpdateWrapper<PlayerDO> wrapper = new LambdaUpdateWrapper<>();
        wrapper.set(PlayerDO::getStatus, status);
        wrapper.set(PlayerDO::getUpdateTime, LocalDateTime.now());
        wrapper.in(PlayerDO::getId, ids);
        update(wrapper);
    }

    @Override
    public Map<Long, List<PlayerDO>> mapByTableIdsAndStatus(List<Long> tableIds, List<Integer> status) {
        LambdaQueryWrapper<PlayerDO> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.in(PlayerDO::getTableId, tableIds)
                .in(PlayerDO::getStatus, status);
        List<PlayerDO> players = list(queryWrapper);

        return players.stream().collect(Collectors.groupingBy(PlayerDO::getTableId));
    }

    @Override
    public List<PlayerDO> listByStatus(Integer status) {
        LambdaQueryWrapper<PlayerDO> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(PlayerDO::getStatus, status);
        return list(queryWrapper);
    }

}
