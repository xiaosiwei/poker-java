package com.nt.telegram.handler.main;

import com.alibaba.fastjson2.JSON;
import com.google.common.collect.Maps;
import com.nt.common.enums.telegram.TelegramTextEnum;
import com.nt.repository.telegram.domain.AppTelegramBotDO;
import com.nt.repository.telegram.domain.AppTelegramConfigDO;
import com.nt.repository.user.AppUserRepository;
import com.nt.repository.user.domain.AppUserDO;
import com.nt.service.AppTelegramBotService;
import com.nt.service.AppTelegramService;
import com.nt.telegram.TelegramBotSender;
import com.nt.telegram.TelegramConst;
import com.nt.telegram.TelegramUtil;
import com.nt.telegram.context.BotContext;
import com.nt.telegram.handler.ITelegramHandler;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.methods.send.SendPhoto;
import org.telegram.telegrambots.meta.api.methods.updatingmessages.DeleteMessage;
import org.telegram.telegrambots.meta.api.objects.InputFile;
import org.telegram.telegrambots.meta.api.objects.Message;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.ReplyKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.KeyboardButton;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.KeyboardRow;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

import javax.annotation.Resource;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import static com.nt.telegram.TelegramUtil.*;

@Slf4j
@Component
@Order(4)
public class InviteCommandHandler extends ITelegramHandler {

    @Value("${newtoken.app.url}")
    private String APP_URL;


    @Resource
    private TelegramBotSender telegramBotSender;
    @Resource
    private AppTelegramBotService telegramBotService;
    @Resource
    private AppUserRepository appUserRepository;

    @Override
    public boolean canHandle(Update update) {
        return StringUtils.equals(getMessageText(update), TelegramConst.COMMAND_INVITE_CHINESE);
    }

    @Override
    public void handle(Update update) throws TelegramApiException {
        // 获得user信息和推荐信息
        AppTelegramBotDO telegramBotDO = BotContext.get();
        AppUserDO userDO = appUserRepository.getById(telegramBotDO.getUserId());
        AppTelegramBotDO botDO = telegramBotService.getByAdminUserId(telegramBotDO.getAdminUserId());
        String url = "https://t.me/" + botDO.getUsername() + "?start=" + userDO.getReferCode();
        String messageText = String.format(
                "你的邀请链接是:\n<a href='%s'>%s</a>\n点击复制", url, url);
        SendMessage message = new SendMessage();
        message.setChatId(getChatId(update));
        message.setText(messageText);
        message.setParseMode("HTML");
        telegramBotSender.execute(message);
    }
}