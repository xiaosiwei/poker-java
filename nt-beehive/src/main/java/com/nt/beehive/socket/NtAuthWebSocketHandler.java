package com.nt.beehive.socket;

import com.alibaba.fastjson2.JSON;
import com.nt.beehive.NtSocketContext;
import com.nt.common.cache.AuthCache;
import com.nt.common.cache.UserPingCache;
import com.nt.repository.user.domain.AppUserDO;
import com.nt.utils.ServletUtils;
import com.nt.utils.StringBizUtils;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import io.netty.channel.ChannelFutureListener;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;
import io.netty.handler.codec.http.*;
import io.netty.handler.codec.http.websocketx.WebSocketFrame;
import io.netty.util.CharsetUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.ThreadContext;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

/**
 * @Author tutu
 * @Date 2024/5/22
 **/
@Slf4j
@Component
@ChannelHandler.Sharable
public class NtAuthWebSocketHandler extends ChannelInboundHandlerAdapter {

    //wss://127.0.0.1:12345/bee?token=XXX
    private static final String TOKEN = "token";
    @Resource
    private AuthCache authCache;
    @Resource
    private UserPingCache userPingCache;

    @Override
    public void channelRead(ChannelHandlerContext ctx, Object msg) throws Exception {
        ThreadContext.put("logId", StringBizUtils.simpleUUID());
        if (msg instanceof FullHttpRequest) {
            FullHttpRequest req = (FullHttpRequest) msg;
            if (this.checkAndSaveContext(ctx, req)) {
                req.setUri(req.uri().split("\\?")[0]);
                super.channelRead(ctx, ((FullHttpRequest) msg).retain());
            } else {
                this.response401(ctx);
            }
        } else if (msg instanceof WebSocketFrame) {
            this.validToken(ctx);
            super.channelRead(ctx, ((WebSocketFrame) msg).retain());
        }
    }

    private void validToken(ChannelHandlerContext ctx) {
        String channelId = ctx.channel().id().asLongText();
        String token = NtSocketContext.getToken(channelId);
        if (StringUtils.isBlank(token)) { //无效token
            ctx.close();
            return;
        }
        AppUserDO userDO = authCache.get(token);
        if (null == userDO) { //无效token
            NtSocketContext.remove(channelId);
            ctx.close();
            return;
        }
        //写入用户信息上下文
        ServletUtils.setUserLogin(userDO);
    }

    private boolean checkAndSaveContext(ChannelHandlerContext ctx, FullHttpRequest req) {
        Map<String, List<String>> parameters = new QueryStringDecoder(req.uri()).parameters();
        log.info("WSS -> token check, param:{}", JSON.toJSONString(parameters));
        List<String> tokenArr = parameters.get(TOKEN);
        if (CollectionUtils.isNotEmpty(tokenArr)) { //token不存在
            AppUserDO userDO = authCache.get(tokenArr.get(0));
            if (null != userDO) { //登录过期
                String channelId = ctx.channel().id().asLongText();
                log.info("WSS -> token check success, channelId:{}, token={}, userId={}", channelId, userDO.getToken(), userDO.getId());
                NtSocketContext.saveContext(channelId, userDO, ctx);
                //写入用户信息上下文
                ServletUtils.setUserLogin(userDO);
                userPingCache.addPing(userDO.getId());
                return true;
            }
        }
        return false;
    }

    private void response401(ChannelHandlerContext ctx) {
        ByteBuf content = Unpooled.copiedBuffer("Unauthorized", CharsetUtil.UTF_8);
        DefaultFullHttpResponse response = new DefaultFullHttpResponse(
                HttpVersion.HTTP_1_1, HttpResponseStatus.UNAUTHORIZED, content);
        try {
            ctx.writeAndFlush(response).addListener(ChannelFutureListener.CLOSE);
        } catch (Exception e) {
            response.release();
        }
    }

}
