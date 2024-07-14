package com.nt.repository.telegram.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.nt.repository.telegram.AppTelegramBotRepository;
import com.nt.repository.telegram.domain.AppTelegramBotDO;
import com.nt.repository.telegram.mapper.AppTelegramBotMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Repository
@Slf4j
public class AppTelegramBotRepositoryImpl extends ServiceImpl<AppTelegramBotMapper, AppTelegramBotDO> implements AppTelegramBotRepository {

    @Override
    public AppTelegramBotDO getByUserId(Long userId) {
        LambdaQueryWrapper<AppTelegramBotDO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AppTelegramBotDO::getUserId, userId);
        wrapper.last("LIMIT 1");
        return getOne(wrapper);
    }

    @Override
    public List<AppTelegramBotDO> listByStatus(Integer status) {
        LambdaQueryWrapper<AppTelegramBotDO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AppTelegramBotDO::getStatus, status);
        return list(wrapper);
    }

    @Override
    public AppTelegramBotDO getByCallbackKey(String callbackKey) {
        LambdaQueryWrapper<AppTelegramBotDO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AppTelegramBotDO::getCallbackKey, callbackKey);
        wrapper.last("LIMIT 1");
        return getOne(wrapper);
    }

    @Override
    public AppTelegramBotDO getByUsername(String username) {
        LambdaQueryWrapper<AppTelegramBotDO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AppTelegramBotDO::getUsername, username);
        wrapper.last("LIMIT 1");
        return getOne(wrapper);
    }

    @Override
    public Map<Long, AppTelegramBotDO> mapByAdminUserIds(List<Long> adminUserIds) {

        LambdaQueryWrapper<AppTelegramBotDO> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(AppTelegramBotDO::getAdminUserId, adminUserIds);
        List<AppTelegramBotDO> appTelegramBotDOS =list(wrapper);

        return appTelegramBotDOS.stream().collect(Collectors.toMap(AppTelegramBotDO::getAdminUserId, Function.identity()));
    }

    @Override
    public  boolean updateByUserId(Long userId,String token,String name,String username){
        LambdaUpdateWrapper<AppTelegramBotDO> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(AppTelegramBotDO::getId, userId)
                .set(AppTelegramBotDO::getToken,token )
                .set(AppTelegramBotDO::getName, name)
                .set(AppTelegramBotDO::getUsername, username);
        return update(wrapper);
    }

    @Override
    public AppTelegramBotDO getByTelegramUserId(Long adminUserId) {
        LambdaQueryWrapper<AppTelegramBotDO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AppTelegramBotDO::getAdminUserId, adminUserId);
        return getOne(wrapper);
    }
}
