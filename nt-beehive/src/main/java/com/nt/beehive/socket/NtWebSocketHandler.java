package com.nt.beehive.socket;

import com.nt.beehive.NtSocketContext;
import io.netty.channel.Channel;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;
import io.netty.handler.codec.http.websocketx.TextWebSocketFrame;
import io.netty.handler.timeout.ReadTimeoutException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.net.InetSocketAddress;

/**
 * @Author tutu
 * @Date 2024/5/22
 **/
@Slf4j
@Component
@ChannelHandler.Sharable
public class NtWebSocketHandler extends SimpleChannelInboundHandler<TextWebSocketFrame> {

    //连接方式：wss://127.0.0.1:12345/bee?token=XXX
    @Override
    public void channelActive(ChannelHandlerContext ctx) throws Exception {
        Channel channel = ctx.channel();
        InetSocketAddress remoteAddress = (InetSocketAddress) channel.remoteAddress();
        String ip = remoteAddress.getAddress().getHostAddress();
        int port = remoteAddress.getPort();
        log.info("WSS -> 新的用户建立连接, IP={}, port={}", ip, port);
        ctx.fireChannelActive();
    }

    @Override
    protected void channelRead0(ChannelHandlerContext ctx, TextWebSocketFrame msg) throws Exception {
        // 处理消息接收逻辑
        String channelId = ctx.channel().id().asLongText();
        log.info("WSS -> 收到客户端消息, channelId={}, msg={}", channelId, msg.text());
        ctx.fireChannelRead(msg);
    }

    @Override
    public void channelInactive(ChannelHandlerContext ctx) throws Exception {
        // 处理连接断开逻辑
        String channelId = ctx.channel().id().asLongText();
        log.info("WSS -> 客户端断开连接, channelId={}", channelId);
        NtSocketContext.remove(channelId);
        ctx.fireChannelActive();
    }

    @Override
    public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) throws Exception {
        String channelId = ctx.channel().id().asLongText();
        NtSocketContext.remove(channelId);
        if (cause instanceof ReadTimeoutException) {
            log.warn("WSS -> time out for 30 seconds，close socket, channelId={}", channelId);
            ctx.close();
            return;
        }
        log.error("hand mess exception", cause);
        super.exceptionCaught(ctx, cause);
    }
}
