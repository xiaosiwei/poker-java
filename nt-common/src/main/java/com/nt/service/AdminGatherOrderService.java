package com.nt.service;

import com.nt.common.enums.GatherOrderStatusEnum;
import com.nt.repository.admin.domain.AdminGatherOrderDO;
import com.nt.repository.chain.domain.ChainUserWalletDO;

import java.math.BigDecimal;
import java.util.List;

/**
 * @Author tutu
 * @Date 2024/6/13
 **/
public interface AdminGatherOrderService {

    Long createOrder(ChainUserWalletDO walletDO, BigDecimal amount);

    List<AdminGatherOrderDO> listByStatus(GatherOrderStatusEnum... statusList);

    void updateStatus(Long id, GatherOrderStatusEnum status);

    void updateStatus(Long id, String transHash, String feeTransHash, GatherOrderStatusEnum status);

    void updateStatus(Long id, String transHash, String feeTransHash, String energyTransHash, GatherOrderStatusEnum status);
}
