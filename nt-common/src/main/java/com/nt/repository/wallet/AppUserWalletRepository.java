package com.nt.repository.wallet;

import com.baomidou.mybatisplus.extension.service.IService;
import com.nt.common.enums.WalletBizTypeEnum;
import com.nt.common.enums.WalletTypeEnum;
import com.nt.repository.wallet.domain.AppUserWalletDO;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;


public interface AppUserWalletRepository extends IService<AppUserWalletDO> {

    boolean add(Long id, BigDecimal amount);

    boolean sub(Long id, BigDecimal amount);

    AppUserWalletDO getByUserId(Long userId, WalletTypeEnum walletType);

    AppUserWalletDO create(Long adminUserId, Long userId, WalletTypeEnum walletType);


    List<AppUserWalletDO> listByUserIds(List<Long> userIds, Integer walletType);

    Map<Long, AppUserWalletDO> mapByUserIdsAndType(List<Long> userIds, WalletTypeEnum walletType);

}
