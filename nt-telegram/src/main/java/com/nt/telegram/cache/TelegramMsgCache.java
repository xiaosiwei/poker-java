package com.nt.telegram.cache;

import com.alibaba.fastjson2.JSON;
import com.nt.common.cache.base.ListCache;
import com.nt.telegram.model.TelegramMsgBO;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * @Author Sword
 * @Date 2024/2/14
 * 如果用户点了返回首页，就把该清的给清掉
 **/
@Component
public class TelegramMsgCache extends ListCache {

    @Autowired
    private LastMsgIdCache lastMsgIdCache;

    @Override
    protected String prefix() {
        return "TG:CHAT:MSG:QUEUE:";
    }

    @Override
    protected Long timeout() {
        return 60L * 60 * 24;
    }

    public void add(String chatId, TelegramMsgBO messageBO) {
        //保存消息
        super.addToList(buildKey(chatId), JSON.toJSONString(messageBO));
        //保存最新的msgId
        lastMsgIdCache.set(chatId, messageBO.getMsgId());
    }

    public void updateLastMsg(String chatId, Integer msgId) {
        lastMsgIdCache.set(chatId, msgId);
    }

    public Integer lastMsgId(String chatId) {
        return lastMsgIdCache.get(chatId);
    }

    private String buildKey(String chatId) {
        return prefix() + chatId;
    }

    public Long curSize(String chatId) {
        return size(buildKey(chatId));
    }

    public TelegramMsgBO popLast(String chatId) {
        String res = String.valueOf(popTail(buildKey(chatId)));
        if (StringUtils.isBlank(res)) {
            return null;
        } else {
            TelegramMsgBO msgBO = JSON.parseObject(res, TelegramMsgBO.class);
            Integer lastMsgId = lastMsgIdCache.get(chatId);
            if (null != lastMsgId) {
                msgBO.setMsgId(lastMsgId);
            }
            return msgBO;
        }
    }

    public void clear(String chatId) {
        //删除最后一条消息ID
        lastMsgIdCache.remove(chatId);
        //删除列表
        super.deleteList(buildKey(chatId));
    }
}
