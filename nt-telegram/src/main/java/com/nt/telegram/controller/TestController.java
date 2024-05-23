package com.nt.telegram.controller;

import com.nt.common.response.RespModel;
import com.nt.service.AppTelegramBotService;
import com.nt.service.AppTelegramService;
import com.nt.telegram.TelegramBotSender;
import com.nt.telegram.context.BotContext;
import com.nt.telegram.handler.main.StartCommandHandler;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.telegram.telegrambots.meta.api.methods.send.SendPhoto;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

import javax.annotation.Resource;

@Slf4j
@RestController
@RequestMapping("/api/test")
@Api(value = "基础请求说明（对接前先看）", tags = "BASIC")
public class TestController {

    @Resource
    private StartCommandHandler startCommandHandler;

    @Resource
    private TelegramBotSender telegramBotSender;

    @Resource
    private AppTelegramBotService telegramBotService;

    @GetMapping("/send")
    @ApiOperation(value = "测试发送首页接口")
    public RespModel send() throws TelegramApiException {
        BotContext.bind(telegramBotService.getByUserId(9L));
        SendPhoto sendPhoto = startCommandHandler.buildHomeMessage(BotContext.get(), null, 1, null);
        telegramBotSender.execute(sendPhoto);
        BotContext.remove();
        return RespModel.success("这是数据，可能是接口返回的任意数据!!!!");
    }
}
