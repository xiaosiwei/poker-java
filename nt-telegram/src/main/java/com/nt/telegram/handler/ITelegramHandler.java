package com.nt.telegram.handler;

import com.nt.utils.RandomCodeUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.util.Strings;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;


public abstract class ITelegramHandler {
    public abstract boolean canHandle(Update update);

    public abstract void handle(Update update) throws TelegramApiException;

    protected String getNick(Update update){
        if (null != update.getMessage() && null != update.getMessage().getFrom()) {
            return StringUtils.defaultString(update.getMessage().getFrom().getFirstName(), Strings.EMPTY) + "" +
                    StringUtils.defaultString(update.getMessage().getFrom().getLastName(), Strings.EMPTY);
        }
        return RandomCodeUtils.genCode(10);
    }

}
