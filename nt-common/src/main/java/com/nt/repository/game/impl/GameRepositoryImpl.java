package com.nt.repository.game.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.nt.common.enums.WalletTypeEnum;
import com.nt.model.query.GameQueryParam;
import com.nt.repository.game.GameRepository;
import com.nt.repository.game.domain.GameDO;
import com.nt.repository.game.mapper.GameMapper;
import com.nt.repository.wallet.domain.ChainChainOrderDO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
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

    @Override
    public IPage<GameDO> pageByParam(GameQueryParam param, Integer page, Integer pageSize) {
        LambdaQueryWrapper<GameDO> wrapper = buildWrapperByParam(param);
        wrapper.orderByDesc(GameDO::getCreateTime);
        IPage<GameDO> pageParam = new Page<>(page, pageSize);
        return page(pageParam, wrapper);
    }

    @Override
    public GameDO getLastByTableId(Long tableId) {
        LambdaQueryWrapper<GameDO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(GameDO::getTableId, tableId);
        wrapper.orderByDesc(GameDO::getId);
        wrapper.last("LIMIT 1");
        return getOne(wrapper);
    }

    @Override
    public List<GameDO> listByStatus(Integer status) {
        LambdaQueryWrapper<GameDO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(GameDO::getStatus, status);
        return list(wrapper);
    }

    private LambdaQueryWrapper<GameDO> buildWrapperByParam(GameQueryParam param) {
        LambdaQueryWrapper<GameDO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Objects.nonNull(param.getId()), GameDO::getId, param.getId());
        wrapper.eq(Objects.nonNull(param.getStatus()), GameDO::getStatus, param.getStatus());
        wrapper.eq(Objects.nonNull(param.getTableId()), GameDO::getTableId, param.getTableId());
        wrapper.eq(Objects.nonNull(param.getWalletType()), GameDO::getWalletType, param.getWalletType());
        wrapper.ge(Objects.nonNull(param.getStartCreateTime()), GameDO::getCreateTime, param.getStartCreateTime());
        wrapper.le(Objects.nonNull(param.getEndCreateTime()), GameDO::getCreateTime, param.getEndCreateTime());
        wrapper.ge(Objects.nonNull(param.getStartUpdateTime()), GameDO::getUpdateTime, param.getStartUpdateTime());
        wrapper.le(Objects.nonNull(param.getEndUpdateTime()), GameDO::getUpdateTime, param.getEndUpdateTime());
        wrapper.in(CollectionUtils.isNotEmpty(param.getTableIds()), GameDO::getTableId, param.getTableIds());
        return wrapper;
    }
}
