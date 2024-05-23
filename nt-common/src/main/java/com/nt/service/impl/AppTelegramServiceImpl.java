package com.nt.service.impl;

import com.nt.common.enums.TelegramLanguageTypeEnum;
import com.nt.repository.telegram.AppTelegramConfigRepository;
import com.nt.repository.telegram.domain.AppTelegramBotDO;
import com.nt.repository.telegram.domain.AppTelegramConfigDO;
import com.nt.repository.user.domain.AppUserDO;
import com.nt.service.AppTelegramService;
import com.nt.service.AppUserService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.List;
import java.util.Objects;

@Service
public class AppTelegramServiceImpl implements AppTelegramService {
    @Resource
    private AppTelegramConfigRepository telegramConfigRepository;

    @Resource
    private AppUserService appUserService;


    @Override
    @Transactional(rollbackFor = Throwable.class)
    public AppTelegramConfigDO initAndReturn(AppTelegramBotDO botDO, Long telegramUserId, String nick, String referCode) {
        AppTelegramConfigDO result = telegramConfigRepository.getByTelegramUserId(telegramUserId);
        if (Objects.isNull(result)) {
            Long referUserId = botDO.getUserId();
            if (StringUtils.isNotBlank(referCode)) {
                AppUserDO referUser = appUserService.getByReferCode(referCode);
                if (null != referUser) {
                    referUserId = referUser.getId();
                }
            }
            //创建用户
            AppUserDO userDO = appUserService.createUser(referUserId, telegramUserId, nick);
            //创建配置
            AppTelegramConfigDO saveConfigDO = new AppTelegramConfigDO();
            saveConfigDO.setTelegramUserId(telegramUserId);
            saveConfigDO.setLanguage(TelegramLanguageTypeEnum.CHINESE.getCode());
            saveConfigDO.setUserId(userDO.getId());
            telegramConfigRepository.save(saveConfigDO);
            result = saveConfigDO;
        }
        return result;
    }

    @Override
    @Transactional(rollbackFor = Throwable.class)
    public AppTelegramConfigDO getByTelegramUserId(Long telegramUserId) {
        return telegramConfigRepository.getByTelegramUserId(telegramUserId);
    }

    @Override
    public void switchLanguage(Long telegramUserId, Integer language) {
        AppTelegramConfigDO updateDO = new AppTelegramConfigDO();
        updateDO.setTelegramUserId(telegramUserId);
        updateDO.setLanguage(language);
        telegramConfigRepository.updateByTelegramUserId(updateDO);
    }

    @Override
    public void update(AppTelegramConfigDO configDO) {
        telegramConfigRepository.updateById(configDO);
    }

    @Override
    public void updateDefaultUserId(Long id, Long defaultUserId) {
        telegramConfigRepository.updateDefaultUserId(id, defaultUserId);
    }

    @Override
    public void updateReferUserId(Long id, Long referUserId) {
        AppTelegramConfigDO updateDO = new AppTelegramConfigDO();
        updateDO.setId(id);
        updateDO.setReferUserId(referUserId);
        telegramConfigRepository.updateById(updateDO);
    }

    @Override
    public Long countByReferUserIds(List<Long> userIds) {
        return telegramConfigRepository.countByReferUserIds(userIds);
    }
}
