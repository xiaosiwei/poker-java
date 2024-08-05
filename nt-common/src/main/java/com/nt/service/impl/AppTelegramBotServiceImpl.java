package com.nt.service.impl;

import com.nt.common.enums.telegram.TelegramBotStatusEnum;
import com.nt.common.enums.telegram.TelegramTextEnum;
import com.nt.common.exception.APIRuntimeException;
import com.nt.common.exception.IResponseStatusMsg;
import com.nt.components.TelegramRequest;
import com.nt.components.TelegramSenderCommon;
import com.nt.repository.telegram.AppTelegramBotRepository;
import com.nt.repository.telegram.domain.AppTelegramBotDO;
import com.nt.service.AppTelegramBotService;
import com.nt.utils.SimpleSnowflake;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.telegram.telegrambots.meta.api.methods.menubutton.SetChatMenuButton;
import org.telegram.telegrambots.meta.api.objects.menubutton.MenuButton;
import org.telegram.telegrambots.meta.api.objects.menubutton.MenuButtonWebApp;
import org.telegram.telegrambots.meta.api.objects.webapp.WebAppInfo;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

import javax.annotation.Resource;
import java.util.List;

@Slf4j
@Service
public class AppTelegramBotServiceImpl implements AppTelegramBotService {

    @Value("${newtoken.app.apiDomain:https://www.swordsartist001.digital}")
    private String domain;
    @Value("${newtoken.app.url}")
    private String APP_URL;

    @Resource
    private AppTelegramBotRepository appTelegramBotRepository;

    @Resource
    private TelegramRequest telegramRequest;

    @Override
    public List<AppTelegramBotDO> listAllByStatus(TelegramBotStatusEnum statusEnum) {
        return appTelegramBotRepository.listByStatus(statusEnum.code());
    }

    @Override
    public AppTelegramBotDO addBot(Long adminUserId, Long userId, String name, String username, String token) {
        AppTelegramBotDO telegramBotDO = appTelegramBotRepository.getByUserId(userId);
        if (null != telegramBotDO) {
            throw new APIRuntimeException(IResponseStatusMsg.APIEnum.BOT_ALREADY_EXIST);
        }
        telegramBotDO = new AppTelegramBotDO();
        telegramBotDO.setName(name);
        telegramBotDO.setAdminUserId(adminUserId);
        telegramBotDO.setUsername(username);
        telegramBotDO.setToken(token);
        telegramBotDO.setUserId(userId);
        telegramBotDO.setCallbackKey("NTBOT" + SimpleSnowflake.nextId());
        telegramBotDO.setStatus(TelegramBotStatusEnum.ENABLE.code());
        telegramBotDO.setThreadNum(3); //默认三个线程处理
        appTelegramBotRepository.save(telegramBotDO);
        //先带哦用telegram接口删除已经存在的回调
        telegramRequest.removeCallback(telegramBotDO.getToken());
        //调用telegram接口进行绑定
        telegramRequest.bindCallback(telegramBotDO.getToken(), domain, telegramBotDO.getUsername(), telegramBotDO.getCallbackKey());

        // 创建按钮
        TelegramSenderCommon telegramSenderCommon = new TelegramSenderCommon(telegramBotDO.getToken(), telegramBotDO.getUsername());
        WebAppInfo webAppInfo = WebAppInfo.builder()
                .url(String.format(APP_URL, telegramBotDO.getUsername()))
                .build();
        MenuButtonWebApp menuButtonWebApp = MenuButtonWebApp.builder().text("新币德州").webAppInfo(webAppInfo).build();
        SetChatMenuButton setChatMenuButton = SetChatMenuButton.builder().menuButton(menuButtonWebApp).build();
        try {
            telegramSenderCommon.execute(setChatMenuButton);
        } catch (TelegramApiException e) {
            log.error("【Agent初始化异常】创建MenuButton失败!", e);
        }
        return telegramBotDO;
    }

    @Override
    public AppTelegramBotDO getByUserId(Long userId) {
        return appTelegramBotRepository.getByUserId(userId);
    }

    @Override
    public AppTelegramBotDO getByUsername(String username) {
        return appTelegramBotRepository.getByUsername(username);
    }

    @Override
    public AppTelegramBotDO updateById(Long id, Long userId, String name, String username, String token) {
        AppTelegramBotDO telegramBotDO = appTelegramBotRepository.getByUserId(userId);
        if (null == telegramBotDO) {
            throw new APIRuntimeException(IResponseStatusMsg.APIEnum.BOT_NOT_EXIST);
        }
        telegramBotDO.setId(telegramBotDO.getId());
        telegramBotDO.setUserId(userId);
        telegramBotDO.setName(name);
        telegramBotDO.setUsername(username);
        telegramBotDO.setToken(token);
        appTelegramBotRepository.updateById(telegramBotDO);
        return telegramBotDO;
    }

    @Override
    public void chanStatusByUserId(Long userId, TelegramBotStatusEnum statusEnum) {
        AppTelegramBotDO telegramBotDO = appTelegramBotRepository.getByUserId(userId);
        if (null == telegramBotDO) {
            throw new APIRuntimeException(IResponseStatusMsg.APIEnum.BOT_NOT_EXIST);
        }
        AppTelegramBotDO updated = new AppTelegramBotDO();
        updated.setId(telegramBotDO.getId());
        updated.setStatus(statusEnum.code());
        appTelegramBotRepository.updateById(updated);
    }

    @Override
    public void changeStatusById(Long id, TelegramBotStatusEnum statusEnum) {
        AppTelegramBotDO telegramBotDO = appTelegramBotRepository.getById(id);
        if (null == telegramBotDO) {
            throw new APIRuntimeException(IResponseStatusMsg.APIEnum.BOT_NOT_EXIST);
        }
        AppTelegramBotDO updated = new AppTelegramBotDO();
        updated.setId(telegramBotDO.getId());
        updated.setStatus(statusEnum.code());
        appTelegramBotRepository.updateById(updated);
    }

    @Override
    public AppTelegramBotDO getByCallbackKey(String callbackKey) {
        return appTelegramBotRepository.getByCallbackKey(callbackKey);
    }

    @Override
    public AppTelegramBotDO getByAdminUserId(Long adminUserId) {
        return appTelegramBotRepository.getByAdminUserId(adminUserId);
    }
}
