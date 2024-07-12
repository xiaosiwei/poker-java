package com.nt.service.impl;

import com.nt.common.enums.OpType;
import com.nt.common.enums.WalletBizTypeEnum;
import com.nt.common.enums.WalletTypeEnum;
import com.nt.repository.user.AppUserRepository;
import com.nt.repository.user.domain.AppUserDO;
import com.nt.repository.wallet.AppUserWalletLogRepository;
import com.nt.repository.wallet.AppUserWalletRepository;
import com.nt.repository.wallet.domain.AppUserWalletDO;
import com.nt.repository.wallet.domain.AppUserWalletLogDO;
import com.nt.service.AppUserWalletService;
import com.nt.utils.SimpleSnowflake;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.List;


@Service
@Slf4j
public class AppUserWalletServiceImpl implements AppUserWalletService {

    @Resource
    private AppUserWalletRepository appUserWalletRepository;

    @Resource
    private AppUserWalletLogRepository appUserWalletLogRepository;

    @Resource
    private AppUserRepository userRepository;

    @Override
    public List<AppUserWalletLogDO> listWalletLog(Long userId, Integer walletType, Integer walletBizType, Integer page, Integer pageSize) {
        return appUserWalletLogRepository.listWalletLog(userId, walletType, walletBizType, page, pageSize);
    }

    @Override
    public List<AppUserWalletDO> list(List<Long> userIds, WalletTypeEnum walletType) {
        return appUserWalletRepository.listByUserIds(userIds, walletType.getCode());


    }

    @Override
    public BigDecimal balance(Long userId, WalletTypeEnum walletType) {
        AppUserWalletDO walletDO = appUserWalletRepository.getByUserId(userId, walletType);
        return null == walletDO ? BigDecimal.ZERO : walletDO.getBalance();
    }

    @Override
    public BigDecimal getBalance(Long userId, WalletTypeEnum walletType) {
        AppUserWalletDO walletDO = appUserWalletRepository.getByUserId(userId, walletType);
        return null == walletDO ? BigDecimal.ZERO : walletDO.getBalance();
    }

    @Override
    public BigDecimal getUSDTBalance(Long userId) {
        AppUserWalletDO usdtDO = appUserWalletRepository.getByUserId(userId, WalletTypeEnum.USDT);
        return null == usdtDO ? BigDecimal.ZERO : usdtDO.getBalance();
    }

    @Override
    @Transactional(rollbackFor = Throwable.class)
    public boolean opUSDT(Long userId, WalletBizTypeEnum opType, String bizId, BigDecimal amount) {
        return this.op(userId, WalletTypeEnum.USDT, opType, bizId, amount);
    }

    @Override
    public BigDecimal getCoinBalance(Long userId) {
        AppUserWalletDO usdtDO = appUserWalletRepository.getByUserId(userId, WalletTypeEnum.COIN);
        return null == usdtDO ? BigDecimal.ZERO : usdtDO.getBalance();
    }

    @Override
    @Transactional(rollbackFor = Throwable.class)
    public boolean opCoin(Long userId, WalletBizTypeEnum opType, String bizId, BigDecimal amount) {
        return this.op(userId, WalletTypeEnum.COIN, opType, bizId, amount);
    }

    @Override
    @Transactional(rollbackFor = Throwable.class)
    public boolean op(Long userId, WalletTypeEnum walletType, WalletBizTypeEnum opType, String bizId, BigDecimal amount) {
        if (StringUtils.isBlank(bizId)) {
            bizId = String.valueOf(SimpleSnowflake.nextId());
        }

        if (null != appUserWalletLogRepository.getByOpTypeAndBizId(opType, walletType, bizId)) {
            log.warn("this biz id has already operate。opType={}, bizId={}", opType.getCode(), bizId);
            return true;
        }

        AppUserWalletDO walletDO = appUserWalletRepository.getByUserId(userId, walletType);

        if (null == walletDO) {
            AppUserDO userDO = userRepository.getById(userId);
            walletDO = appUserWalletRepository.create(userDO.getAdminUserId(), userId, walletType);
        }

        if (OpType.ADD.equals(opType.getOpType())) {
            if (appUserWalletRepository.add(walletDO.getId(), amount)) {
                appUserWalletLogRepository.saveLog(walletDO.getId(), walletDO.getAdminUserId(), userId, walletType, opType, bizId,
                        walletDO.getBalance(), amount, walletDO.getBalance().add(amount), opType.getMessage());
                return true;
            }
        } else {
            if (appUserWalletRepository.sub(walletDO.getId(), amount)) {
                appUserWalletLogRepository.saveLog(walletDO.getId(), walletDO.getAdminUserId(), userId, walletType, opType, bizId,
                        walletDO.getBalance(), amount, walletDO.getBalance().subtract(amount), opType.getMessage());
                return true;
            }
        }
        return false;
    }
}
