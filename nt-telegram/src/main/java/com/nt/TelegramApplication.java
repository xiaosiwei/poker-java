package com.nt;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.web.servlet.ServletComponentScan;
import org.springframework.context.annotation.Import;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.telegram.telegrambots.starter.TelegramBotStarterConfiguration;


@Import({TelegramBotStarterConfiguration.class})
@SpringBootApplication(scanBasePackages = {"com.nt"})
@EnableScheduling
@EnableAsync
@ServletComponentScan(basePackages = {"com.nt"})
@MapperScan({"com.nt.repository.**.mapper"})
public class TelegramApplication {

    public static void main(String[] args) {
        System.setProperty("loki.app.name", "nt-telegram");
        SpringApplication.run(TelegramApplication.class, args);
        System.out.println("====================TelegramApplication start completed!!!!!====================");

    }

}
