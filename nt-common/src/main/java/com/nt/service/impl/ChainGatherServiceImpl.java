package com.nt.service.impl;

import com.nt.service.ChainGatherService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * @Author tutu
 * @Date 2024/6/13
 **/
@Slf4j
@Service
public class ChainGatherServiceImpl implements ChainGatherService {


    @Override
    public void doGather(Long userId, Integer protocol) {
        //1.查询当前账户USDT余额
        //2.查询当前账户手续费余额
        //3.如果手续费不够则默认从归集账户打入一部分手续费
        //4.发起转账，目标账户 -> 归集账户
        //5.创建归集订单
        //6.等待交易完成
    }
}
