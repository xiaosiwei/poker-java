package com.nt.service.impl;

import com.nt.common.enums.AppConfigType;
import com.nt.common.enums.telegram.TelegramLanguageTypeEnum;
import com.nt.components.TelegramRequest;
import com.nt.repository.game.PlayerRepository;
import com.nt.repository.telegram.AppTelegramConfigRepository;
import com.nt.repository.telegram.domain.AppTelegramBotDO;
import com.nt.repository.telegram.domain.AppTelegramConfigDO;
import com.nt.repository.user.domain.AppUserDO;
import com.nt.service.*;
import com.nt.utils.HttpUtil;
import com.obs.services.internal.service.ObsFileService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.io.File;
import java.math.BigDecimal;
import java.util.Objects;

@Slf4j
@Service
public class AppTelegramServiceImpl implements AppTelegramService {
    @Resource
    private AppTelegramConfigRepository telegramConfigRepository;

    @Resource
    private AppUserService appUserService;

    @Resource
    private AppConfigService configService;

    @Resource
    private AppUserDividendConfService userDividendConfService;

    @Resource
    private TelegramRequest telegramRequest;

    @Resource
    private FileService fileService;

    @Override
    @Transactional(rollbackFor = Throwable.class)
    public AppTelegramConfigDO initAndReturn(AppTelegramBotDO botDO, Long telegramUserId, String telegramChatId,
                                             String nick, String referCode) {
        AppTelegramConfigDO result = telegramConfigRepository.getByTelegramUserId(telegramUserId);
        log.info("[START]Telegram Config is :{}", result);
        if (Objects.isNull(result)) {
            Long referUserId = botDO.getUserId();
            if (StringUtils.isNotBlank(referCode)) {
                AppUserDO referUser = appUserService.getByReferCode(referCode);
                if (null != referUser) {
                    referUserId = referUser.getId();
                }
            }

            String myUrl = null;
            String tgAvatarUrl = telegramRequest.getAvatar(botDO.getToken(), telegramUserId);
            if (StringUtils.isNotBlank(tgAvatarUrl)) {
                File file = HttpUtil.downloadImage(tgAvatarUrl);
                if (null != file) {
                    myUrl = fileService.upload(file);
                    log.info("Avatar Upload -> fileName={}, url={}", file.getName(), myUrl);
                }
            }

            //创建用户
            AppUserDO userDO = appUserService.createUser(botDO.getAdminUserId(), referUserId, telegramUserId, nick, myUrl);
            //创建用户分红配置
            BigDecimal defRate = configService.getBigDecimal(AppConfigType.DIRECT_DIVIDEND_RATE);
            userDividendConfService.create(userDO, null == defRate ? BigDecimal.ZERO : defRate);
            //创建配置
            AppTelegramConfigDO saveConfigDO = new AppTelegramConfigDO();
            saveConfigDO.setAdminUserId(userDO.getAdminUserId());
            saveConfigDO.setTelegramUserId(telegramUserId);
            saveConfigDO.setLanguage(TelegramLanguageTypeEnum.CHINESE.getCode());
            saveConfigDO.setUserId(userDO.getId());
            saveConfigDO.setAdminUserId(userDO.getAdminUserId());
            saveConfigDO.setTelegramChatId(telegramChatId);
            telegramConfigRepository.save(saveConfigDO);
            result = saveConfigDO;
        } else {
            if (StringUtils.isNotBlank(telegramChatId) && !telegramChatId.equals(result.getTelegramChatId())) {
                log.info("[START]Telegram chatId diff, update it! Origin chatId:{}, New chatId: {}",
                        result.getTelegramChatId(), telegramChatId);
                AppTelegramConfigDO updateConfigDO = new AppTelegramConfigDO();
                updateConfigDO.setId(result.getId());
                updateConfigDO.setTelegramChatId(telegramChatId);
                telegramConfigRepository.updateById(updateConfigDO);
            }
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
}
