package com.nt.telegram.context;

import com.nt.repository.telegram.domain.AppTelegramBotDO;

/**
 * @Author tutu
 * @Date 2024/5/19
 **/
public class BotContext {

    private static final ThreadLocal<AppTelegramBotDO> CUR_BOT = new ThreadLocal<>();

    public static void bind(AppTelegramBotDO botDO) {
        CUR_BOT.set(botDO);
    }

    public static AppTelegramBotDO get() {
        return CUR_BOT.get();
    }

    public static void remove() {
        CUR_BOT.remove();
    }

}
