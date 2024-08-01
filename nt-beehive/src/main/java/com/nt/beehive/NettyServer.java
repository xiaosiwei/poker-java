package com.nt.beehive;

import io.netty.bootstrap.ServerBootstrap;
import io.netty.channel.Channel;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import javax.annotation.PreDestroy;
import javax.annotation.Resource;

@Component
@Slf4j
public class NettyServer implements CommandLineRunner {

    @Value("${netty.port:12345}")
    private int port;

    @Resource
    private ServerBootstrap serverBootstrap;
    private Channel serverChannel;

    @Override
    public void run(String... args) throws Exception {
        new Thread(() -> {
            try {
                serverChannel = serverBootstrap.bind(port).sync().channel();
                log.info("WSS -> netty bootstrap start success, bind port:{}", port);
                serverChannel.closeFuture().sync();
            } catch (InterruptedException e) {
                log.error("Netty server interrupted", e);
                Thread.currentThread().interrupt();
            }
        }).start();
    }

    @PreDestroy
    public void stop() {
        if (serverChannel != null) {
            serverChannel.close();
        }
    }
}