package com.nt.telegram.handler.main;

import com.nt.common.enums.TelegramBtnEnum;
import com.nt.common.enums.TelegramLanguageTypeEnum;
import com.nt.common.enums.TelegramTextEnum;
import com.nt.repository.telegram.domain.AppTelegramConfigDO;
import com.nt.service.AppTelegramService;
import com.nt.telegram.TelegramBotSender;
import com.nt.telegram.TelegramConst;
import com.nt.telegram.handler.ITelegramHandler;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.methods.updatingmessages.EditMessageText;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

import javax.annotation.Resource;
import java.util.Map;

import static com.nt.telegram.TelegramUtil.*;

@Slf4j
//@Component
//@Order(2)
class LanguageHandler extends ITelegramHandler {

    @Resource
    private AppTelegramService telegramService;

    @Resource
    private StartCommandHandler startCommandHandler;

    @Resource
    private TelegramBotSender telegramBotSender;

    /**
     * 1. 用户点击了 language按钮
     * 2. 用户发送了 /start
     *
     * @param update
     * @return
     */
    @Override
    public boolean canHandle(Update update) {
        // 判断是否能够处理 /language 命令
        boolean result = false;
        String callbackData = getCallbackData(update);
        result = result || getMessageText(update).startsWith(TelegramConst.COMMAND_START);
        result = result || callbackData.startsWith(TelegramConst.COMMAND_LANGUAGE);
        return result;
    }

    @Override
    public void handle(Update update) throws TelegramApiException {
        // 切换语言
        boolean switchLan = switchLanguage(update);

        this.showLanguageModule(update, switchLan);

        //发送首页
        if (switchLan) {
            startCommandHandler.handle(update);
        }
    }

    private boolean switchLanguage(Update update) {
        String callbackData = getCallbackData(update);
        Integer switchLanguage = 0;
        if (TelegramBtnEnum.BTN_LANGUAGE_CHINESE.equalPath(callbackData)) {
            switchLanguage = TelegramLanguageTypeEnum.CHINESE.getCode();
        }
        if (TelegramBtnEnum.BTN_LANGUAGE_ENGLISH.equalPath(callbackData)) {
            switchLanguage = TelegramLanguageTypeEnum.ENGLISH.getCode();
        }

        if (switchLanguage > 0) {
            telegramService.switchLanguage(getTelegramUserId(update), switchLanguage);
            return true;
        }
        return false;
    }

    // 展示语言模块
    public void showLanguageModule(Update update, Boolean updateMsg) throws TelegramApiException {
        Long userId = getTelegramUserId(update);
        // 获取语言配置
        AppTelegramConfigDO configDO = telegramService.getByTelegramUserId(userId);

        // 先给用户发送一段介绍
        String introduction = "Welcome to New Token, please select your language. \n" +
                "\n" +
                "欢迎来到New Token，请选择语言";
        Map<String, String> map = Maps.newLinkedHashMap();
        map.put(TelegramTextEnum.BUTTON_CHINESE.getText(configDO == null ? 1 : configDO.getLanguage()), TelegramBtnEnum.BTN_LANGUAGE_CHINESE.getPath());
        map.put(TelegramTextEnum.BUTTON_ENGLISH.getText(configDO == null ? 1 : configDO.getLanguage()), TelegramBtnEnum.BTN_LANGUAGE_ENGLISH.getPath());

        if (updateMsg) {
            telegramBotSender.execute(EditMessageText.builder()
                    .chatId(getChatId(update))
                    .messageId(getMessageId(update))
                    .text(introduction)
                    .replyMarkup(buildEventKeyboard(map))
                    .disableWebPagePreview(true)
                    .build());
        } else {
            telegramBotSender.execute(SendMessage.builder()
                    .chatId(getChatId(update))
                    .text(introduction)
                    .replyMarkup(buildEventKeyboard(map))
                    .disableWebPagePreview(true)
                    .build());
        }
    }
}