package com.nt.service;

import com.nt.repository.telegram.domain.AppTelegramBotDO;
import com.nt.repository.telegram.domain.AppTelegramConfigDO;

import java.util.List;

public interface AppTelegramService {
    AppTelegramConfigDO initAndReturn(AppTelegramBotDO botDO, Long telegramUserId, String nick, String referCode);

    AppTelegramConfigDO getByTelegramUserId(Long telegramUserId);

    void switchLanguage(Long telegramUserId, Integer language);

    void update(AppTelegramConfigDO configDO);

    void updateDefaultUserId(Long id, Long defaultUserId);

    void updateReferUserId(Long id, Long referUserId);

    Long countByReferUserIds(List<Long> userIds);
}
