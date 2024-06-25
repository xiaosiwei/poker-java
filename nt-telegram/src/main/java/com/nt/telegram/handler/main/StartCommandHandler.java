package com.nt.telegram.handler.main;

import com.alibaba.fastjson2.JSON;
import com.google.common.collect.Maps;
import com.nt.common.enums.TelegramTextEnum;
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
import org.springframework.core.annotation.Order;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.methods.send.SendPhoto;
import org.telegram.telegrambots.meta.api.methods.updatingmessages.DeleteMessage;
import org.telegram.telegrambots.meta.api.objects.InputFile;
import org.telegram.telegrambots.meta.api.objects.Message;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

import javax.annotation.Resource;
import java.io.IOException;
import java.io.InputStream;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import static com.nt.telegram.TelegramUtil.*;

@Slf4j
@Component
@Order(3)
public class StartCommandHandler extends ITelegramHandler {

    private static final Map<String, Integer> homeMsgIdMap = new ConcurrentHashMap<>();

    private static final String APP_URL = "https://0-9.digital?botUsername=%s&invitedCode=%s";

    @Resource
    private AppTelegramService telegramService;

    @Resource
    private TelegramBotSender telegramBotSender;

    @Override
    public boolean canHandle(Update update) {
        return getMessageText(update).startsWith(TelegramConst.COMMAND_START);
    }

    @Override
    public void handle(Update update) throws TelegramApiException {
        //发送新的消息，并且重新保存
        Long telegramUserId = getTelegramUserId(update);
        String nick = this.getNick(update);

        String text = TelegramUtil.getMessageText(update);

        String invitedCode = "";
        if (StringUtils.isNotBlank(text)) {
            String[] res = text.split(" ");
            if (res.length == 2) {
                invitedCode = res[1];
            }
        }

        AppTelegramBotDO telegramBotDO = BotContext.get();

        AppTelegramConfigDO telegramConfigDO = telegramService.initAndReturn(telegramBotDO, telegramUserId, nick, invitedCode);
        Message message = telegramBotSender.execute(buildHomeMessage(telegramBotDO, update, telegramConfigDO.getLanguage(), invitedCode));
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

    public SendPhoto buildHomeMessage(AppTelegramBotDO telegramBotDO, Update update, Integer language, String invitedCode) {
        try (InputStream inputStream = getClass().getResourceAsStream("/newtoken.jpg")) {
            Map<String, String> row = Maps.newLinkedHashMap();
            row.put(TelegramTextEnum.BEGIN_APP.getText(language), String.format(APP_URL, telegramBotDO.getUsername(), invitedCode));
            SendPhoto sendPhoto =  SendPhoto.builder().caption(TelegramTextEnum.HOME.getText(language))
                    .replyMarkup(TelegramUtil.buildUrlKeyboard(row))
                    .chatId(TelegramUtil.getChatId(update))
                    .photo(new InputFile(inputStream, getChatId(update) + "newtoken.jpg"))
                    .build();
            log.info("构建开始消息，开始消息内容为:{}", JSON.toJSONString(sendPhoto));
            return sendPhoto;
        } catch (IOException e) {
            log.error("消息组装异常", e);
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