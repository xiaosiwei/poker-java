package com.nt.service;

import com.nt.common.enums.telegram.TelegramBotStatusEnum;
import com.nt.repository.telegram.domain.AppTelegramBotDO;

import java.util.List;

public interface AppTelegramBotService {

    List<AppTelegramBotDO> listAllByStatus(TelegramBotStatusEnum statusEnum);

    AppTelegramBotDO addBot(Long adminUserId, Long userId, String name, String username, String token);

    AppTelegramBotDO getByUserId(Long userId);

    AppTelegramBotDO getByUsername(String username);

    AppTelegramBotDO updateById(Long id, Long userId, String name, String username, String token);

    void chanStatusByUserId(Long userId, TelegramBotStatusEnum statusEnum);

    void changeStatusById(Long id, TelegramBotStatusEnum statusEnum);

    AppTelegramBotDO getByCallbackKey(String callbackKey);

    AppTelegramBotDO getByAdminUserId(Long adminUserId);
}
