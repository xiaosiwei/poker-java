package com.nt.beehive;

import com.nt.beehive.model.BeeAuthBO;
import com.nt.common.lock.RedisLock;
import com.nt.repository.user.domain.AppUserDO;
import io.netty.channel.Channel;
import io.netty.channel.ChannelHandlerContext;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @Author tutu
 * @Date 2024/5/22
 **/
@Slf4j
public class NtSocketContext {

    private static final Map<String, BeeAuthBO> channelAuthBO = new ConcurrentHashMap<>();
    private static final Map<Long, String> userIdChannelId = new ConcurrentHashMap<>();



    public static void remove(String channelId) {
        channelAuthBO.remove(channelId);
    }

    public static void remove(Long userId) {
        String channelId = userIdChannelId.get(userId);
        userIdChannelId.remove(userId);
        if (null != channelId) {
            remove(channelId);
        }
    }

    public static String getToken(String channelId) {
        BeeAuthBO authBO = channelAuthBO.get(channelId);
        return authBO == null ? null : authBO.getToken();
    }

    public static BeeAuthBO getAuthBO(String channelId) {
        return channelAuthBO.get(channelId);
    }

    public static BeeAuthBO getAuthBO(Long userId) {
        String channelId = userIdChannelId.get(userId);
        return StringUtils.isBlank(channelId) ? null : getAuthBO(channelId);
    }

    public static Channel getChannel(String channelId) {
        BeeAuthBO authBO = channelAuthBO.get(channelId);
        return authBO == null ? null : authBO.getChannel();
    }

    public static Channel getChannel(Long userId) {
        String channelId = userIdChannelId.get(userId);
        return StringUtils.isBlank(channelId) ? null : getChannel(channelId);
    }

    public static void saveContext(String channelId, AppUserDO userDO, ChannelHandlerContext ctx) {
        Channel oldChannel = getChannel(userDO.getId());
        if (null != oldChannel && (oldChannel.isOpen() || oldChannel.isActive())) {
            // 获取 EventLoopGroup 的一个 Executor
            ctx.executor().submit(() -> {
                try {
                    oldChannel.close().sync();
                } catch (Throwable t) {
                    log.error("save context ->  try close old channel ", t);
                }
            });
        }
        remove(userDO.getId());
        channelAuthBO.put(channelId, new BeeAuthBO(userDO.getToken(), ctx.channel(), userDO.getId()));
        userIdChannelId.put(userDO.getId(), channelId);
        log.info("WSS -> save context, channelAuthDO.size={} userIdChannelId.size={}",
                channelAuthBO.size(), userIdChannelId.size());
    }
}
