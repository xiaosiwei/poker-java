package com.nt.service;

import com.nt.repository.wallet.domain.AppUserWithdrawDO;

import java.math.BigDecimal;


public interface AppUserWithdrawService {

    void checkUSDTWithdraw(String hash, String from, String to, BigDecimal amount, boolean success);

    AppUserWithdrawDO getById(Long id);

    boolean updateStatusAndTransactionHash(Long id, Integer oldStatus, Integer newStatus, String transactionHash);

    void updateById(AppUserWithdrawDO updated);

}
