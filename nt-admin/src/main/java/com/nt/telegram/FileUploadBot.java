package com.nt.telegram;

import org.springframework.stereotype.Component;
import org.telegram.telegrambots.bots.DefaultAbsSender;
import org.telegram.telegrambots.bots.DefaultBotOptions;

@Component
public class FileUploadBot extends DefaultAbsSender {
    // 上传就一个，写死得了
    private static final String botToken = "7200620677:AAFtrQVZJoh0KT5oj2FKrX6HNHUTqAAq8Us";

    protected FileUploadBot() {
        super(new DefaultBotOptions());
    }

    @Override
    public String getBotToken() {
        return botToken;
    }
}
