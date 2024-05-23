package com.nt.telegram.handler;

import com.nt.utils.RandomCodeUtils;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;


public abstract class ITelegramHandler {
    public abstract boolean canHandle(Update update);

    public abstract void handle(Update update) throws TelegramApiException;

    protected String getNick(Update update){
        if (null != update.getMessage() && null != update.getMessage().getFrom()) {
            return update.getMessage().getFrom().getFirstName() + "" + update.getMessage().getFrom().getLastName();
        }
        return RandomCodeUtils.genCode(10);
    }

}
