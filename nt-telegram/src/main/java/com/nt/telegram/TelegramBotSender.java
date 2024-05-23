package com.nt.telegram;

import com.nt.telegram.context.BotContext;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.bots.DefaultAbsSender;
import org.telegram.telegrambots.bots.DefaultBotOptions;
import org.telegram.telegrambots.meta.api.methods.BotApiMethod;
import org.telegram.telegrambots.meta.api.objects.Message;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

@Slf4j
@Component
public class TelegramBotSender extends DefaultAbsSender {

    protected TelegramBotSender() {
        super(new DefaultBotOptions());
    }

    @Override
    public String getBotToken() {
        return BotContext.get().getToken();
    }

    public Message send(BotApiMethod method) throws TelegramApiException {
        return  (Message) execute(method);
    }
}
