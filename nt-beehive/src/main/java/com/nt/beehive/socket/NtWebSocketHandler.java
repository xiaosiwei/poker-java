package com.nt.beehive.socket;

import com.nt.beehive.NtSocketContext;
import com.nt.beehive.model.BeeAuthBO;
import com.nt.common.cache.UserPingCache;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;
import io.netty.handler.codec.http.websocketx.TextWebSocketFrame;
import io.netty.handler.timeout.IdleState;
import io.netty.handler.timeout.IdleStateEvent;
import io.netty.util.ReferenceCountUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * @Author tutu
 * @Date 2024/5/22
 **/
@Slf4j
@Component
@ChannelHandler.Sharable
public class NtWebSocketHandler extends SimpleChannelInboundHandler<TextWebSocketFrame> {

    @Resource
    private UserPingCache userPingCache;

    //连接方式：wss://127.0.0.1:12345/bee?token=XXX
    @Override
    public void channelActive(ChannelHandlerContext ctx) throws Exception {
        String channelId = ctx.channel().id().asLongText();
        BeeAuthBO authBO = NtSocketContext.getAuthBO(channelId);
        Long userId = null == authBO ? -1L : authBO.getUserId();
        String token = null == authBO ? "-" : authBO.getToken();
        log.info("WSS -> new client connected, userId={}, token={}, channelId={}", userId, token, channelId);
    }

    @Override
    protected void channelRead0(ChannelHandlerContext ctx, TextWebSocketFrame msg) throws Exception {
        try {
            // 处理消息接收逻辑
            String channelId = ctx.channel().id().asLongText();
            BeeAuthBO authBO = NtSocketContext.getAuthBO(channelId);
            if (null == authBO) {
                log.info("WSS -> receive message, has no authBO, channelId={}, msg={}", channelId, msg.text());
                ctx.close();
                return;
            }
            log.info("WSS -> receive message, userId={}, token={}, channelId={}", authBO.getUserId(), authBO.getToken(), channelId);
            userPingCache.addPing(authBO.getUserId()); //记录最近PING时间
        } finally {
            ReferenceCountUtil.release(msg);
        }
    }

    @Override
    public void channelInactive(ChannelHandlerContext ctx) throws Exception {
        String channelId = ctx.channel().id().asLongText();
        BeeAuthBO authBO = NtSocketContext.getAuthBO(channelId);
        Long userId = authBO == null ? -1L : authBO.getUserId();
        String token = authBO == null ? "" : authBO.getToken();
        log.info("WSS -> client is inactive, userId={}, token={}, channelId={}", userId, token, channelId);
    }

    @Override
    public void userEventTriggered(ChannelHandlerContext ctx, Object evt) throws Exception {
        if (evt instanceof IdleStateEvent) {
            IdleStateEvent event = (IdleStateEvent) evt;
            if (event.state() == IdleState.READER_IDLE) {
                String channelId = ctx.channel().id().asLongText();
                BeeAuthBO authBO = NtSocketContext.getAuthBO(channelId);
                Long userId = authBO == null ? -1L : authBO.getUserId();
                String token = authBO == null ? "" : authBO.getToken();
                log.info("WSS -> client timeout, userId={}, token={}, channelId={}", userId, token, channelId);
                NtSocketContext.remove(channelId);
                ctx.close();
            }
        }
        super.userEventTriggered(ctx, evt);
    }

    @Override
    public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) throws Exception {
        String channelId = ctx.channel().id().asLongText();
        BeeAuthBO authBO = NtSocketContext.getAuthBO(channelId);
        Long userId = authBO == null ? -1L : authBO.getUserId();
        String token = authBO == null ? "" : authBO.getToken();
        log.info("WSS -> client exception caught, channelId={}, userId={}, token={}", channelId, userId, token);
        log.error("WSS -> exception", cause);
        NtSocketContext.remove(channelId);
        ctx.close();
    }
}
