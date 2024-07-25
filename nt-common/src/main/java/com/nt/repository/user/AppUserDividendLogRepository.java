package com.nt.repository.user;

import com.baomidou.mybatisplus.extension.service.IService;
import com.nt.common.enums.DividendLogStatus;
import com.nt.repository.user.domain.AppUserDividendLogDO;

import java.util.List;

public interface AppUserDividendLogRepository extends IService<AppUserDividendLogDO> {


    List<AppUserDividendLogDO> listByStatus(DividendLogStatus status, int limit);

    List<AppUserDividendLogDO> listByBizId(String bizId);
}
