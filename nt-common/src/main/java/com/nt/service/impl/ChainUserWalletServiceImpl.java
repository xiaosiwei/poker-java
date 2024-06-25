package com.nt.service.impl;

import com.nt.common.enums.AppConfigType;
import com.nt.common.enums.GatherStatusEnum;
import com.nt.common.enums.ProtocolTypeEnum;
import com.nt.components.Erc20Request;
import com.nt.components.TronRequest;
import com.nt.model.bo.ChainAddrBO;
import com.nt.repository.chain.ChainUserWalletRepository;
import com.nt.repository.chain.domain.ChainUserWalletDO;
import com.nt.repository.user.AppUserRepository;
import com.nt.repository.user.domain.AppUserDO;
import com.nt.service.AppConfigService;
import com.nt.service.ChainUserWalletService;
import com.nt.utils.NtWalletUtils;
import com.nt.utils.TronWalletGenerator;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;

@Slf4j
@Service
public class ChainUserWalletServiceImpl implements ChainUserWalletService {

    @Resource
    private ChainUserWalletRepository chargeWalletRepository;

    @Resource
    private AppUserRepository userRepository;

    @Resource
    private AppConfigService appConfigService;

    @Resource
    private TronRequest tronRequest;

    @Resource
    private Erc20Request erc20Request;


    @Override
    public ChainUserWalletDO getByUserId(Long userId, ProtocolTypeEnum protocolType) {
        ChainUserWalletDO walletDO = chargeWalletRepository.getByUserIdAndProtocol(userId, protocolType.code());
        if (null == walletDO) {

            AppUserDO userDO = userRepository.getById(userId);

            if (ProtocolTypeEnum.ERC.equals(protocolType)) {
                ChainAddrBO ercWallet = NtWalletUtils.create(userId);
                walletDO = new ChainUserWalletDO();
                walletDO.setAdminUserId(userDO.getAdminUserId());
                walletDO.setUserId(userId);
                walletDO.setWalletDir(ercWallet.getWalletDir());
                walletDO.setPassword(ercWallet.getPassword());
                walletDO.setAddr(ercWallet.getAddr());
                walletDO.setPrivateKey(ercWallet.getPrivateKey());
                walletDO.setProtocol(protocolType.getCode());
                walletDO.setAmount(BigDecimal.ZERO);
                walletDO.setGasAmount(BigDecimal.ZERO);
                walletDO.setGatherStatus(GatherStatusEnum.NONE.getCode());
                chargeWalletRepository.save(walletDO);
            } else {
                try {
                    TronWalletGenerator.TronWallet wallet = TronWalletGenerator.generateTronWallet();
                    walletDO = new ChainUserWalletDO();
                    walletDO.setAdminUserId(userDO.getAdminUserId());
                    walletDO.setUserId(userId);
                    walletDO.setWalletDir("");
                    walletDO.setPassword("");
                    walletDO.setAddr(wallet.getAddress());
                    walletDO.setPrivateKey(wallet.getPrivateKey());
                    walletDO.setProtocol(protocolType.getCode());
                    walletDO.setAmount(BigDecimal.ZERO);
                    walletDO.setGasAmount(BigDecimal.ZERO);
                    walletDO.setGatherStatus(GatherStatusEnum.NONE.getCode());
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
    public ChainUserWalletDO getByAddress(String addr, ProtocolTypeEnum protocolType) {
        return chargeWalletRepository.getByAddrAndProtocol(addr, protocolType.code());
    }

    @Override
    public void addAmount(Long id, BigDecimal amount) {
        chargeWalletRepository.addAmount(id, amount);
    }

    @Override
    public boolean subAmount(Long id, BigDecimal amount) {
        return chargeWalletRepository.subAmount(id, amount);
    }

    @Override
    public boolean updateById(ChainUserWalletDO updated) {
        return chargeWalletRepository.updateById(updated);
    }

    @Override
    public void updateWallet(Long userId, Integer protocol, GatherStatusEnum gatherStatus) {
        ChainUserWalletDO walletDO = this.getByUserId(userId, ProtocolTypeEnum.byCode(protocol));
        BigDecimal gasAmount;
        BigDecimal usdtAmount;
        if (ProtocolTypeEnum.ERC.equalByCode(protocol)) {
            String contractAddr = appConfigService.getString(AppConfigType.ERC_USDT_ADDR);
            gasAmount = erc20Request.getETHBalance(walletDO.getAddr());
            usdtAmount = erc20Request.getTokenBalance(contractAddr, walletDO.getAddr());
        } else {
            String contractAddr = appConfigService.getString(AppConfigType.TRC_USDT_ADDR);
            gasAmount = tronRequest.getTrcBalance(walletDO.getPrivateKey());
            usdtAmount = tronRequest.getTokenBalance(contractAddr, walletDO.getPrivateKey());
        }
        ChainUserWalletDO update = new ChainUserWalletDO();
        update.setId(walletDO.getId());
        update.setAmount(usdtAmount);
        update.setGasAmount(gasAmount);
        if (null != gatherStatus) {
            update.setGatherStatus(gatherStatus.getCode());
        }
        this.updateById(update);
    }
}
