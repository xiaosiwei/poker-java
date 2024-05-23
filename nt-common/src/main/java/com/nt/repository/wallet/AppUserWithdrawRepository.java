package com.nt.repository.wallet;

import com.baomidou.mybatisplus.extension.service.IService;
import com.nt.repository.wallet.domain.AppUserWithdrawDO;

import java.util.List;

public interface AppUserWithdrawRepository extends IService<AppUserWithdrawDO> {

    boolean updateStatusAndTransactionHash(Long id, Integer oldStatus, Integer newStatus, String transactionHash);

    List<AppUserWithdrawDO> listProcessingByAcceptAndFrom(String fromAddr, String acceptAddr);
}
