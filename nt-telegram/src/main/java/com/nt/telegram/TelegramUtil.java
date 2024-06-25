package com.nt.telegram;

import org.apache.logging.log4j.util.Strings;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardButton;
import org.telegram.telegrambots.meta.api.objects.webapp.WebAppInfo;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class TelegramUtil {
    // 创建一行按钮
    public static InlineKeyboardMarkup buildEventKeyboard(Map<String, String>... buttonInfos) {
        InlineKeyboardMarkup markupInline = new InlineKeyboardMarkup();
        List<List<InlineKeyboardButton>> rowsInline = new ArrayList<>();
        for (Map<String, String> buttonInfo : buttonInfos) {
            List<InlineKeyboardButton> row = new ArrayList<>();
            buttonInfo.forEach((k, v) -> {
                row.add(InlineKeyboardButton.builder()
                        .text(k).callbackData(v).build());
            });
            rowsInline.add(row);
        }
        markupInline.setKeyboard(rowsInline);
        return markupInline;
    }

    public static InlineKeyboardMarkup buildUrlKeyboard(Map<String, String>... buttonInfos) {
        InlineKeyboardMarkup markupInline = new InlineKeyboardMarkup();
        List<List<InlineKeyboardButton>> rowsInline = new ArrayList<>();
        for (Map<String, String> buttonInfo : buttonInfos) {
            List<InlineKeyboardButton> row = new ArrayList<>();
            buttonInfo.forEach((k, v) -> {
                row.add(InlineKeyboardButton.builder()
                        .text(k)
                        .url(v).build());
//                        .webApp(WebAppInfo.builder().url(v).build()).build());
            });
            rowsInline.add(row);
        }
        markupInline.setKeyboard(rowsInline);
        return markupInline;
    }

    public static Integer getMessageId(Update update) {
        if (Objects.isNull(update)) {
            return null;
        }

        if (Objects.nonNull(update.getMessage())) {
            return update.getMessage().getMessageId();
        }

        if (Objects.nonNull(update.getCallbackQuery())) {
            return update.getCallbackQuery().getMessage().getMessageId();
        }

        return null;
    }

    public static final String getMessageText(Update update) {
        if (Objects.isNull(update)) {
            return Strings.EMPTY;
        }

        if (Objects.isNull(update.getMessage())) {
            return Strings.EMPTY;
        }

        return update.getMessage().getText();
    }

    public static final Integer getReplyMessageId(Update update) {
        if (null == update.getMessage() || null == update.getMessage().getReplyToMessage()) {
            return null;
        }
        return update.getMessage().getReplyToMessage().getMessageId();
    }

    public static final String getCallbackData(Update update) {
        if (Objects.isNull(update)) {
            return Strings.EMPTY;
        }

        if (Objects.isNull(update.getCallbackQuery())) {
            return Strings.EMPTY;
        }

        return update.getCallbackQuery().getData();
    }

    public static final Long getTelegramUserId(Update update) {
        if (Objects.isNull(update)) {
            return null;
        }

        if (Objects.nonNull(update.getMessage())) {
            return update.getMessage().getFrom().getId();
        }

        if (Objects.nonNull(update.getCallbackQuery())) {
            return update.getCallbackQuery().getFrom().getId();
        }

        return null;
    }

    public static final String getChatId(Update update) {
        if (Objects.isNull(update)) {
            return Strings.EMPTY;
        }

        if (Objects.nonNull(update.getMessage())) {
            return update.getMessage().getChatId().toString();
        }

        if (Objects.nonNull(update.getCallbackQuery())) {
            return update.getCallbackQuery().getMessage().getChatId().toString();
        }

        return Strings.EMPTY;
    }


}
