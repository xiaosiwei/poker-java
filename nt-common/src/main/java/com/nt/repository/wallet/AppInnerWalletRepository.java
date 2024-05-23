package com.nt.repository.wallet;

import com.baomidou.mybatisplus.extension.service.IService;
import com.nt.repository.wallet.domain.AppInnerWalletDO;

public interface AppInnerWalletRepository extends IService<AppInnerWalletDO> {

    Long getUnusedCount();

    /**
     * 生成一个空的，无数据的钱包，主要是为了获得ID，以用来生成链上钱包[
     * @return
     */
    AppInnerWalletDO createOriginWallet();

    void changeStatusById(Long id, Integer status);

    AppInnerWalletDO getUnusedOne();
}
