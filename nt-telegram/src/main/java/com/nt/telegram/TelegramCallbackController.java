package com.nt.telegram;

import com.alibaba.fastjson2.JSON;
import com.nt.service.AppUserService;
import com.nt.telegram.handler.TelegramUpdateHandlerFactory;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import org.telegram.telegrambots.meta.api.objects.Update;

import javax.annotation.Resource;

/**
 * @Author tutu
 * @Date 2024/5/18
 **/
@Slf4j
@RestController
@RequestMapping("/api/telegram/callback")
@Api(value = "Telegram回调入口", tags = "TELEGRAM")
public class TelegramCallbackController {

    @Resource
    private TelegramUpdateHandlerFactory telegramUpdateHandlerFactory;

    @PostMapping("/{username}/{callbackKey}")
    @ApiOperation(value = "telegram webhook 回调")
    public void callback(@PathVariable String username, @PathVariable String callbackKey,  @RequestBody Update update) {
        log.info("receive webhook callback，username={}, callbackkey={}, content:{}", username, callbackKey, JSON.toJSONString(update));
        telegramUpdateHandlerFactory.doUpdate(username, callbackKey, update);
    }

}
