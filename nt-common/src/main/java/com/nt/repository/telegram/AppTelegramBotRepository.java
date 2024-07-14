package com.nt.repository.telegram;

import com.baomidou.mybatisplus.extension.service.IService;
import com.nt.repository.admin.domain.AdminUserDO;
import com.nt.repository.telegram.domain.AppTelegramBotDO;

import java.util.List;
import java.util.Map;

public interface AppTelegramBotRepository extends IService<AppTelegramBotDO> {
    AppTelegramBotDO getByUserId(Long userId);

    List<AppTelegramBotDO> listByStatus(Integer status);

    AppTelegramBotDO getByCallbackKey(String callbackKey);

    AppTelegramBotDO getByUsername(String username);

    Map<Long, AppTelegramBotDO> mapByAdminUserIds(List<Long> adminUserIds);

    boolean updateByUserId(Long userId,String token,String name,String username);

    AppTelegramBotDO getByTelegramUserId(Long adminUserId);
}
