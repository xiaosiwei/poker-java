package com.nt.controller;

import com.nt.common.enums.ProtocolTypeEnum;
import com.nt.components.Erc20Request;
import com.nt.job.GatherOrderJob;
import com.nt.service.ChainGatherService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.BigInteger;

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

//    @Resource
//    private ChainGatherService chainGatherService;
//
//    @Resource
//    private GatherOrderJob gatherOrderJob;
//
//    @Resource
//    private Erc20Request erc20Request;

//    @GetMapping("/gather")
//    @ApiOperation(value = "测试归集")
//    public void charge() {
//        chainGatherService.doGather(181028563976194L, ProtocolTypeEnum.ERC);
//    }
//
//    @GetMapping("/doGather")
//    @ApiOperation(value = "执行归集")
//    public void doGather() {
//        gatherOrderJob.doJob();
//    }

//    @GetMapping("/gas")
//    @ApiOperation(value = "GAS")
//    public BigInteger gas() throws Exception {
//        return erc20Request.ethEstimateTransferGas("0xdAC17F958D2ee523a2206206994597C13D831ec7",
//                "0xdddff15d40554862054f0aabee9ffc2e3ff5295e", "0x03bbe1f04075f8f76b9b65d52d3de98ffe813e62");
//    }

//    @GetMapping("/gas")
//    @ApiOperation(value = "GAS")
//    public BigDecimal gas() throws Exception {
//        return erc20Request.ethEstimateGasOfETH("0xdAC17F958D2ee523a2206206994597C13D831ec7",
//                "0xdddff15d40554862054f0aabee9ffc2e3ff5295e", "0x03bbe1f04075f8f76b9b65d52d3de98ffe813e62");
//    }


//    public static void main(String[] args) {
//        Function function = new Function(
//                "transfer",
//                Arrays.asList(new Address("0x03bbe1f04075f8f76b9b65d52d3de98ffe813e62"),
//                        new Uint256(AppConstant.TEN_POW_6.toBigInteger())),
//                Collections.emptyList());
//        System.out.println(FunctionEncoder.encode(function));
//    }
}
