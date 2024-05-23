package com.nt.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.nt.common.enums.WalletBizTypeEnum;
import com.nt.common.enums.WalletTypeEnum;
import com.nt.repository.wallet.domain.AppUserWalletDO;
import com.nt.repository.wallet.domain.AppUserWalletLogDO;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;


public interface AppUserWalletService {


    BigDecimal getUSDTBalance(Long userId);

    @Transactional(rollbackFor = Throwable.class)
    boolean opUSDT(Long userId, WalletBizTypeEnum opType, String bizId, BigDecimal amount);

    BigDecimal getCoinBalance(Long userId);

    @Transactional(rollbackFor = Throwable.class)
    boolean opCoin(Long userId, WalletBizTypeEnum opType, String bizId, BigDecimal amount);

    /**
     * 操作金额
     * @param userId 用户ID
     * @param walletType 钱包类型
     * @param opType 操作类型，根据不同的操作类型可以对金额进行增减
     * @param bizId 业务员唯一ID，比如Hash
     * @param amount 操作金额，必须大于0
     * @return true or false
     */
    boolean op(Long userId, WalletTypeEnum walletType, WalletBizTypeEnum opType, String bizId, BigDecimal amount);


    List<AppUserWalletLogDO> listWalletLog(Long userId, Integer walletType, Integer walletBizType, Integer page, Integer pageSize);


    List<AppUserWalletDO> list(List<Long> userIds, WalletTypeEnum walletType);

    BigDecimal balance(Long userId, WalletTypeEnum walletType);

    BigDecimal getBalance(Long userId, WalletTypeEnum walletType);
}
