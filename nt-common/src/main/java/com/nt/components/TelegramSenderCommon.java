package com.nt.components;

import org.telegram.telegrambots.bots.DefaultAbsSender;
import org.telegram.telegrambots.bots.DefaultBotOptions;

/**
 * 通用common，可随时实例化
 */
public class TelegramSenderCommon extends DefaultAbsSender {
    private String token;
    private String username;
    public TelegramSenderCommon(String token, String username) {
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
