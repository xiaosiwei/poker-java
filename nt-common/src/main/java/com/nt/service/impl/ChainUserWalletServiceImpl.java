package com.nt.service.impl;

import com.nt.common.enums.AppConfigType;
import com.nt.common.enums.GatherStatusEnum;
import com.nt.common.enums.ProtocolTypeEnum;
import com.nt.common.enums.RedisLockTypeEnum;
import com.nt.common.exception.APIRuntimeException;
import com.nt.common.exception.IResponseStatusMsg;
import com.nt.common.lock.AutoReleaseLock;
import com.nt.common.lock.RedisLock;
import com.nt.components.Erc20Request;
import com.nt.components.TronRequest;
import com.nt.model.bo.ChainAddrBO;
import com.nt.repository.chain.ChainUserWalletRepository;
import com.nt.repository.chain.domain.ChainUserWalletDO;
import com.nt.repository.user.AppUserRepository;
import com.nt.repository.user.domain.AppUserDO;
import com.nt.service.AppConfigService;
import com.nt.service.ChainUserWalletService;
import com.nt.utils.HexUtils;
import com.nt.utils.NtWalletUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.tron.trident.core.key.KeyPair;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.time.LocalDateTime;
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

    @Resource
    private RedisLock redisLock;

    @Override
    public ChainUserWalletDO getByUserId(Long userId, ProtocolTypeEnum protocolType) {
        ChainUserWalletDO walletDO = chainUserWalletRepository.getByUserIdAndProtocol(userId, protocolType.code());
        if (null == walletDO) {
            AppUserDO userDO = userRepository.getById(userId);
            walletDO = this.bindWallet(userDO.getAdminUserId(), userId, protocolType);
            if (null == walletDO) {
                walletDO = this.generateWallet(userDO.getAdminUserId(), userId, protocolType, 1);
            }
        }
        return walletDO;
    }

    @Override
    public ChainUserWalletDO bindWallet(Long adminUserId, Long userId, ProtocolTypeEnum protocolType) {
        try (AutoReleaseLock lock = redisLock.tryLockAndWait(RedisLockTypeEnum.WALLET_BIND, protocolType.getCode())) {
            if (!lock.getSuccess()) {
                log.warn("bind wallet -> get lock fail");
                throw new APIRuntimeException(IResponseStatusMsg.APIEnum.LOCK_FAIL);
            }
            ChainUserWalletDO walletDO = chainUserWalletRepository.getFreeOne(protocolType.getCode());
            if (null == walletDO) {
                return null;
            }
            ChainUserWalletDO update = new ChainUserWalletDO();
            update.setId(walletDO.getId());
            update.setAdminUserId(adminUserId);
            update.setUserId(userId);
            update.setStatus(1);
            update.setUpdateTime(LocalDateTime.now());
            chainUserWalletRepository.updateById(walletDO);
            walletDO.setAdminUserId(adminUserId);
            walletDO.setUserId(userId);
            walletDO.setStatus(1);
            walletDO.setUpdateTime(LocalDateTime.now());
            return walletDO;
        } catch (Throwable t) {
            log.error("lock fail", t);
            throw new APIRuntimeException(IResponseStatusMsg.APIEnum.SERVER_ERROR);
        }
    }

    public ChainUserWalletDO generateWallet(Long adminUserId, Long userId, ProtocolTypeEnum protocolType, Integer status) {
        ChainUserWalletDO walletDO = new ChainUserWalletDO();
        walletDO.setAdminUserId(adminUserId);
        walletDO.setUserId(userId);
        walletDO.setStatus(status);
        walletDO.setProtocol(protocolType.getCode());
        walletDO.setAmount(BigDecimal.ZERO);
        walletDO.setGasAmount(BigDecimal.ZERO);
        walletDO.setGatherStatus(GatherStatusEnum.NONE.getCode());
        walletDO.setWalletDir("");
        walletDO.setPassword("");
        if (ProtocolTypeEnum.ERC.equals(protocolType)) {
            ChainAddrBO ercWallet = NtWalletUtils.create(walletDO.getUserId());
            walletDO.setWalletDir(ercWallet.getWalletDir());
            walletDO.setPassword(ercWallet.getPassword());
            walletDO.setAddr(ercWallet.getAddr());
            walletDO.setHexAddr(ercWallet.getAddr());
            walletDO.setPrivateKey(ercWallet.getPrivateKey());
            chainUserWalletRepository.save(walletDO);
        } else {
            try {
                KeyPair keyPair = KeyPair.generate();
                walletDO.setAddr(keyPair.toBase58CheckAddress());
                walletDO.setHexAddr(HexUtils.base58ToHex(walletDO.getAddr()));
                walletDO.setPrivateKey(keyPair.toPrivateKey());
                chainUserWalletRepository.save(walletDO);
            } catch (Throwable t) {
                log.error("gen wall exception", t);
                throw new RuntimeException("generate tron wallet error");
            }
        }
        return walletDO;
    }

    @Override
    public long countFree(ProtocolTypeEnum protocolType) {
        return chainUserWalletRepository.countFree(protocolType.getCode());
    }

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

    private void update(ChainUserWalletDO walletDO, GatherStatusEnum gatherStatus) {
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
