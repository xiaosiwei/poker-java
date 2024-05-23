package com.nt.service.impl;

import com.nt.common.enums.ProtocolTypeEnum;
import com.nt.model.bo.ChainAddrBO;
import com.nt.repository.wallet.AppChargeWalletRepository;
import com.nt.repository.wallet.domain.AppChargeWalletDO;
import com.nt.service.AppChargeWalletService;
import com.nt.utils.InnerWalletUtils;
import com.nt.utils.TronWalletGenerator;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;

@Slf4j
@Service
public class AppChargeWalletServiceImpl implements AppChargeWalletService {

    @Resource
    private AppChargeWalletRepository chargeWalletRepository;


    @Override
    public AppChargeWalletDO getByUserId(Long userId, ProtocolTypeEnum protocolType) {
        AppChargeWalletDO walletDO = chargeWalletRepository.getByUserIdAndProtocol(userId, protocolType.code());
        if (null == walletDO) {
            if (ProtocolTypeEnum.ERC.equals(protocolType)) {
                ChainAddrBO ercWallet = InnerWalletUtils.create(userId);
                walletDO = new AppChargeWalletDO();
                walletDO.setUserId(userId);
                walletDO.setWalletDir(ercWallet.getWalletDir());
                walletDO.setPassword(ercWallet.getPassword());
                walletDO.setAddr(ercWallet.getAddr());
                walletDO.setPrivateKey(ercWallet.getPrivateKey());
                walletDO.setProtocol(protocolType.getCode());
                walletDO.setAmount(BigDecimal.ZERO);
                chargeWalletRepository.save(walletDO);
            } else {
                try{
                    TronWalletGenerator.TronWallet wallet = TronWalletGenerator.generateTronWallet();
                    walletDO = new AppChargeWalletDO();
                    walletDO.setUserId(userId);
                    walletDO.setWalletDir("");
                    walletDO.setPassword("");
                    walletDO.setAddr(wallet.getAddress());
                    walletDO.setPrivateKey(wallet.getPrivateKey());
                    walletDO.setProtocol(protocolType.getCode());
                    walletDO.setAmount(BigDecimal.ZERO);
                    chargeWalletRepository.save(walletDO);
                } catch (Throwable t) {
                    log.error("钱包生成异常", t);
                    throw new RuntimeException("generate wallet error");
                }

            }
        }
        return walletDO;
    }

    @Override
    public AppChargeWalletDO getByAddress(String addr, ProtocolTypeEnum protocolType) {
        return chargeWalletRepository.getByAddrAndProtocol(addr, protocolType.code());
    }

    @Override
    public void addAmount(Long id, BigDecimal amount) {
        chargeWalletRepository.addAmount(id, amount);
    }

    @Override
    public void subAmount(Long id, BigDecimal amount) {
        chargeWalletRepository.subAmount(id, amount);
    }
}
