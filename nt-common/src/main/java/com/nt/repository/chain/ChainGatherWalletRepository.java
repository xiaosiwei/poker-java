package com.nt.repository.chain;

import com.baomidou.mybatisplus.extension.service.IService;
import com.nt.repository.chain.domain.ChainGatherWalletDO;

import java.util.List;

public interface ChainGatherWalletRepository extends IService<ChainGatherWalletDO> {

    ChainGatherWalletDO getByAdminUserId(Long adminUserId, Integer walletType);

    List<ChainGatherWalletDO> listByAdminUserId(Long adminUserId);

}
