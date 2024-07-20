package com.nt.job.telegram;

import org.telegram.telegrambots.bots.DefaultAbsSender;
import org.telegram.telegrambots.bots.DefaultBotOptions;
import org.telegram.telegrambots.meta.api.methods.BotApiMethod;
import org.telegram.telegrambots.meta.api.objects.Message;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

public class TelegramSender4Job extends DefaultAbsSender {
    private String token;
    private String username;
    protected TelegramSender4Job(String token, String username) {
        super(new DefaultBotOptions());
        this.token = token;
        this.username = username;
    }

    @Override
    public String getBotToken() {
        return token;
    }

    public String getUsername() {
        return username;
    }
}
