package com.nt.beehive.config;

import io.netty.bootstrap.ServerBootstrap;
import io.netty.channel.ChannelOption;
import io.netty.channel.EventLoopGroup;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.nio.NioServerSocketChannel;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.annotation.Resource;

/**
 * @Author tutu
 * @Date 2024/5/22
 **/
@Configuration
@Slf4j
public class NettyConfig {

    @Resource
    private NtChannelInitializer channelInitializer;

    @Bean(destroyMethod = "shutdownGracefully")
    public EventLoopGroup bossGroup() {
        return new NioEventLoopGroup(1);
    }

    @Bean(destroyMethod = "shutdownGracefully")
    public EventLoopGroup workerGroup() {
        return new NioEventLoopGroup();
    }

    @Bean
    public ServerBootstrap serverBootstrap() {
        return new ServerBootstrap()
                .option(ChannelOption.SO_BACKLOG, 256) //连接等待队列大小
                .group(bossGroup(), workerGroup())
                .channel(NioServerSocketChannel.class)
                .childOption(ChannelOption.SO_KEEPALIVE, true)
                .childOption(ChannelOption.SO_REUSEADDR, true)
//                .childOption(ChannelOption.SO_RCVBUF, 16 * 1024)
//                .childOption(ChannelOption.SO_SNDBUF, 16 * 1024)
                .childHandler(channelInitializer);
    }
}

