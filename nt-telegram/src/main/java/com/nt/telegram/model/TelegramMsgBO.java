package com.nt.telegram.model;

import lombok.Data;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;


@Data
public class TelegramMsgBO {

    private String chatId;

    private Integer msgId;

    private String text;

    private InlineKeyboardMarkup keyboardMarkup;

}
