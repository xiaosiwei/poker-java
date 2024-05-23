package com.nt.telegram.cache;

import com.nt.common.cache.base.ListCache;
import org.springframework.stereotype.Component;

/**
 * @Author Sword
 * @Date 2024/2/14
 * 如果用户点了返回首页，就把该清的给清掉
 **/
@Component
public class TelegramBackClearCache extends ListCache {
    @Override
    protected String prefix() {
        return "TG:BACK:CLEAR:";
    }

    @Override
    protected Long timeout() {
        return 60L * 60 * 24;
    }
    public void add(String chatId, Integer messageId) {
        super.addToList(buildKey(chatId), String.valueOf(messageId));
    }

    private String buildKey(String chatId) {
        return prefix() + chatId;
    }

    public Long curSize(String chatId) {
        return size(buildKey(chatId));
    }

    public Integer popOneMessageId(String chatId) {
        String messageId = String.valueOf(popHeader(buildKey(chatId)));
        return Integer.valueOf(messageId);
    }

    public Integer popTailMessageId(String chatId) {
        String messageId = String.valueOf(popTail(buildKey(chatId)));
        return Integer.valueOf(messageId);
    }

    public void delete(String chatId) {
        super.deleteList(buildKey(chatId));
    }
}
