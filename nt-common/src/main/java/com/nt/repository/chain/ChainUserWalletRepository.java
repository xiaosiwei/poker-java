package com.nt.repository.chain;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.nt.common.enums.ProtocolTypeEnum;
import com.nt.model.query.ChainUserWalletQueryParam;
import com.nt.repository.chain.domain.ChainUserWalletDO;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public interface ChainUserWalletRepository extends IService<ChainUserWalletDO> {

    ChainUserWalletDO getByUserIdAndProtocol(Long userId, Integer protocol);

    ChainUserWalletDO getByAddrAndProtocol(String addr, Integer protocol);

    boolean addAmount(Long id, BigDecimal amount);

    boolean subAmount(Long id, BigDecimal amount);

    Map<Long, ChainUserWalletDO> mapByUserIdsAndProtocol(List<Long> userIds, ProtocolTypeEnum protocolType);

    IPage<ChainUserWalletDO> pageByParam(ChainUserWalletQueryParam param, Integer page, Integer pageSize);

    List<String> existAddrs(List<String> recptAddrList);


    ChainUserWalletDO getByHexAddress(String hexAddr, Integer protocolType);

    ChainUserWalletDO getFreeOne(Integer protocolType);

    long countFree(Integer protocolType);


}
