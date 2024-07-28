package com.nt.beehive.socket;

import com.alibaba.fastjson2.JSON;
import com.nt.beehive.NtSocketContext;
import com.nt.beehive.model.BeeAuthBO;
import com.nt.common.cache.AuthCache;
import com.nt.common.cache.UserPingCache;
import com.nt.repository.user.domain.AppUserDO;
import com.nt.utils.ServletUtils;
import com.nt.utils.StringBizUtils;
import io.netty.channel.ChannelFutureListener;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;
import io.netty.handler.codec.http.*;
import io.netty.handler.codec.http.websocketx.WebSocketFrame;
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
            this.validRequest(ctx, req);
            //继续请求
            req.setUri(req.uri().split("\\?")[0]);
            super.channelRead(ctx, req.retain());
        } else if (msg instanceof WebSocketFrame) {
            this.validToken(ctx);
            super.channelRead(ctx, ((WebSocketFrame) msg).retain());
        }
    }

    private void validToken(ChannelHandlerContext ctx) {
        String channelId = ctx.channel().id().asLongText();
        String token = NtSocketContext.getToken(channelId);
        if (StringUtils.isBlank(token)) { //无效token
            this.response(ctx, HttpResponseStatus.UNAUTHORIZED);
            return;
        }
        AppUserDO userDO = this.getUserFromAuthCache(token);
        if (null == userDO) { //无效token
            NtSocketContext.remove(channelId);
            this.response(ctx, HttpResponseStatus.UNAUTHORIZED);
            return;
        }
        //写入用户信息上下文
        ServletUtils.setUserLogin(userDO);
    }

    private void validRequest(ChannelHandlerContext ctx, FullHttpRequest req) {
        Map<String, List<String>> parameters = new QueryStringDecoder(req.uri()).parameters();
        log.info("WSS -> token check, param:{}", JSON.toJSONString(parameters));
        List<String> tokenArr = parameters.get(TOKEN);
        if (CollectionUtils.isEmpty(tokenArr)) { //token不存在
            this.response(ctx, HttpResponseStatus.UNAUTHORIZED);
            return;
        }
        AppUserDO userDO = this.getUserFromAuthCache(tokenArr.get(0));

        if (null == userDO) { //登录过期
            this.response(ctx, HttpResponseStatus.UNAUTHORIZED);
        } else {
            String channelId = ctx.channel().id().asLongText();
            log.info("WSS -> token check success, channelId:{}, token={}, userId={}", channelId, userDO.getToken(), userDO.getId());
            NtSocketContext.saveContext(channelId, userDO, ctx);
            //写入用户信息上下文
            ServletUtils.setUserLogin(userDO);
            userPingCache.addPing(userDO.getId());
        }
    }

    private void response(ChannelHandlerContext ctx, HttpResponseStatus status) {
        DefaultFullHttpResponse response = new DefaultFullHttpResponse(
                HttpVersion.HTTP_1_1, status);
        ctx.writeAndFlush(response).addListener(ChannelFutureListener.CLOSE);
    }

    private AppUserDO getUserFromAuthCache(String token) {
        return authCache.get(token);
    }
}
