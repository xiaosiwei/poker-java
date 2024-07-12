package com.nt.beehive.config;

import com.nt.beehive.socket.NtChannelInitializer;
import io.netty.bootstrap.ServerBootstrap;
import io.netty.channel.ChannelOption;
import io.netty.channel.EventLoopGroup;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.nio.NioServerSocketChannel;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.annotation.PostConstruct;
import javax.annotation.PreDestroy;
import javax.annotation.Resource;
import java.net.InetSocketAddress;

/**
 * @Author tutu
 * @Date 2024/5/22
 **/
@Configuration
@Slf4j
public class NettyConfig {

    @Resource
    private NtChannelInitializer channelInitializer;
    @Value("${server.websocket.port:12345}")
    private int port;

    @Bean
    public EventLoopGroup bossGroup() {
        return new NioEventLoopGroup(1);
    }

    @Bean
    public EventLoopGroup workerGroup() {
        return new NioEventLoopGroup();
    }

    @PreDestroy
    public void stopServer() {
        bossGroup().shutdownGracefully();
        workerGroup().shutdownGracefully();
        log.info("WSS server closed");
    }

    @PostConstruct
    public void init() throws InterruptedException {
        ServerBootstrap bootstrap = new ServerBootstrap()
                .option(ChannelOption.SO_BACKLOG, 256) //连接等待队列大小
                .group(bossGroup(), workerGroup())
                .channel(NioServerSocketChannel.class)
                .childHandler(channelInitializer);
        bootstrap.bind(new InetSocketAddress(port)).sync();
        log.info("WSS server start completed, port:{}", port);
    }
}

