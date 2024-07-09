package com.nt.repository.user;

import com.baomidou.mybatisplus.extension.service.IService;
import com.nt.repository.user.domain.RiskPlayerInfoDO;

import java.util.List;

public interface RiskPlayerInfoRepository extends IService<RiskPlayerInfoDO> {

    List<RiskPlayerInfoDO> listByPlayerIds(List<Long> playerIds);


    RiskPlayerInfoDO getByPlayerId(Long playerId);
}
