package com.nt.beehive.service.impl;

import com.alibaba.fastjson2.JSON;
import com.google.common.cache.Cache;
import com.nt.beehive.NtSocketContext;
import com.nt.beehive.service.BeehiveService;
import com.nt.model.req.beehive.IsLiveReqVO;
import com.nt.model.req.beehive.SendMessageReqVO;
import com.nt.model.res.beehive.IsLivesResVO;
import com.nt.utils.ParaUtils;
import com.nt.utils.Work;
import io.netty.channel.Channel;
import io.netty.handler.codec.http.websocketx.TextWebSocketFrame;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

/**
 * @Author tutu
 * @Date 2024/5/22
 **/
@Service
@Slf4j
public class BeehiveServiceImpl implements BeehiveService {

    @Resource
    private Cache<Long, Integer> idempotenceCache;

    @Override
    public void msgSend(SendMessageReqVO reqVO) {
        Integer alreadySend = idempotenceCache.getIfPresent(reqVO.getMessageId());
        if (alreadySend != null && alreadySend > 0) {
            log.warn("WS -> 发送消息，该消息已经发送，无需再次发送！！！");
            return;
        }

        if (CollectionUtils.isEmpty(reqVO.getToUserIds())) {
            log.warn("WS -> 当前目标用户为空，无需进行发送, req={}", JSON.toJSONString(reqVO));
            return;
        }

        if (reqVO.getToUserIds().size() == 1) {
            this.sendMessage(reqVO, reqVO.getToUserIds().get(0));
        } else {
            Work[] works = new Work[reqVO.getToUserIds().size()];
            for (int i = 0; i < reqVO.getToUserIds().size(); i++) {
                int finalI = i;
                works[i] = () -> this.sendMessage(reqVO, reqVO.getToUserIds().get(finalI));
            }
            ParaUtils.work(5, works);
        }
        //写入缓存
        idempotenceCache.put(reqVO.getMessageId(), 1);
    }

    @Override
    public void closeChannel(List<Long> userIds) {
        if (CollectionUtils.isEmpty(userIds)) {
            log.warn("WS -> 断开连接，当前目标用户为空，无需断开");
            return;
        }
        if (userIds.size() == 1) {
            this.closeChannel(userIds.get(0));
        } else {
            Work[] works = new Work[userIds.size()];
            for (int i = 0; i < userIds.size(); i++) {
                int finalI = i;
                works[i] = () -> closeChannel(userIds.get(finalI));
            }
            ParaUtils.work(5, works);
        }
    }

    @Override
    public Boolean isLive(IsLiveReqVO reqVO) {
        return null != NtSocketContext.getChannel(reqVO.getUserId());
    }

    @Override
    public IsLivesResVO isLives(List<Long> userIds) {

        IsLivesResVO resVO = new IsLivesResVO();

        if (CollectionUtils.isEmpty(userIds)) {
            return resVO;
        }

        for (Long userId : userIds) {
            resVO.getLiveInfoList().add(
                    new IsLivesResVO.LiveInfo(null != NtSocketContext.getChannel(userId), userId));
        }
        return resVO;
    }

    private void sendMessage(SendMessageReqVO reqVO, Long userId) {
        try {
            Channel channel = NtSocketContext.getChannel(userId);
            if (null == channel) {
                log.warn("WS -> 消息发送，当前用户不在线，无法进行消息发送, userId={}, message={}", userId, JSON.toJSONString(reqVO));
                return;
            }
            channel.writeAndFlush(new TextWebSocketFrame(JSON.toJSONString(reqVO)));
            log.warn("WS -> 消息发送，消息发送成功, userId={}, message={}", userId, JSON.toJSONString(reqVO));
        } catch (Throwable t) {
            log.error("WS -> 消息发送异常", t);
        }
    }

    private void closeChannel(Long userId) {
        Channel channel = NtSocketContext.getChannel(userId);
        //清理缓存
        NtSocketContext.remove(userId);
        if (null == channel) {
            log.warn("WS -> 断开连接，当前用户不在线，无需断开, userId={}", userId);
            return;
        }
        channel.close();
        log.warn("WS ->  断开连接，成功断开, userId={}", userId);
    }
}
