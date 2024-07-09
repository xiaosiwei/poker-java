package com.nt.repository.user;

import com.baomidou.mybatisplus.extension.service.IService;
import com.nt.repository.user.domain.AppUserExtDO;

import java.util.List;

public interface AppUserExtRepository extends IService<AppUserExtDO> {

    List<AppUserExtDO> listByPlayerIds(List<Long> playerIds);


    AppUserExtDO getByPlayerId(Long playerId);
}
