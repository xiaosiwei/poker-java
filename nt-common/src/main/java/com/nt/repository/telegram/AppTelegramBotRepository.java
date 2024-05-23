package com.nt.repository.telegram;

import com.baomidou.mybatisplus.extension.service.IService;
import com.nt.repository.telegram.domain.AppTelegramBotDO;

import java.util.List;

public interface AppTelegramBotRepository extends IService<AppTelegramBotDO> {
    AppTelegramBotDO getByUserId(Long userId);

    List<AppTelegramBotDO> listByStatus(Integer status);

    AppTelegramBotDO getByCallbackKey(String callbackKey);

    AppTelegramBotDO getByUsername(String username);
}
