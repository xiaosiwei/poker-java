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
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.tron.trident.core.key.KeyPair;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.List;

@Slf4j
@Service
public class ChainUserWalletServiceImpl implements ChainUserWalletService {

    @Resource
    private ChainUserWalletRepository chainUserWalletRepository;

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
        ChainUserWalletDO walletDO = chainUserWalletRepository.getByUserIdAndProtocol(userId, protocolType.code());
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
                walletDO.setHexAddr(ercWallet.getAddr());
                walletDO.setPrivateKey(ercWallet.getPrivateKey());
                walletDO.setProtocol(protocolType.getCode());
                walletDO.setAmount(BigDecimal.ZERO);
                walletDO.setGasAmount(BigDecimal.ZERO);
                walletDO.setGatherStatus(GatherStatusEnum.NONE.getCode());
                chainUserWalletRepository.save(walletDO);
            } else {
                try {
                    KeyPair keyPair = KeyPair.generate();
                    walletDO = new ChainUserWalletDO();
                    walletDO.setAdminUserId(userDO.getAdminUserId());
                    walletDO.setUserId(userId);
                    walletDO.setWalletDir("");
                    walletDO.setPassword("");
                    walletDO.setAddr(keyPair.toBase58CheckAddress());
                    String hexAddress = keyPair.toHexAddress();
                    walletDO.setHexAddr(hexAddress.startsWith("41") ? "0x".concat(hexAddress) : "0x41".concat(hexAddress));
                    walletDO.setPrivateKey(keyPair.toPrivateKey());
                    walletDO.setProtocol(protocolType.getCode());
                    walletDO.setAmount(BigDecimal.ZERO);
                    walletDO.setGasAmount(BigDecimal.ZERO);
                    walletDO.setGatherStatus(GatherStatusEnum.NONE.getCode());
                    chainUserWalletRepository.save(walletDO);
                } catch (Throwable t) {
                    log.error("gen wall exception", t);
                    throw new RuntimeException("generate tron wallet error");
                }

            }
        }
        return walletDO;
    }

//    public static void main(String[] args) {
//        KeyPair keyPair = KeyPair.generate();
//        System.out.println(keyPair.toBase58CheckAddress());
//        System.out.println("0x".concat(keyPair.toHexAddress()));
//        System.out.println(keyPair.toPrivateKey());
//        System.out.println("----------------------------------------------------");
//        ChainAddrBO ercWallet = NtWalletUtils.create(-1L);
//        System.out.println(ercWallet.getAddr());
//        System.out.println(ercWallet.getPrivateKey());
//    }

    @Override
    public ChainUserWalletDO getByAddress(String addr, ProtocolTypeEnum protocolType) {
        return chainUserWalletRepository.getByAddrAndProtocol(addr, protocolType.code());
    }

    @Override
    public ChainUserWalletDO getByHexAddress(String hexAddr, ProtocolTypeEnum protocolType) {
        return chainUserWalletRepository.getByHexAddress(hexAddr, protocolType.code());
    }

    @Override
    public void addAmount(Long id, BigDecimal amount) {
        chainUserWalletRepository.addAmount(id, amount);
    }

    @Override
    public boolean subAmount(Long id, BigDecimal amount) {
        return chainUserWalletRepository.subAmount(id, amount);
    }

    @Override
    public boolean updateById(ChainUserWalletDO updated) {
        return chainUserWalletRepository.updateById(updated);
    }

    @Override
    public void updateWallet(Long userId, Integer protocol, GatherStatusEnum gatherStatus) {
        ChainUserWalletDO walletDO = this.getByUserId(userId, ProtocolTypeEnum.byCode(protocol));
        this.update(walletDO, gatherStatus);
    }

    @Override
    public void updateWallet(Long id, GatherStatusEnum gatherStatus) {
        ChainUserWalletDO walletDO = chainUserWalletRepository.getById(id);
        this.update(walletDO, gatherStatus);
    }

    private void update(ChainUserWalletDO walletDO, GatherStatusEnum gatherStatus){
        BigDecimal gasAmount;
        BigDecimal usdtAmount;
        if (ProtocolTypeEnum.ERC.equalByCode(walletDO.getProtocol())) {
            String contractAddr = appConfigService.getString(AppConfigType.ERC_USDT_ADDR);
            gasAmount = erc20Request.getETHBalance(walletDO.getAddr());
            usdtAmount = erc20Request.getUSDTBalance(contractAddr, walletDO.getAddr());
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

    @Override
    public List<String> existAddr(List<String> recptAddrList) {
        return chainUserWalletRepository.existAddrs(recptAddrList);
    }
}
