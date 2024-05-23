package com.nt.repository.telegram;

import com.baomidou.mybatisplus.extension.service.IService;
import com.nt.repository.telegram.domain.AppTelegramConfigDO;

import java.util.List;

public interface AppTelegramConfigRepository extends IService<AppTelegramConfigDO> {

    AppTelegramConfigDO getByTelegramUserId(Long telegramUserId);

    void updateByTelegramUserId(AppTelegramConfigDO updateDO);

    void updateDefaultUserId(Long id, Long defaultUserId);

    Long countByReferUserIds(List<Long> userIds);
}
