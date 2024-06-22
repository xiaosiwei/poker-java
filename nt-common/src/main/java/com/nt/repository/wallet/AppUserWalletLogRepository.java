package com.nt.repository.wallet;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.nt.common.enums.WalletBizTypeEnum;
import com.nt.common.enums.WalletTypeEnum;
import com.nt.model.query.AppUserWalletLogQueryParam;
import com.nt.repository.wallet.domain.AppUserWalletLogDO;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;


public interface AppUserWalletLogRepository extends IService<AppUserWalletLogDO> {


    void saveLog(Long walletId, Long adminUserId, Long userId, WalletTypeEnum walletType, WalletBizTypeEnum bizType,
                 String bizId, BigDecimal before, BigDecimal amount, BigDecimal after, String remark);

    AppUserWalletLogDO getByOpTypeAndBizId(WalletBizTypeEnum opType, WalletTypeEnum walletType, String bizId);

    List<AppUserWalletLogDO> listWalletLog(Long userId, Integer walletType, Integer walletBizType, Integer page, Integer pageSize);

    AppUserWalletLogDO getLog(Integer walletType, Integer bizType, String bizId);

    BigDecimal sumLogAmount(List<Long> userIds, WalletBizTypeEnum bizType);

    BigDecimal sumLogAmount(Long adminUserId, WalletBizTypeEnum bizType, Long userId, LocalDateTime start, LocalDateTime end);

    IPage<AppUserWalletLogDO> pageByParam(AppUserWalletLogQueryParam logQueryParam, Integer page, Integer pageSize);
}
