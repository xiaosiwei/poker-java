package com.nt.repository.wallet.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.nt.common.enums.WithdrawStatusEnum;
import com.nt.repository.wallet.AppUserWithdrawRepository;
import com.nt.repository.wallet.domain.AppUserWithdrawDO;
import com.nt.repository.wallet.mapper.AppUserWithdrawMapper;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
@Slf4j
public class AppUserWithDrawRepositoryImpl extends ServiceImpl<AppUserWithdrawMapper, AppUserWithdrawDO> implements AppUserWithdrawRepository {

    @Override
    public boolean updateStatusAndTransactionHash(Long id, Integer oldStatus, Integer newStatus, String transactionHash) {
        LambdaUpdateWrapper<AppUserWithdrawDO> wrapper = new LambdaUpdateWrapper<>();
        wrapper.set(AppUserWithdrawDO::getStatus, newStatus);
        wrapper.set(AppUserWithdrawDO::getUpdateTime, LocalDateTime.now());

        if (StringUtils.isNotBlank(transactionHash)) {
            wrapper.set(AppUserWithdrawDO::getTransactionHash, transactionHash);
        }


        wrapper.eq(AppUserWithdrawDO::getId, id);
        wrapper.eq(AppUserWithdrawDO::getStatus, oldStatus);
        return this.update(wrapper);
    }

    @Override
    public List<AppUserWithdrawDO> listProcessingByAcceptAndFrom(String fromAddr, String acceptAddr) {
        LambdaQueryWrapper<AppUserWithdrawDO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AppUserWithdrawDO::getFromAddr, fromAddr);
        wrapper.eq(AppUserWithdrawDO::getAcceptAddr, acceptAddr);
        wrapper.eq(AppUserWithdrawDO::getStatus, WithdrawStatusEnum.PROCESSING.code());
        return list(wrapper);
    }
}
