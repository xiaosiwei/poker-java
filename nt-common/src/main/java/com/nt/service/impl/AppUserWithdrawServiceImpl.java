package com.nt.service.impl;

import com.nt.common.enums.WalletBizTypeEnum;
import com.nt.common.enums.WalletTypeEnum;
import com.nt.common.enums.WithdrawStatusEnum;
import com.nt.repository.wallet.AppUserWalletChargeRepository;
import com.nt.repository.wallet.AppUserWithdrawRepository;
import com.nt.repository.wallet.domain.AppUserWithdrawDO;
import com.nt.service.AppUserWithdrawService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.math.BigDecimal;
import java.util.List;


@Service
@Slf4j
public class AppUserWithdrawServiceImpl implements AppUserWithdrawService {

    @Autowired
    private AppUserWithdrawRepository appUserWithdrawRepository;

    @Autowired
    private AppUserWalletChargeRepository appUserWalletChargeRepository;


    @Transactional
    public void checkUSDTWithdraw(String hash, String from, String to, BigDecimal amount, boolean success) {
        log.info("USDT提现 -> 处理提现逻辑，hash={}, from={}, to={}, amount={}, success={}", hash, from, to, amount, success);
        List<AppUserWithdrawDO> processingList = appUserWithdrawRepository.listProcessingByAcceptAndFrom(from, to);
        if (CollectionUtils.isEmpty(processingList)) {
            log.info("USDT提现 -> 没有获取到任何进行中的提现，hash={}, from={}, to={}", hash, from, to);
            return;
        }

        for (AppUserWithdrawDO withdrawDO : processingList) {
            if (amount.compareTo(withdrawDO.getAmount()) != 0) {
                log.info("USDT提现 -> 提现单价格不一致，忽略处理, dbAmount={}, eventAmount={}", withdrawDO.getAmount(), amount);
                continue;
            }

            if (success) {
                log.info("USDT提现 -> 更新提现单状态为成功，hash={}, from={}, to={}", hash, from, to);
                appUserWithdrawRepository.updateStatusAndTransactionHash(withdrawDO.getId(), withdrawDO.getStatus(),
                        WithdrawStatusEnum.SUCCESS.code(), hash);
            } else {
                log.info("USDT提现 -> 更新提现单状态为失败，hash={}, from={}, to={}", hash, from, to);
                if (appUserWithdrawRepository.updateStatusAndTransactionHash(withdrawDO.getId(), withdrawDO.getStatus(),
                        WithdrawStatusEnum.FAIL.code(), hash)) {
                    appUserWalletChargeRepository.create(withdrawDO.getUserId(), WalletTypeEnum.USDT,
                            WalletBizTypeEnum.WITHDRAW_FAIL, withdrawDO.getId() + "", amount);
                    log.info("USDT提现 -> 创建提现失败充值单，hash={}, from={}, to={}", hash, from, to);
                }
            }
        }
    }

    @Override
    public AppUserWithdrawDO getById(Long id) {
        return appUserWithdrawRepository.getById(id);
    }

    @Override
    public boolean updateStatusAndTransactionHash(Long id, Integer oldStatus, Integer newStatus, String transactionHash) {
        return appUserWithdrawRepository.updateStatusAndTransactionHash(id, oldStatus, newStatus, transactionHash);
    }

    @Override
    public void updateById(AppUserWithdrawDO updated) {
        appUserWithdrawRepository.updateById(updated);
    }
}
