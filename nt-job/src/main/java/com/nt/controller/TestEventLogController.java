package com.nt.controller;

import com.nt.handler.impl.ErcUsdtEventLogHandler;
import com.nt.handler.impl.TronUsdtEventLogHandler;
import com.nt.job.ChainEventLogJob;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.io.IOException;

/**
 * @Author tutu
 * @Date 2024/6/26
 **/
@Slf4j
@RestController
@RequestMapping("/api/testEvent")
@Api(value = "测试Event接口", tags = "testEvent")
public class TestEventLogController {

    @Resource
    private ErcUsdtEventLogHandler ercUsdtEventLogHandler;


    @Resource
    private TronUsdtEventLogHandler tronUsdtEventLogHandler;

    @Resource
    private ChainEventLogJob chainEventLogJob;

    @GetMapping("/erc")
    @ApiOperation(value = "测试ERC事件抓取")
    public void testercLog() throws IOException {
        ercUsdtEventLogHandler.syncLogFromChain();
    }

    @GetMapping("/trc")
    @ApiOperation(value = "测试TRC事件抓取")
    public void testtrcLog() throws IOException {
        tronUsdtEventLogHandler.syncLogFromChain();
    }

    @GetMapping("/consumeEvent")
    @ApiOperation(value = "测试消费事件")
    public void consumeEvent() throws IOException {
        chainEventLogJob.doDBLog();
    }

}
