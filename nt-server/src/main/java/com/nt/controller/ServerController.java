package com.nt.controller;

import com.nt.common.response.RespModel;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/api/server")
@Api(value = "获取服务器基本配置", tags = "BASIC")
public class ServerController {
    @GetMapping("/time")
    @ApiOperation(value = "获取当前时间戳")
    public Long currentTimestamp() {
        return System.currentTimeMillis();
    }
}
