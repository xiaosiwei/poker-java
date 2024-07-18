package com.nt.repository.game.impl;

import com.alibaba.fastjson2.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.nt.common.enums.WalletTypeEnum;
import com.nt.common.enums.game.TableAction;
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
    public IPage<PlayerActionDO> pageByTimeAndTableAction(Long adminUserId, Long userId, WalletTypeEnum walletType,
                                                          LocalDateTime start, LocalDateTime end, TableAction tableAction, Integer page, Integer pageSize) {
        LambdaQueryWrapper<PlayerActionDO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Objects.nonNull(adminUserId), PlayerActionDO::getAdminUserId, adminUserId);
        wrapper.eq(Objects.nonNull(tableAction), PlayerActionDO::getTableAction, tableAction.getCode());
        wrapper.eq(Objects.nonNull(userId), PlayerActionDO::getUserId, userId);
        wrapper.eq(Objects.nonNull(walletType), PlayerActionDO::getWalletType, walletType.getCode());
        wrapper.ge(Objects.nonNull(start), PlayerActionDO::getCreateTime, start);
        wrapper.lt(Objects.nonNull(end), PlayerActionDO::getCreateTime, end);

        IPage<PlayerActionDO> paramPage = new Page<>(page, pageSize);
        return this.page(paramPage, wrapper);
    }
}
