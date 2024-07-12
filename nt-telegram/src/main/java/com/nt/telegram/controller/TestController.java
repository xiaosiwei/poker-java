package com.nt.telegram.controller;

import com.nt.common.response.RespModel;
import com.nt.service.AppTelegramBotService;
import com.nt.telegram.context.BotContext;
import com.nt.telegram.handler.main.StartCommandHandler;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

@Slf4j
@RestController
@RequestMapping("/api/test")
@Api(value = "测试接口", tags = "TESSSSSST")
public class TestController {

    @Resource
    private StartCommandHandler startCommandHandler;

    @Resource
    private AppTelegramBotService telegramBotService;

    @GetMapping("/send")
    @ApiOperation(value = "测试发送首页接口")
    public RespModel send() {
        BotContext.bind(telegramBotService.getByUserId(9L));
        startCommandHandler.sendHomeMessage(BotContext.get(), null, 1, null);
        BotContext.remove();
        return RespModel.success("这是数据，可能是接口返回的任意数据!!!!");
    }
}
