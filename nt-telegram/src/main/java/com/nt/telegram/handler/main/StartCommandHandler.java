package com.nt.telegram.handler.main;

import com.alibaba.fastjson2.JSON;
import com.google.common.collect.Maps;
import com.nt.common.enums.telegram.TelegramTextEnum;
import com.nt.repository.telegram.domain.AppTelegramBotDO;
import com.nt.repository.telegram.domain.AppTelegramConfigDO;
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
import org.telegram.telegrambots.meta.api.methods.menubutton.GetChatMenuButton;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.methods.send.SendPhoto;
import org.telegram.telegrambots.meta.api.methods.updatingmessages.DeleteMessage;
import org.telegram.telegrambots.meta.api.objects.InputFile;
import org.telegram.telegrambots.meta.api.objects.Message;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.api.objects.menubutton.MenuButton;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.ReplyKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.KeyboardButton;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.KeyboardRow;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import static com.nt.telegram.TelegramUtil.*;

@Slf4j
@Component
@Order(3)
public class StartCommandHandler extends ITelegramHandler {

    private static final Map<String, Integer> homeMsgIdMap = new ConcurrentHashMap<>();

    @Value("${newtoken.app.url}")
    private String APP_URL;

    @Resource
    private AppTelegramService telegramService;

    @Resource
    private TelegramBotSender telegramBotSender;

    @Override
    public boolean canHandle(Update update) {
        boolean result = getMessageText(update).startsWith(TelegramConst.COMMAND_START);
        result = result || StringUtils.equals(getMessageText(update), TelegramConst.COMMAND_START_CHINESE);
        return result;
    }

    @Override
    public void handle(Update update) throws TelegramApiException {
        //发送新的消息，并且重新保存
        Long telegramUserId = getTelegramUserId(update);
        String nick = this.getNick(update);

        String text = TelegramUtil.getMessageText(update);
        log.info("[START] User Start，text is:{}", text);

        String invitedCode = "";
        if (StringUtils.isNotBlank(text)) {
            String[] res = text.split(" ");
            if (res.length == 2) {
                invitedCode = res[1];
                log.info("[START] Invite Code: {}", invitedCode);
            }
        }

        AppTelegramBotDO telegramBotDO = BotContext.get();

        // 只有是 /start开头，才发送底部菜单
        if (getMessageText(update).startsWith(TelegramConst.COMMAND_START)) {
            sendBottomKeyboard(telegramBotDO, update);
            sendMenuButton(telegramBotDO, update);
        }

        AppTelegramConfigDO telegramConfigDO = telegramService.initAndReturn(telegramBotDO, telegramUserId, getChatId(update), nick, invitedCode);
        Message message = sendHomeMessage(telegramBotDO, update, telegramConfigDO.getLanguage(), invitedCode);
        //删除旧的消息
        Integer preHomeMsgId = getHomeMsg(update);
        if (null != preHomeMsgId) { //删除旧的HOME
            telegramBotSender.execute(DeleteMessage.builder()
                    .chatId(getChatId(update))
                    .messageId(preHomeMsgId)
                    .build());
        }



        //保存新的消息
        this.saveHomeMsg(getChatId(update), message);
    }

    private void sendMenuButton(AppTelegramBotDO telegramBotDO, Update update) {
        GetChatMenuButton getChatMenuButton = GetChatMenuButton.builder().chatId(getChatId(update)).build();
        try {
            MenuButton menuButton = telegramBotSender.execute(getChatMenuButton);
            log.info("Menu button: {}", menuButton);
        } catch (TelegramApiException e) {
            throw new RuntimeException(e);
        }
    }

    // /start 只有首页会出现底部菜单，所以不做工具类了，先直接写在这儿
    private void sendBottomKeyboard(AppTelegramBotDO telegramBotDO, Update update) {
        ReplyKeyboardMarkup keyboardMarkup = new ReplyKeyboardMarkup();
        keyboardMarkup.setResizeKeyboard(true);
        List<KeyboardRow> keyboard = new ArrayList<>();

        KeyboardRow row1 = new KeyboardRow();
        row1.add(new KeyboardButton(TelegramConst.COMMAND_START_CHINESE));
        row1.add(new KeyboardButton(TelegramConst.COMMAND_INVITE_CHINESE));
        keyboard.add(row1);

        keyboardMarkup.setKeyboard(keyboard);

        SendMessage message = SendMessage.builder()
                .chatId(getChatId(update))
                .text("你好，欢迎使用新币德州机器人!")
                .replyMarkup(keyboardMarkup)
                .build();

        try {
            telegramBotSender.execute(message);
        } catch (TelegramApiException e) {
            log.error("build start bottom keyboard exception", e);
            throw new RuntimeException(e);
        }
    }

    public Message sendHomeMessage(AppTelegramBotDO telegramBotDO, Update update, Integer language, String invitedCode) {
        try {
            Map<String, String> row = Maps.newLinkedHashMap();
            row.put(TelegramTextEnum.BEGIN_APP.getText(language), String.format(APP_URL, telegramBotDO.getUsername()));
            SendPhoto sendPhoto =  SendPhoto.builder().caption(TelegramTextEnum.HOME.getText(language))
                    .replyMarkup(TelegramUtil.buildUrlKeyboard(row))
                    .chatId(TelegramUtil.getChatId(update))
                    .photo(new InputFile("https://xbpk-common.obs.ap-southeast-3.myhuaweicloud.com/fix/homepage.jpeg"))
                    .build();
            log.info("build start message，the content is:{}", JSON.toJSONString(sendPhoto));
            return telegramBotSender.execute(sendPhoto);
        } catch (Throwable e) {
            log.error("build start message exception", e);
            throw new RuntimeException(e);
        }
    }

    private void saveHomeMsg(String chatId, Message message) {
        AppTelegramBotDO botDO = BotContext.get();
        String key = botDO.getId() + "_" + chatId;
        homeMsgIdMap.put(key, message.getMessageId());
    }

    private Integer getHomeMsg(Update update) {
        AppTelegramBotDO botDO = BotContext.get();
        String key = botDO.getId() + "_" + TelegramUtil.getChatId(update);
        return homeMsgIdMap.get(key);
    }

}