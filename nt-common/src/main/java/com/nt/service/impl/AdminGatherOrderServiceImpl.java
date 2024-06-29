package com.nt.service.impl;

import com.nt.common.enums.GatherOrderStatusEnum;
import com.nt.common.enums.WalletTypeEnum;
import com.nt.common.exception.APIRuntimeException;
import com.nt.common.exception.IResponseStatusMsg;
import com.nt.repository.admin.AdminGatherOrderRepository;
import com.nt.repository.admin.domain.AdminGatherOrderDO;
import com.nt.repository.chain.ChainGatherWalletRepository;
import com.nt.repository.chain.domain.ChainGatherWalletDO;
import com.nt.repository.chain.domain.ChainUserWalletDO;
import com.nt.service.AdminGatherOrderService;
import com.nt.utils.SimpleSnowflake;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * @Author tutu
 * @Date 2024/6/13
 **/
@Slf4j
@Service
public class AdminGatherOrderServiceImpl implements AdminGatherOrderService {

    @Resource
    private AdminGatherOrderRepository gatherOrderRepository;

    @Resource
    private ChainGatherWalletRepository gatherWalletRepository;

    @Override
    public Long createOrder(ChainUserWalletDO walletDO, BigDecimal amount) {
        ChainGatherWalletDO gatherWalletDO = gatherWalletRepository.getByAdminUserId(walletDO.getAdminUserId(), walletDO.getProtocol());
        if (null == gatherWalletDO) {
            throw new APIRuntimeException(IResponseStatusMsg.APIEnum.NO_GATHER_WALLET);
        }
        AdminGatherOrderDO orderDO = new AdminGatherOrderDO();
        orderDO.setAdminUserId(walletDO.getAdminUserId());
        orderDO.setOrderId(SimpleSnowflake.nextId());
        orderDO.setAmount(amount);
        orderDO.setStatus(GatherOrderStatusEnum.INIT.getCode());
        orderDO.setFromAddr(walletDO.getAddr());
        orderDO.setProtocol(walletDO.getProtocol());
        orderDO.setFeeTransHash("");
        orderDO.setTransHash("");
        orderDO.setWalletType(WalletTypeEnum.USDT.code());
        orderDO.setToAddr(gatherWalletDO.getAddr());
        orderDO.setFromUserId(walletDO.getUserId());
        gatherOrderRepository.save(orderDO);
        return orderDO.getOrderId();
    }

    @Override
    public List<AdminGatherOrderDO> listByStatus(GatherOrderStatusEnum...statusList) {
        if (null == statusList || statusList.length == 0) {
            return null;
        }
        Set<Integer> statusIntList = Arrays.stream(statusList).map(GatherOrderStatusEnum::getCode).collect(Collectors.toSet());
        return gatherOrderRepository.listByStatus(statusIntList);
    }

    @Override
    public void updateStatus(Long id, GatherOrderStatusEnum status) {
        this.updateStatus(id, null, null, status);
    }

    @Override
    public void updateStatus(Long id, String transHash, String feeTransHash, GatherOrderStatusEnum status) {
        this.updateStatus(id, transHash, feeTransHash, null, status);
    }

    @Override
    public void updateStatus(Long id, String transHash, String feeTransHash, String energyTransHash, GatherOrderStatusEnum status) {
        AdminGatherOrderDO updated = new AdminGatherOrderDO();
        updated.setId(id);
        updated.setStatus(status.getCode());
        if (StringUtils.isNotBlank(transHash)) {
            updated.setTransHash(transHash);
        }
        if (StringUtils.isNotBlank(feeTransHash)) {
            updated.setFeeTransHash(feeTransHash);
        }
        if (StringUtils.isNotBlank(energyTransHash)) {
            updated.setEnergyTransHash(energyTransHash);
        }
        gatherOrderRepository.updateById(updated);
    }

}
