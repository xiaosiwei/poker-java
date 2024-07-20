package com.nt.repository.telegram;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.nt.repository.telegram.domain.AppTelegramConfigDO;

import java.util.List;

public interface AppTelegramConfigRepository extends IService<AppTelegramConfigDO> {

    AppTelegramConfigDO getByTelegramUserId(Long telegramUserId);

    void updateByTelegramUserId(AppTelegramConfigDO updateDO);

    IPage<AppTelegramConfigDO> pageByAdminUserId(Long adminUserId, Integer page, Integer pageSize);
}
