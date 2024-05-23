package com.nt.service;

import com.nt.repository.wallet.domain.AppInnerWalletDO;

public interface AppInnerWalletService {
    Long getUnusedCount();

    void createOne();

    // 获得一个未被使用过的钱包，并把它标记为已使用
    AppInnerWalletDO getUnusedOneAndMark();
}
