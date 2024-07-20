package com.nt.service;

import com.nt.repository.telegram.domain.AppTelegramBotDO;
import com.nt.repository.telegram.domain.AppTelegramConfigDO;

import java.util.List;

public interface AppTelegramService {
    AppTelegramConfigDO initAndReturn(AppTelegramBotDO botDO, Long telegramUserId, String telegramChatId,
                                      String nick, String referCode);

    AppTelegramConfigDO getByTelegramUserId(Long telegramUserId);

    void switchLanguage(Long telegramUserId, Integer language);

    void update(AppTelegramConfigDO configDO);
}
