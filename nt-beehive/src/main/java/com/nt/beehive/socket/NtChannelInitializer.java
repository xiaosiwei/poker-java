package com.nt.beehive.socket;

import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelInitializer;
import io.netty.channel.ChannelPipeline;
import io.netty.channel.socket.SocketChannel;
import io.netty.handler.codec.http.HttpObjectAggregator;
import io.netty.handler.codec.http.HttpServerCodec;
import io.netty.handler.codec.http.websocketx.WebSocketServerProtocolHandler;
import io.netty.handler.timeout.ReadTimeoutHandler;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.concurrent.TimeUnit;

/**
 * @Author tutu
 * @Date 2024/5/22
 **/
@Component

public class NtChannelInitializer extends ChannelInitializer<SocketChannel> {

    @Resource
    private NtAuthWebSocketHandler authWebSocketHandler;

    @Resource
    private NtWebSocketHandler ntWebSocketHandler;

    @Override
    protected void initChannel(SocketChannel socketChannel) throws Exception {
        ChannelPipeline pipeline = socketChannel.pipeline();
        pipeline.addLast(new ReadTimeoutHandler(300, TimeUnit.MINUTES));
        pipeline.addLast(new HttpServerCodec());
        pipeline.addLast(new HttpObjectAggregator(65535));
        pipeline.addLast(authWebSocketHandler);
        pipeline.addLast(new WebSocketServerProtocolHandler("/bee"));
        pipeline.addLast(ntWebSocketHandler);
    }
}
