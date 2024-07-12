package com.nt.components;

import com.alibaba.fastjson2.JSON;
import com.google.common.cache.Cache;
import com.nt.common.constants.AppConstant;
import com.nt.utils.ChainUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.web3j.abi.EventEncoder;
import org.web3j.abi.FunctionEncoder;
import org.web3j.abi.FunctionReturnDecoder;
import org.web3j.abi.TypeReference;
import org.web3j.abi.datatypes.Address;
import org.web3j.abi.datatypes.Event;
import org.web3j.abi.datatypes.Function;
import org.web3j.abi.datatypes.Type;
import org.web3j.abi.datatypes.generated.Uint256;
import org.web3j.crypto.Credentials;
import org.web3j.protocol.Web3j;
import org.web3j.protocol.core.DefaultBlockParameter;
import org.web3j.protocol.core.DefaultBlockParameterName;
import org.web3j.protocol.core.methods.request.EthFilter;
import org.web3j.protocol.core.methods.response.*;
import org.web3j.tx.RawTransactionManager;

import javax.annotation.Resource;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;


@Component
@Slf4j
public class Erc20Request {

    public static final Integer CHAIN_ID = 1;

    private static Long LAST_BLOCK = 0L;

    private static Long CACHE_EXPIRE = 0L;

    @Autowired
    private Web3j web3j;

    @Value("${chain.gas.limit:80000}")
    private BigInteger gasLimit;

    @Resource
    private Cache<String, BigInteger> gasPriceCache;

    public Web3j getWeb3j() {
        return web3j;
    }

    public EthLog getEventLogs(Long beginBlock, Long endBlock, String contractAddr, Event... events) throws IOException {
        if (null == events || events.length == 0) {
            return null;
        }
        String[] topics = new String[events.length];

        for (int i = 0; i < events.length; i++) {
            topics[i] = EventEncoder.encode(events[i]);
        }
        EthFilter filter = new EthFilter(DefaultBlockParameter.valueOf(BigInteger.valueOf(beginBlock)),
                DefaultBlockParameter.valueOf(BigInteger.valueOf(endBlock)), contractAddr)
                .addOptionalTopics(topics);
        return web3j.ethGetLogs(filter).send();
    }


    public Long getBlockNumber() {
        if (CACHE_EXPIRE.compareTo(System.currentTimeMillis()) <= 0) {
            Long tmpBlock = this.request("获取最新区块号", 3, () -> {
                EthBlockNumber blockNumber = web3j.ethBlockNumber().send();
                return blockNumber.getBlockNumber().longValue();
            });
            LAST_BLOCK = tmpBlock == null ? (LAST_BLOCK + 60) : (tmpBlock + 60); //默认每1秒产生一个区块，1分钟产生60个区块
            CACHE_EXPIRE = System.currentTimeMillis() + (60 * 1000L); //缓存1分钟
        }
        return LAST_BLOCK;
    }

    public BigDecimal ethEstimateGasOfETH(String contractAddr, String fromAddr, String toAddr) {
        try {
            BigInteger gasLimit = this.ethEstimateTransferGas(contractAddr, fromAddr, toAddr);
            BigDecimal platGasPrice = ChainUtils.toPlatformVal(new BigDecimal(this.getGasPrice()));
            BigDecimal ethGas = new BigDecimal(gasLimit).multiply(platGasPrice);
            BigDecimal fullEthGas = ethGas.multiply(BigDecimal.valueOf(1.1));
            log.info("estimate ethGas={}，more 10%，res={}", ethGas, fullEthGas);
            return fullEthGas;
        }catch (Throwable t) {
            log.warn("estimate gas exception", t);
        }
        return BigDecimal.valueOf(0.0005); //默认消耗ETH=$2
    }

    public String transUSDT(String contractAddr, String fromPrivateKey, String toAddr, BigDecimal amount) {
        try {
            Credentials credentials = Credentials.create(fromPrivateKey);
            // 生成USDT转账数据
            Function function = new Function(
                    "transfer",
                    Arrays.asList(new Address(toAddr),
                            new Uint256(ChainUtils.toChainVal4Usdt(amount).toBigInteger())),
                    Collections.emptyList());
            BigInteger gasLimit = this.ethEstimateTransferGas(contractAddr, credentials.getAddress(), toAddr);
            BigInteger gasPrice = this.getGasPrice();
            log.info("request gasLimit={}, gasPrice={}", gasLimit, gasPrice);
            RawTransactionManager rawTransactionManager = new RawTransactionManager(web3j, credentials, CHAIN_ID);
            log.info("trans u -> prepare to trans，from={}, to={}, gasPrice：{}, gasLimit={}, amount={}", credentials.getAddress(), toAddr, gasPrice, gasLimit, amount);
            EthSendTransaction ethSendTransaction = rawTransactionManager.sendTransaction(
                    gasPrice,
                    gasLimit.add(BigInteger.valueOf(1000)), //增加1000，以防不够用
                    contractAddr,
                    FunctionEncoder.encode(function),
                    BigInteger.ZERO);
            log.info("trans u -> completed trans，from={}, to={}, gasPrice：{}, gasLimit={}, amount={}, response={}",
                    credentials.getAddress(), toAddr, gasPrice, gasLimit, amount, JSON.toJSONString(ethSendTransaction));
            return ethSendTransaction.getTransactionHash();
        } catch (Throwable e) {
            log.error("trans u -> exception", e);
        }
        return null;
    }


    public String transETH(String fromPrivateKey, String toAddr, BigDecimal amount) {
        try {
            Credentials credentials = Credentials.create(fromPrivateKey);
            BigInteger gasPrice = this.getGasPrice();
            RawTransactionManager rawTransactionManager = new RawTransactionManager(web3j, credentials, CHAIN_ID);
            log.info("trans eth -> prepare to trans，from={}, to={}, gasPrice：{}, gasLimit={}, amount={}", credentials.getAddress(), toAddr, gasPrice, gasLimit, amount);
            EthSendTransaction ethSendTransaction = rawTransactionManager.sendTransaction(
                    gasPrice,
                    BigInteger.valueOf(21000), //ETH 转账，默认21000能覆盖基本所有的手续费
                    toAddr,
                    "",
                    ChainUtils.toChainVal(amount).toBigInteger());
            log.info("trans eth -> trans completed，from={}, to={}, gasPrice：{}, gasLimit={}, amount={}, response={}",
                    credentials.getAddress(), toAddr, gasPrice, gasLimit, amount, JSON.toJSONString(ethSendTransaction));
            return ethSendTransaction.getTransactionHash();
        } catch (Throwable e) {
            log.error("trans eth -> trans exception", e);
        }
        return null;
    }

    public TransactionReceipt getTransactionReceipt(String hash) {
        return this.request("查询交易详情", () -> {
            EthGetTransactionReceipt transactionReceipt = web3j.ethGetTransactionReceipt(hash).send();
            return transactionReceipt.getTransactionReceipt().orElse(null);
        });
    }

    public BigDecimal getETHBalance(String address) {
        return this.request("获取ETH余额", () -> {
            EthGetBalance ethGetBalance = web3j.ethGetBalance(address, DefaultBlockParameterName.LATEST)
                    .send();
            return ChainUtils.toPlatformVal(new BigDecimal(ethGetBalance.getBalance()));
        });
    }

    public BigDecimal getTokenBalance(String tokenAddr, String address) {
        return this.request("获取Token余额", () -> {
            Function function = new Function("balanceOf",
                    List.of(new Address(address)),
                    List.of(new TypeReference<Uint256>() {
                    }));
            String encodedFunction = FunctionEncoder.encode(function);
            EthCall response = web3j.ethCall(org.web3j.protocol.core.methods.request.Transaction.createEthCallTransaction(address, tokenAddr, encodedFunction),
                    DefaultBlockParameterName.LATEST).send();
            List<Type> resultTypeList = FunctionReturnDecoder.decode(response.getValue(), function.getOutputParameters());
            return ChainUtils.toPlatformVal(new BigDecimal((BigInteger) resultTypeList.get(0).getValue()));
        });
    }

    public BigDecimal getUSDTBalance(String tokenAddr, String address) {
        return this.request("获取Token余额", () -> {
            Function function = new Function("balanceOf",
                    List.of(new Address(address)),
                    List.of(new TypeReference<Uint256>() {
                    }));
            String encodedFunction = FunctionEncoder.encode(function);
            EthCall response = web3j.ethCall(org.web3j.protocol.core.methods.request.Transaction.createEthCallTransaction(address, tokenAddr, encodedFunction),
                    DefaultBlockParameterName.LATEST).send();
            List<Type> resultTypeList = FunctionReturnDecoder.decode(response.getValue(), function.getOutputParameters());
            return ChainUtils.toPlatformVal4Usdt(new BigDecimal((BigInteger) resultTypeList.get(0).getValue()));
        });
    }

    public BigInteger getGasPrice() {
        try {
            BigInteger gasPrice = gasPriceCache.getIfPresent("GAS_PRICE");
            if (null == gasPrice) {
                gasPrice = request("获取gasPrice", () -> web3j.ethGasPrice().send().getGasPrice());
                if (null != gasPrice) {
                    gasPriceCache.put("GAS_PRICE", gasPrice);
                }
            }
            return gasPrice;
        } catch (Throwable t) {
            log.error("get gas exception", t);
            return BigInteger.valueOf(178415048244L);
        }
    }

    public <T> T request(String title, Request<T> request) {
        return this.request(title, 1, request);
    }

    public <T> T request(String title, int maxTryTimes, Request<T> request) {
        int tryTimes = 1;
        while (tryTimes <= maxTryTimes) {
            long begin = System.currentTimeMillis();
            try {
                T res = request.request();
                log.info("【{}】request chain server completed，requestTimes:{}, res={}, cost={}", title, tryTimes,
                        null == res ? "NULL" : JSON.toJSONString(res), System.currentTimeMillis() - begin);
                return res;
            } catch (Throwable e) {
                log.warn("【{}】request chain server exception，requestTimes:{}, exception={}, cost={}", title, tryTimes,
                        e, System.currentTimeMillis() - begin);
                tryTimes++;
                try {
                    Thread.sleep(50); //等待50ms再进行重试
                } catch (InterruptedException ignore) {
                }
            }
        }
        return null;
    }

    public interface Request<T> {
        T request() throws Exception;
    }


    public BigInteger ethEstimateTransferGas(String contractAddr, String fromAddr, String toAddr) throws Exception {
        Function function = new Function(
                "transfer",
                Arrays.asList(new Address(toAddr),
                        new Uint256(AppConstant.TEN_POW_6.toBigInteger())),
                Collections.emptyList());
        String encodedFunction = FunctionEncoder.encode(function);
        org.web3j.protocol.core.methods.request.Transaction transaction = org.web3j.protocol.core.methods.request.Transaction.createEthCallTransaction(
                fromAddr,
                contractAddr,
                encodedFunction);
        EthEstimateGas ethEstimateGas = web3j.ethEstimateGas(transaction).send();
        if (!ethEstimateGas.hasError()) {
            return ethEstimateGas.getAmountUsed();
        }
        log.info("estimate gas exception, use default gas , exception info：{}", ethEstimateGas.getError().getMessage());
        return gasLimit; //默认值
    }

}
