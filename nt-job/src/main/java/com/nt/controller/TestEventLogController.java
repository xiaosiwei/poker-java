package com.nt.controller;

import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @Author tutu
 * @Date 2024/6/26
 **/
@Slf4j
@RestController
@RequestMapping("/api/testEvent")
@Api(value = "测试Event接口", tags = "testEvent")
public class TestEventLogController {

//    @Resource
//    private ErcUsdtEventLogHandler ercUsdtEventLogHandler;
//
//
//    @Resource
//    private TronUsdtEventLogHandler tronUsdtEventLogHandler;
//
//    @Resource
//    private ChainEventLogJob chainEventLogJob;
//
//    @Resource
//    private WalletChargeJob walletChargeJob;
//
//    @GetMapping("/erc")
//    @ApiOperation(value = "测试ERC事件抓取")
//    public void testercLog() throws IOException {
//        ercUsdtEventLogHandler.syncLogFromChain();
//    }
//
//    @GetMapping("/trc")
//    @ApiOperation(value = "测试TRC事件抓取")
//    public void testtrcLog() throws IOException {
//        tronUsdtEventLogHandler.syncLogFromChain();
//    }
//
//    @GetMapping("/consumeEvent")
//    @ApiOperation(value = "测试消费事件")
//    public void consumeEvent() throws IOException {
//        chainEventLogJob.doDBLog();
//    }
//
//
//    @GetMapping("/charge")
//    @ApiOperation(value = "测试充值事件")
//    public void charge() throws IOException {
//        walletChargeJob.doJob();
//    }

}
