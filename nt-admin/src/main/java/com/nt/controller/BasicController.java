package com.nt.controller;

import com.nt.common.response.RespModel;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/api/basic")
@Api(value = "基础请求说明（对接前先看）", tags = "BASIC")
public class BasicController {
    @GetMapping("/look")
    @ApiOperation(value = "所有接口返回都将封装在这个对象内")
    public RespModel active() {
        return RespModel.success("这是数据，可能是接口返回的任意数据!!!!");
    }
}
