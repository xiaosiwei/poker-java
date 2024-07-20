package com.nt.repository.telegram.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.nt.repository.telegram.AppTelegramConfigRepository;
import com.nt.repository.telegram.domain.AppTelegramConfigDO;
import com.nt.repository.telegram.mapper.AppTelegramConfigMapper;
import com.nt.repository.user.domain.AppUserDO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Objects;

@Repository
@Slf4j
public class AppTelegramConfigRepositoryImpl extends ServiceImpl<AppTelegramConfigMapper, AppTelegramConfigDO> implements AppTelegramConfigRepository {


    @Override
    public AppTelegramConfigDO getByTelegramUserId(Long telegramUserId) {
        LambdaQueryWrapper<AppTelegramConfigDO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AppTelegramConfigDO::getTelegramUserId, telegramUserId);
        wrapper.orderByDesc(AppTelegramConfigDO::getId);
        wrapper.last("LIMIT 1");
        return getOne(wrapper);
    }

    @Override
    public void updateByTelegramUserId(AppTelegramConfigDO updateDO) {
        if (Objects.isNull(updateDO.getTelegramUserId())) {
            return;
        }

        LambdaQueryWrapper<AppTelegramConfigDO> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(AppTelegramConfigDO::getTelegramUserId, updateDO.getTelegramUserId());
        update(updateDO, queryWrapper);
    }

    @Override
    public IPage<AppTelegramConfigDO> pageByAdminUserId(Long adminUserId, Integer page, Integer pageSize) {
        LambdaQueryWrapper<AppTelegramConfigDO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AppTelegramConfigDO::getAdminUserId, adminUserId);
        IPage<AppTelegramConfigDO> paramPage = new Page<>(page, pageSize);
        return this.page(paramPage, wrapper);
    }
}
