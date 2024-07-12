package com.nt.service.impl;

import com.nt.common.enums.GatherStatusEnum;
import com.nt.common.enums.ProtocolTypeEnum;
import com.nt.repository.chain.domain.ChainUserWalletDO;
import com.nt.service.AdminGatherOrderService;
import com.nt.service.ChainGatherService;
import com.nt.service.ChainUserWalletService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;

/**
 * @Author tutu
 * @Date 2024/6/13
 **/
@Slf4j
@Service
public class ChainGatherServiceImpl implements ChainGatherService {

    @Resource
    private ChainUserWalletService chainUserWalletService;

    @Resource
    private AdminGatherOrderService gatherOrderService;

    @Override
    @Transactional(rollbackFor = Throwable.class)
    public Long doGather(Long userId, ProtocolTypeEnum protocolType) {
        ChainUserWalletDO walletDO = chainUserWalletService.getByUserId(userId, protocolType);
        if (BigDecimal.ZERO.compareTo(walletDO.getAmount()) >= 0) {
            log.info("Gather -> current has not enough balance, userId={}, protocol={}", userId, protocolType);
            return null;
        }
        ChainUserWalletDO updated = new ChainUserWalletDO();
        updated.setId(walletDO.getId());
        updated.setGatherStatus(GatherStatusEnum.PROCESSING.getCode());
        if (chainUserWalletService.updateById(updated)) {
            return gatherOrderService.createOrder(walletDO, walletDO.getAmount());
        }
        log.info("Gather -> update wallet fail, userId={}, protocol={}", userId, protocolType);
        return null;
    }
}
