package com.nt.service.impl;

import com.nt.common.enums.InnerWalletStatus;
import com.nt.model.bo.ChainAddrBO;
import com.nt.repository.wallet.AppInnerWalletRepository;
import com.nt.repository.wallet.domain.AppInnerWalletDO;
import com.nt.service.AppInnerWalletService;
import com.nt.utils.InnerWalletUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.Objects;

@Service
public class AppInnerWalletServiceImpl implements AppInnerWalletService {
    @Resource
    private AppInnerWalletRepository innerWalletRepository;


    @Override
    public Long getUnusedCount() {
        return innerWalletRepository.getUnusedCount();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void createOne() {
        // 先生成，能获得ID,再把值补进去
        AppInnerWalletDO walletDO = innerWalletRepository.createOriginWallet();
        ChainAddrBO addrBO = InnerWalletUtils.create(walletDO.getId());
        walletDO.setAddr(addrBO.getAddr());
        // 存入前加密
        walletDO.setPrivateKey(InnerWalletUtils.encrypt(addrBO.getPrivateKey()));
        walletDO.setPassword(addrBO.getPassword());
        walletDO.setWalletDir(addrBO.getWalletDir());
        innerWalletRepository.updateById(walletDO);
    }

    @Override
    public AppInnerWalletDO getUnusedOneAndMark() {
        AppInnerWalletDO walletDO = innerWalletRepository.getUnusedOne();
        if (Objects.isNull(walletDO)) {
            return null;
        }

        // 更新为已使用
        innerWalletRepository.changeStatusById(walletDO.getId(), InnerWalletStatus.USED.getCode());

        return walletDO;
    }
}
