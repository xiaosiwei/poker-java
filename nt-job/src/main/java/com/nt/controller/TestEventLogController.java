package com.nt.controller;

import com.nt.common.cache.UserPingCache;
import com.nt.utils.StringBizUtils;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.apache.logging.log4j.ThreadContext;
import org.redisson.api.RMap;
import org.redisson.api.RedissonClient;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.concurrent.BlockingQueue;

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
//    private CryptoJob cryptoJob;
//    @Resource
//    private AdminSummaryJob adminSummaryJob;
//    @Resource
//    private TelegramPushJob telegramPushJob;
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

//    @GetMapping("/summaryJob")
//    @ApiOperation(value = "测试代理汇总")
//    public void summaryJob() {
//        adminSummaryJob.doJob();
//    }
//    @GetMapping("/push")
//    public void push() {
//        telegramPushJob.doJob();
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
//        chainGatherService.doGather(181028563976194L, ProtocolTypeEnum.TRC);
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

//    @Resource
//    private TronRequest tronRequest;
//
//    @GetMapping("/trans2energy")
//    @ApiOperation(value = "trans2energy")
//    public String trans2energy() throws Exception {
//        return tronRequest.transTRC("fd8f6084b292cb45de7db4fe31a5741317dc6237496ae373868c08fc16f01091", "TNrK7LjoSGdHNgicXaKtQCJUZXo2T32ooo", BigDecimal.valueOf(2));
//    }

//    @GetMapping("/tansactionInfo")
//    @ApiOperation(value = "tansactionInfo")
//    public Response.TransactionInfo tansactionInfo() throws Exception {
//        return tronRequest.getTransactionInfo("8c24a8aa505f50fb201e35658485b8bc113e36d0658565096a909694dca8c042");
//    }

//    @GetMapping("/accountResource")
//    @ApiOperation(value = "accountResource")
//    public Response.AccountResourceMessage accountResource() throws Exception {
//        return tronRequest.getAccountResources("TDiyK1PSFRh5SikAgLvs9EdVREK139CgUN");
//    }

//
//    public static void main(String[] args) {
//        KeyPair keyPair = KeyPair.generate();
//        System.out.println(keyPair.toHexAddress());
//        System.out.println(keyPair.toBase58CheckAddress());
//        System.out.println(keyPair.toPrivateKey());
//    }

//    @GetMapping("/cryptoJob")
//    public void cryptoJob() {
//        cryptoJob.doJob();
//    }

//    @Resource
//    private UserPingCache pingCache;
//
//    @Resource
//    private RedissonClient redissonClient;

//    @GetMapping("/test")
//    public void checkExecutor(){
//        RMap<String, String> map = redissonClient.getMap("PLAYER_PING");
//        log.info("123123123123123123123");
//    }

}
