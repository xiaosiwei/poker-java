package com.nt.repository.game.impl;

import com.alibaba.fastjson2.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.nt.common.enums.WalletTypeEnum;
import com.nt.model.bo.PlayerActionBO;
import com.nt.repository.admin.domain.AppNoticeDO;
import com.nt.repository.game.PlayerActionRepository;
import com.nt.repository.game.PlayerRepository;
import com.nt.repository.game.domain.PlayerActionDO;
import com.nt.repository.game.domain.PlayerDO;
import com.nt.repository.game.mapper.PlayerActionMapper;
import com.nt.repository.game.mapper.PlayerMapper;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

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

    @Override
    public <T> List<PlayerActionBO<T>> listBOByGameId(Long gameId, Class<T> clazz) {

        List<PlayerActionDO> doList = this.listByGameId(gameId);

        if (CollectionUtils.isEmpty(doList)) {
            return new ArrayList<>();
        }

        List<PlayerActionBO<T>> boList = new ArrayList<>();

        for (PlayerActionDO actionDO : doList) {
            PlayerActionBO<T> actionBO = new PlayerActionBO<>();
            //数据复制
            BeanUtils.copyProperties(actionDO, actionBO);
            actionBO.setActionBO(StringUtils.isBlank(actionDO.getBizValue()) ? null : JSON.parseObject(actionDO.getBizValue(), clazz));
            boList.add(actionBO);
        }
        return boList;
    }

    @Override
    public IPage<PlayerActionDO> pageByTime(Long adminUserId, Long userId, WalletTypeEnum walletType,
                                            LocalDateTime start, LocalDateTime end, Integer page, Integer pageSize) {
        LambdaQueryWrapper<PlayerActionDO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PlayerActionDO::getAdminUserId, adminUserId);
        if (Objects.nonNull(userId)) {
            wrapper.eq(PlayerActionDO::getUserId, userId);
        }
        if (Objects.nonNull(walletType)) {
            wrapper.eq(PlayerActionDO::getWalletType, walletType.getCode());
        }
        if (Objects.nonNull(start)) {
            wrapper.ge(PlayerActionDO::getCreateTime, start);
        }
        if(Objects.nonNull(end)) {
            wrapper.lt(PlayerActionDO::getCreateTime, end);
        }

        IPage<PlayerActionDO> paramPage = new Page<>(page, pageSize);
        return this.page(paramPage, wrapper);
    }
}
